package net.tiew.operationWild.client.cinematic;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.cinematic.OWCinematic;
import net.tiew.operationWild.cinematic.OWCinematicEffect;
import net.tiew.operationWild.cinematic.OWCinematicFilter;
import net.tiew.operationWild.cinematic.OWEasing;
import net.tiew.operationWild.cinematic.OWKeyframe;
import net.tiew.operationWild.cinematic.OWLookTarget;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWCinematicEditorCommand {

    private static final double AIM_RANGE = 128.0;

    private static final Map<String, BiFunction<OWKeyframe, Float, OWKeyframe>> NUMBERS = new LinkedHashMap<>();
    private static final Map<String, BiFunction<OWCinematic.Settings, Boolean, OWCinematic.Settings>> OPTIONS = new LinkedHashMap<>();

    static {
        NUMBERS.put("time", OWKeyframe::withSeconds);
        NUMBERS.put("speed", OWKeyframe::withSpeed);
        NUMBERS.put("fov", OWKeyframe::withFov);
        NUMBERS.put("roll", OWKeyframe::withRoll);
        NUMBERS.put("blur", OWKeyframe::withBlur);
        NUMBERS.put("focus", OWKeyframe::withFocus);
        NUMBERS.put("tremble", OWKeyframe::withShake);
        NUMBERS.put("daytime", OWKeyframe::withDayTime);
        NUMBERS.put("rain", OWKeyframe::withRain);

        OPTIONS.put("bars", OWCinematic.Settings::withLetterbox);
        OPTIONS.put("hidehud", OWCinematic.Settings::withHideHud);
        OPTIONS.put("hideplayer", OWCinematic.Settings::withHidePlayer);
        OPTIONS.put("lockplayer", OWCinematic.Settings::withLockPlayer);
        OPTIONS.put("protectplayer", OWCinematic.Settings::withProtectPlayer);
        OPTIONS.put("skippable", OWCinematic.Settings::withSkippable);
        OPTIONS.put("avoidwalls", OWCinematic.Settings::withAvoidWalls);
        OPTIONS.put("loop", OWCinematic.Settings::withLoop);
    }

    private OWCinematicEditorCommand() {
    }

    @FunctionalInterface
    private interface Action {
        String run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException, IOException;
    }

    @FunctionalInterface
    private interface EffectFactory {
        OWCinematicEffect create(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    }

    @SubscribeEvent
    public static void onRegister(RegisterClientCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("cine");

        root.then(Commands.literal("new").then(name().executes(run(context -> {
            OWCinematicEditor.open(OWCinematicEditor.empty(StringArgumentType.getString(context, "name")));
            return "Nouvelle cinématique ouverte. Se placer, puis ajouter des images-clés.";
        }))));
        root.then(Commands.literal("load").then(name().suggests((context, builder) -> SharedSuggestionProvider.suggest(OWCinematicEditor.saved(), builder))
                .executes(run(context -> {
                    String name = StringArgumentType.getString(context, "name");
                    if (!OWCinematicEditor.saved().contains(name)) throw error("Aucune cinématique enregistrée sous le nom « " + name + " »");
                    OWCinematicEditor.open(OWCinematicEditor.load(name));
                    return "« " + name + " » chargée";
                }))));
        root.then(Commands.literal("list").executes(run(context -> OWCinematicEditor.saved().isEmpty()
                ? "Aucune cinématique enregistrée" : String.join(", ", OWCinematicEditor.saved()))));
        root.then(Commands.literal("save").executes(run(context -> {
            requireDraft();
            return "Enregistrée dans " + OWCinematicEditor.save();
        })));
        root.then(Commands.literal("close").executes(run(context -> {
            OWCinematicEditor.close();
            return "Éditeur fermé";
        })));
        root.then(Commands.literal("undo").executes(run(context -> {
            requireDraft();
            if (!OWCinematicEditor.undo()) throw error("Rien à annuler");
            return "Dernière modification annulée";
        })));

        root.then(Commands.literal("add").executes(run(context -> add(OWCinematicEditor.DEFAULT_SECONDS)))
                .then(seconds().executes(run(context -> add(FloatArgumentType.getFloat(context, "seconds"))))));
        root.then(Commands.literal("insert").then(key().then(seconds().executes(run(context -> {
            int index = single(context);
            if (index == 0) throw error("Impossible d'insérer avant la première image-clé : la déplacer avec /cine move 1");
            OWCinematicEditor.insert(index, OWCinematicEditor.capture(FloatArgumentType.getFloat(context, "seconds")));
            return "Image-clé insérée en position " + (index + 1);
        })))));
        root.then(Commands.literal("hold").then(seconds().executes(run(context -> {
            List<OWKeyframe> keyframes = requireKeyframes().keyframes();
            OWKeyframe last = keyframes.get(keyframes.size() - 1);
            OWCinematicEditor.add(last.withTiming(OWKeyframe.Timing.START).withSeconds(FloatArgumentType.getFloat(context, "seconds")));
            return "Pause ajoutée";
        }))));
        root.then(Commands.literal("cut").executes(run(context -> cut(0f)))
                .then(Commands.argument("fade", FloatArgumentType.floatArg(0f, 20f)).executes(run(context -> cut(FloatArgumentType.getFloat(context, "fade"))))));
        root.then(Commands.literal("move").then(key().executes(run(context -> {
            int index = single(context);
            OWKeyframe view = OWCinematicEditor.capture(0f);
            OWCinematicEditor.changeKeyframe(index, keyframe -> keyframe.withPose(view.position(), view.yaw(), view.pitch()));
            return "Image-clé " + (index + 1) + " déplacée ici";
        }))));
        root.then(Commands.literal("remove").then(key().executes(run(context -> {
            int index = single(context);
            OWCinematicEditor.remove(index);
            return "Image-clé " + (index + 1) + " supprimée";
        }))));
        root.then(Commands.literal("goto").then(key().executes(run(context -> {
            int index = single(context);
            OWKeyframe keyframe = requireKeyframes().keyframes().get(index);
            Minecraft mc = Minecraft.getInstance();
            mc.getConnection().sendCommand(String.format(Locale.ROOT, "tp @s %.2f %.2f %.2f %.1f %.1f", keyframe.position().x,
                    keyframe.position().y - mc.player.getEyeHeight(), keyframe.position().z, keyframe.yaw(), keyframe.pitch()));
            return "Placé sur l'image-clé " + (index + 1);
        }))));

        LiteralArgumentBuilder<CommandSourceStack> set = Commands.literal("set");
        RequiredArgumentBuilder<CommandSourceStack, String> setKey = key();
        NUMBERS.forEach((property, change) -> setKey.then(Commands.literal(property)
                .then(Commands.argument("value", FloatArgumentType.floatArg()).executes(run(context -> {
                    float value = FloatArgumentType.getFloat(context, "value");
                    OWCinematicEditor.changeKeyframes(selection(context), keyframe -> change.apply(keyframe, value));
                    return property + " = " + value;
                })))));
        setKey.then(Commands.literal("ease").then(Commands.argument("value", StringArgumentType.word()).suggests(names(OWEasing.values())).executes(run(context -> {
            OWEasing easing = parse(OWEasing.values(), StringArgumentType.getString(context, "value"));
            OWCinematicEditor.changeKeyframes(selection(context), keyframe -> keyframe.withEasing(easing));
            return "Courbe : " + easing.getSerializedName();
        }))));
        setKey.then(Commands.literal("filter").then(Commands.argument("value", StringArgumentType.word()).suggests(names(OWCinematicFilter.values())).executes(run(context -> {
            OWCinematicFilter filter = parse(OWCinematicFilter.values(), StringArgumentType.getString(context, "value"));
            OWCinematicEditor.changeKeyframes(selection(context), keyframe -> keyframe.withFilter(filter));
            return "Filtre : " + filter.getSerializedName();
        }))));
        root.then(set.then(setKey));

        root.then(Commands.literal("look").then(key()
                .then(Commands.literal("block").executes(run(context -> {
                    Vec3 point = aimedPoint();
                    return look(context, OWLookTarget.point(point), "le point visé");
                })))
                .then(Commands.literal("entity").executes(run(context -> {
                    Entity entity = aimedEntity();
                    return look(context, OWLookTarget.entity(entity.getUUID()), entity.getName().getString());
                })))
                .then(Commands.literal("me").executes(run(context -> look(context, OWLookTarget.viewer(), "le joueur"))))
                .then(Commands.literal("free").executes(run(context -> look(context, null, "l'angle enregistré"))))));

        RequiredArgumentBuilder<CommandSourceStack, String> fxKey = key();
        fxKey.then(Commands.literal("flash").then(seconds().executes(effect(context -> OWCinematicEffect.simple(OWCinematicEffect.Type.FLASH, duration(context), 1f, 0xFFFFFF)))));
        fxKey.then(Commands.literal("blackout").then(seconds().executes(effect(context -> OWCinematicEffect.simple(OWCinematicEffect.Type.BLACKOUT, duration(context), 1f, 0)))));
        fxKey.then(Commands.literal("shake").then(Commands.argument("strength", FloatArgumentType.floatArg(0f, 20f)).then(seconds()
                .executes(effect(context -> OWCinematicEffect.simple(OWCinematicEffect.Type.SHAKE, duration(context), FloatArgumentType.getFloat(context, "strength"), 0xFFFFFF))))));
        fxKey.then(Commands.literal("slowmotion").then(Commands.argument("factor", FloatArgumentType.floatArg(0f, 1f)).then(seconds()
                .executes(effect(context -> OWCinematicEffect.simple(OWCinematicEffect.Type.SLOW_MOTION, duration(context), FloatArgumentType.getFloat(context, "factor"), 0xFFFFFF))))));
        fxKey.then(Commands.literal("caption").then(seconds().then(Commands.argument("text", StringArgumentType.greedyString())
                .executes(effect(context -> OWCinematicEffect.caption(Component.translatable(StringArgumentType.getString(context, "text")), duration(context)))))));
        fxKey.then(title("title", OWCinematicEffect.TITLE_CENTER));
        fxKey.then(title("lowtitle", OWCinematicEffect.TITLE_LOW));
        fxKey.then(Commands.literal("sound").then(Commands.argument("id", ResourceLocationArgument.id())
                .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(BuiltInRegistries.SOUND_EVENT.keySet(), builder))
                .executes(effect(context -> OWCinematicEffect.sound(ResourceLocationArgument.getId(context, "id"), 1f, 1f)))));
        fxKey.then(Commands.literal("particles").then(Commands.argument("id", ResourceLocationArgument.id())
                .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(BuiltInRegistries.PARTICLE_TYPE.keySet(), builder))
                .then(Commands.argument("count", IntegerArgumentType.integer(1, 2000)).executes(effect(context ->
                        OWCinematicEffect.particles(ResourceLocationArgument.getId(context, "id"), aimedPoint(), IntegerArgumentType.getInteger(context, "count"), 0.6f))))));
        fxKey.then(Commands.literal("lightning").executes(effect(context -> OWCinematicEffect.lightning(aimedPoint()))));
        fxKey.then(Commands.literal("clear").executes(run(context -> {
            int index = single(context);
            OWCinematic draft = requireKeyframes();
            OWCinematicEditor.change(draft.keyframes(), draft.effects().stream().filter(effect -> effect.keyframe() != index).toList(), draft.settings());
            return "Effets de l'image-clé " + (index + 1) + " retirés";
        })));
        root.then(Commands.literal("fx").then(fxKey));

        root.then(Commands.literal("start")
                .then(Commands.literal("fade").then(seconds().executes(settings((context, now) -> now.withStart(duration(context), 0f)))))
                .then(Commands.literal("fly").then(seconds().executes(settings((context, now) -> now.withStart(0f, duration(context))))))
                .then(Commands.literal("cut").executes(settings((context, now) -> now.withStart(0f, 0f)))));
        root.then(Commands.literal("end")
                .then(Commands.literal("fade").then(seconds().executes(settings((context, now) -> now.withEnd(duration(context), 0f)))))
                .then(Commands.literal("fly").then(seconds().executes(settings((context, now) -> now.withEnd(0f, duration(context))))))
                .then(Commands.literal("cut").executes(settings((context, now) -> now.withEnd(0f, 0f)))));
        root.then(Commands.literal("tempo").then(Commands.argument("factor", FloatArgumentType.floatArg(0.05f, 20f))
                .executes(settings((context, now) -> now.withSpeed(FloatArgumentType.getFloat(context, "factor"))))));
        root.then(Commands.literal("handheld").then(Commands.argument("strength", FloatArgumentType.floatArg(0f, 10f))
                .executes(settings((context, now) -> now.withHandheld(FloatArgumentType.getFloat(context, "strength"))))));
        LiteralArgumentBuilder<CommandSourceStack> option = Commands.literal("option");
        OPTIONS.forEach((name, change) -> option.then(Commands.literal(name).then(Commands.argument("value", BoolArgumentType.bool())
                .executes(settings((context, now) -> change.apply(now, BoolArgumentType.getBool(context, "value")))))));
        root.then(option);
        root.then(Commands.literal("total").then(seconds().executes(run(context -> {
            requireKeyframes();
            OWCinematicEditor.rescale(duration(context));
            return "Durée totale : " + duration(context) + " s";
        }))));

        root.then(Commands.literal("play").executes(run(context -> play(0))).then(key().executes(run(context -> play(single(context))))));
        root.then(Commands.literal("stop").executes(run(context -> {
            OWCinematicPlayer.stop();
            return "Lecture arrêtée";
        })));
        root.then(Commands.literal("copy").executes(run(context -> {
            Minecraft.getInstance().keyboardHandler.setClipboard(OWCinematicJavaExport.export(requireKeyframes()));
            return "Code Java copié dans le presse-papiers";
        })).then(Commands.literal("relative").executes(run(context -> {
            OWCinematic draft = requireKeyframes();
            Minecraft.getInstance().keyboardHandler.setClipboard(OWCinematicJavaExport.export(relativeToPlayer(draft)));
            return "Code Java copié, positions relatives au joueur";
        }))));
        event.getDispatcher().register(root);
    }

    private static OWCinematic relativeToPlayer(OWCinematic draft) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 origin = mc.player.position();
        float yaw = mc.player.getYRot();
        List<OWKeyframe> keyframes = draft.keyframes().stream().map(keyframe -> keyframe
                .withPose(OWCinematic.toLocal(keyframe.position(), origin, yaw), keyframe.yaw() - yaw, keyframe.pitch())
                .withLookAt(keyframe.lookAt().map(target -> target.kind() == OWLookTarget.Kind.POINT
                        ? OWLookTarget.point(OWCinematic.toLocal(target.point(), origin, yaw)) : target).orElse(null))).toList();
        List<OWCinematicEffect> effects = draft.effects().stream().map(effect -> new OWCinematicEffect(effect.type(), effect.keyframe(), effect.delay(),
                effect.duration(), effect.strength(), effect.extra(), effect.color(), effect.text(), effect.subtitle(), effect.id(),
                effect.position().equals(Vec3.ZERO) ? Vec3.ZERO : OWCinematic.toLocal(effect.position(), origin, yaw))).toList();
        return new OWCinematic(draft.name(), keyframes, effects, draft.settings().withRelative(true), Optional.empty(), List.of());
    }

    private static String add(float seconds) throws CommandSyntaxException {
        requireDraft();
        OWCinematicEditor.add(OWCinematicEditor.capture(seconds));
        return "Image-clé " + OWCinematicEditor.draft().keyframes().size() + " ajoutée";
    }

    private static String cut(float fade) throws CommandSyntaxException {
        requireKeyframes();
        OWCinematicEditor.add(OWCinematicEditor.capture(0f).withCut(true, fade));
        return "Nouveau plan : image-clé " + OWCinematicEditor.draft().keyframes().size();
    }

    private static String play(int index) throws CommandSyntaxException {
        requireKeyframes();
        OWCinematicEditor.preview(index);
        return "Lecture";
    }

    private static String look(CommandContext<CommandSourceStack> context, OWLookTarget target, String label) throws CommandSyntaxException {
        OWCinematicEditor.changeKeyframes(selection(context), keyframe -> keyframe.withLookAt(target));
        return "La caméra regarde " + label;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> title(String name, float height) {
        return Commands.literal(name).then(seconds().then(Commands.argument("text", StringArgumentType.greedyString()).executes(effect(context -> {
            String[] parts = StringArgumentType.getString(context, "text").split("\\|", 2);
            return OWCinematicEffect.title(Component.translatable(parts[0].trim()), parts.length > 1 ? Component.translatable(parts[1].trim()) : null, duration(context), height);
        }))));
    }

    private static Vec3 aimedPoint() {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 from = camera.getPosition();
        Vec3 to = from.add(new Vec3(camera.getLookVector()).scale(AIM_RANGE));
        return mc.level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player)).getLocation();
    }

    private static Entity aimedEntity() throws CommandSyntaxException {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 from = camera.getPosition();
        Vec3 to = aimedPoint();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(mc.player, from, to, new AABB(from, to).inflate(1.0),
                entity -> !entity.isSpectator() && entity.isPickable(), from.distanceToSqr(to));
        if (hit == null) throw error("Aucune créature dans le viseur");
        return hit.getEntity();
    }

    private static OWCinematic requireDraft() throws CommandSyntaxException {
        OWCinematic draft = OWCinematicEditor.draft();
        if (draft == null) throw error("Aucune cinématique ouverte : commencer par /cine new <nom>");
        return draft;
    }

    private static OWCinematic requireKeyframes() throws CommandSyntaxException {
        OWCinematic draft = requireDraft();
        if (draft.keyframes().isEmpty()) throw error("Aucune image-clé pour l'instant : /cine add");
        return draft;
    }

    private static List<Integer> selection(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        int count = requireKeyframes().keyframes().size();
        String text = StringArgumentType.getString(context, "key");
        if (text.equals("all")) return IntStream.range(0, count).boxed().toList();
        if (text.equals("last")) return List.of(count - 1);
        try {
            int index = Integer.parseInt(text) - 1;
            if (index >= 0 && index < count) return List.of(index);
        } catch (NumberFormatException ignored) {
        }
        throw error("Image-clé inconnue : « " + text + " » (1 à " + count + ", last ou all)");
    }

    private static int single(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        List<Integer> selection = selection(context);
        return selection.get(selection.size() - 1);
    }

    private static float duration(CommandContext<CommandSourceStack> context) {
        return FloatArgumentType.getFloat(context, "seconds");
    }

    private static RequiredArgumentBuilder<CommandSourceStack, String> name() {
        return Commands.argument("name", StringArgumentType.word());
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Float> seconds() {
        return Commands.argument("seconds", FloatArgumentType.floatArg(0f, 3600f));
    }

    private static RequiredArgumentBuilder<CommandSourceStack, String> key() {
        return Commands.argument("key", StringArgumentType.word()).suggests((context, builder) -> {
            OWCinematic draft = OWCinematicEditor.draft();
            int count = draft == null ? 0 : draft.keyframes().size();
            return SharedSuggestionProvider.suggest(Stream.concat(IntStream.rangeClosed(1, count).mapToObj(Integer::toString),
                    Stream.of("last", "all")), builder);
        });
    }

    private static SuggestionProvider<CommandSourceStack> names(Enum<?>[] values) {
        return (context, builder) -> SharedSuggestionProvider.suggest(Arrays.stream(values).map(value -> value.name().toLowerCase(Locale.ROOT)), builder);
    }

    private static <T extends Enum<T>> T parse(T[] values, String text) throws CommandSyntaxException {
        for (T value : values) if (value.name().equalsIgnoreCase(text)) return value;
        throw error("Valeur inconnue : « " + text + " »");
    }

    @FunctionalInterface
    private interface SettingsChange {
        OWCinematic.Settings apply(CommandContext<CommandSourceStack> context, OWCinematic.Settings settings);
    }

    private static Command<CommandSourceStack> settings(SettingsChange change) {
        return run(context -> {
            requireDraft();
            OWCinematicEditor.changeSettings(now -> change.apply(context, now));
            return "Réglage appliqué";
        });
    }

    private static Command<CommandSourceStack> effect(EffectFactory factory) {
        return run(context -> {
            int index = single(context);
            OWCinematicEditor.addEffect(factory.create(context).at(index, 0f));
            return "Effet ajouté à l'image-clé " + (index + 1);
        });
    }

    private static Command<CommandSourceStack> run(Action action) {
        return context -> {
            try {
                String message = action.run(context);
                context.getSource().sendSuccess(() -> Component.literal(message).withColor(0xE8DCC0), false);
                return 1;
            } catch (IOException exception) {
                throw error("Fichier illisible : " + exception.getMessage());
            }
        };
    }

    private static CommandSyntaxException error(String message) {
        return new SimpleCommandExceptionType(Component.literal(message)).create();
    }
}
