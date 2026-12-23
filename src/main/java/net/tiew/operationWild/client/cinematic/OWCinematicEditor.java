package net.tiew.operationWild.client.cinematic;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.cinematic.OWCinematic;
import net.tiew.operationWild.cinematic.OWCinematicEffect;
import net.tiew.operationWild.cinematic.OWCinematicPath;
import net.tiew.operationWild.cinematic.OWKeyframe;
import net.tiew.operationWild.core.OWKeysBinding;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWCinematicEditor {

    public static final float DEFAULT_SECONDS = 3f;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int HISTORY = 64;

    private static @Nullable OWCinematic draft;
    private static @Nullable OWCinematicPath path;
    private static final Deque<OWCinematic> undo = new ArrayDeque<>();

    private OWCinematicEditor() {
    }

    static @Nullable OWCinematic draft() {
        return draft;
    }

    static @Nullable OWCinematicPath path() {
        return path;
    }

    static void open(OWCinematic cinematic) {
        undo.clear();
        draft = cinematic;
        rebuild();
    }

    static OWCinematic empty(String name) {
        return new OWCinematic(name, List.of(), List.of(), OWCinematic.Settings.DEFAULT, Optional.empty(), List.of());
    }

    static void close() {
        draft = null;
        path = null;
        undo.clear();
    }

    static boolean undo() {
        if (undo.isEmpty()) return false;
        draft = undo.pop();
        rebuild();
        return true;
    }

    static void change(List<OWKeyframe> keyframes, List<OWCinematicEffect> effects, OWCinematic.Settings settings) {
        undo.push(draft);
        while (undo.size() > HISTORY) undo.removeLast();
        draft = new OWCinematic(draft.name(), keyframes, effects, settings, Optional.empty(), List.of());
        rebuild();
    }

    static void changeKeyframe(int index, UnaryOperator<OWKeyframe> change) {
        List<OWKeyframe> keyframes = new ArrayList<>(draft.keyframes());
        keyframes.set(index, change.apply(keyframes.get(index)));
        change(keyframes, draft.effects(), draft.settings());
    }

    static void changeKeyframes(List<Integer> indices, UnaryOperator<OWKeyframe> change) {
        List<OWKeyframe> keyframes = new ArrayList<>(draft.keyframes());
        for (int index : indices) keyframes.set(index, change.apply(keyframes.get(index)));
        change(keyframes, draft.effects(), draft.settings());
    }

    static void changeSettings(UnaryOperator<OWCinematic.Settings> change) {
        change(draft.keyframes(), draft.effects(), change.apply(draft.settings()));
    }

    static void addEffect(OWCinematicEffect effect) {
        List<OWCinematicEffect> effects = new ArrayList<>(draft.effects());
        effects.add(effect);
        change(draft.keyframes(), effects, draft.settings());
    }

    static void add(OWKeyframe keyframe) {
        insert(draft.keyframes().size(), keyframe);
    }

    static void insert(int index, OWKeyframe keyframe) {
        List<OWKeyframe> keyframes = new ArrayList<>(draft.keyframes());
        keyframes.add(index, keyframe);
        List<OWCinematicEffect> effects = draft.effects().stream()
                .map(effect -> effect.keyframe() >= index ? effect.at(effect.keyframe() + 1, effect.delay()) : effect).toList();
        change(keyframes, effects, draft.settings());
    }

    static void remove(int index) {
        List<OWKeyframe> keyframes = new ArrayList<>(draft.keyframes());
        keyframes.remove(index);
        List<OWCinematicEffect> effects = draft.effects().stream().filter(effect -> effect.keyframe() != index)
                .map(effect -> effect.keyframe() > index ? effect.at(effect.keyframe() - 1, effect.delay()) : effect).toList();
        change(keyframes, effects, draft.settings());
    }

    static OWKeyframe capture(float seconds) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        OWKeyframe keyframe = OWKeyframe.of(round(camera.getPosition()), round(camera.getYRot()), round(camera.getXRot()));
        return draft == null || draft.keyframes().isEmpty() ? keyframe : keyframe.withSeconds(seconds);
    }

    static void preview(int fromKeyframe) {
        if (draft == null || path == null) return;
        OWCinematicPlayer.play(draft, OWCinematicPlayer.LOCAL, path.keyframeTime(fromKeyframe));
    }

    static void rescale(float seconds) {
        double current = path.duration();
        if (current <= 0.0) return;
        double factor = seconds / current;
        List<OWKeyframe> keyframes = new ArrayList<>();
        for (int i = 0; i < draft.keyframes().size(); i++) {
            double length = i == 0 ? 0.0 : path.keyframeTime(i) - path.keyframeTime(i - 1);
            OWKeyframe keyframe = draft.keyframes().get(i);
            keyframes.add(i == 0 || keyframe.timing().cut() ? keyframe : keyframe.withSeconds((float) (length * factor)));
        }
        change(keyframes, draft.effects(), draft.settings());
    }

    private static void rebuild() {
        path = draft == null || draft.keyframes().isEmpty() ? null : draft.path(OWCinematicPath.Defaults.SERVER);
    }

    private static Vec3 round(Vec3 position) {
        return new Vec3(round(position.x), round(position.y), round(position.z));
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static float round(float value) {
        return Math.round(value * 10f) / 10f;
    }

    static Path folder() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("ow_cinematics");
    }

    static List<String> saved() {
        if (!Files.isDirectory(folder())) return List.of();
        try (Stream<Path> files = Files.list(folder())) {
            return files.map(file -> file.getFileName().toString()).filter(name -> name.endsWith(".json"))
                    .map(name -> name.substring(0, name.length() - 5)).sorted().toList();
        } catch (IOException exception) {
            return List.of();
        }
    }

    static Path save() throws IOException {
        JsonElement json = OWCinematic.CODEC.encodeStart(ops(), draft).getOrThrow(IOException::new);
        Files.createDirectories(folder());
        Path file = folder().resolve(draft.name() + ".json");
        Files.writeString(file, GSON.toJson(json));
        return file;
    }

    static OWCinematic load(String name) throws IOException {
        try {
            JsonElement json = JsonParser.parseString(Files.readString(folder().resolve(name + ".json")));
            return OWCinematic.CODEC.parse(ops(), json).getOrThrow(IOException::new);
        } catch (JsonParseException exception) {
            throw new IOException(exception);
        }
    }

    private static DynamicOps<JsonElement> ops() {
        return Minecraft.getInstance().level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
    }

    static void message(String text) {
        Minecraft.getInstance().gui.setOverlayMessage(Component.literal(text).withColor(0xE8DCC0), false);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (OWKeysBinding.OW_CINEMATIC_ADD.consumeClick()) {
            if (draft == null || OWCinematicPlayer.isActive()) continue;
            add(capture(DEFAULT_SECONDS));
            message("Image-clé " + draft.keyframes().size() + " ajoutée");
        }
        while (OWKeysBinding.OW_CINEMATIC_PLAY.consumeClick()) {
            if (draft == null || OWCinematicPlayer.isActive()) continue;
            preview(0);
        }
    }
}
