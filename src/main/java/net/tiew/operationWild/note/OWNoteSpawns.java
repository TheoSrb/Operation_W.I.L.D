package net.tiew.operationWild.note;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.tiew.operationWild.OperationWild;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class OWNoteSpawns extends SavedData {

    public static final long NO_STRUCTURE = Long.MIN_VALUE;

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String NAME = "ow_note_spawns";
    private static volatile @Nullable OWNoteSpawns active;

    private record Spot(long pos, long structure) {
    }

    private final Map<String, List<Spot>> spots = new HashMap<>();

    public static @Nullable OWNoteSpawns get() {
        return active;
    }

    private static String key(ServerLevel level, String note) {
        return level.dimension().location() + "|" + note;
    }

    public synchronized boolean claim(ServerLevel level, String note, BlockPos pos, int gap, long structure) {
        List<Spot> taken = spots.computeIfAbsent(key(level, note), unused -> new ArrayList<>());
        for (Spot spot : taken) {
            if (spot.pos() == pos.asLong()) return true;
            if (structure != NO_STRUCTURE && spot.structure() == structure) return false;
            if (BlockPos.of(spot.pos()).distSqr(pos) < (double) gap * gap) return false;
        }
        taken.add(new Spot(pos.asLong(), structure));
        setDirty();
        return true;
    }

    public synchronized List<BlockPos> positions(ServerLevel level, String note) {
        return spots.getOrDefault(key(level, note), List.of()).stream().map(spot -> BlockPos.of(spot.pos())).toList();
    }

    private static OWNoteSpawns load(CompoundTag tag, HolderLookup.Provider registries) {
        OWNoteSpawns spawns = new OWNoteSpawns();
        for (Tag entry : tag.getList("spots", Tag.TAG_COMPOUND)) {
            CompoundTag spot = (CompoundTag) entry;
            spawns.spots.computeIfAbsent(spot.getString("key"), unused -> new ArrayList<>())
                    .add(new Spot(spot.getLong("pos"), spot.getLong("structure")));
        }
        return spawns;
    }

    @Override
    public synchronized CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        spots.forEach((key, taken) -> taken.forEach(spot -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("key", key);
            entry.putLong("pos", spot.pos());
            entry.putLong("structure", spot.structure());
            list.add(entry);
        }));
        tag.put("spots", list);
        return tag;
    }

    private static void open(Object level) {
        if (level instanceof ServerLevel server && server.dimension() == Level.OVERWORLD) {
            active = server.getDataStorage().computeIfAbsent(new SavedData.Factory<>(OWNoteSpawns::new, OWNoteSpawns::load, null), NAME);
        }
    }

    @SubscribeEvent
    public static void onSpawnSearch(LevelEvent.CreateSpawnPosition event) {
        open(event.getLevel());
    }

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        open(event.getLevel());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        active = null;
    }

    private static List<String> problems(RegistryAccess registries, OWNote note) {
        List<String> problems = new ArrayList<>();
        for (String line : note.spawns()) {
            OWSpawnRule rule = OWSpawnRule.of(line);
            if (rule.error() != null) problems.add(rule.error());
            OWSpawnRule.unknown(registries.registryOrThrow(Registries.BIOME), rule.biomes()).forEach(name -> problems.add("biome inconnu : " + name));
            OWSpawnRule.unknown(registries.registryOrThrow(Registries.STRUCTURE), rule.structures()).forEach(name -> problems.add("structure inconnue : " + name));
            OWSpawnRule.unknown(registries.registryOrThrow(Registries.BLOCK), rule.on()).forEach(name -> problems.add("bloc inconnu : " + name));
            OWSpawnRule.unknown(registries.registryOrThrow(Registries.BLOCK), rule.near()).forEach(name -> problems.add("bloc inconnu : " + name));
        }
        return problems;
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        for (OWNote note : OWNotes.all()) {
            problems(event.getServer().registryAccess(), note).forEach(problem -> LOGGER.warn("Note {} : {}", note.id(), problem));
        }
    }

    private static int list(CommandSourceStack source) {
        OWNoteSpawns spawns = active;
        if (spawns == null) return 0;
        for (OWNote note : OWNotes.all()) {
            int count = spawns.positions(source.getLevel(), note.id()).size();
            source.sendSuccess(() -> Component.literal(note.id() + " : " + count), false);
            problems(source.registryAccess(), note).forEach(problem -> source.sendFailure(Component.literal(note.id() + " : " + problem)));
        }
        return 1;
    }

    private static int locate(CommandSourceStack source, String id) {
        OWNoteSpawns spawns = active;
        OWNote note = OWNotes.get(id);
        BlockPos from = BlockPos.containing(source.getPosition());
        BlockPos nearest = spawns == null || note == null ? null : spawns.positions(source.getLevel(), id).stream()
                .min(Comparator.comparingDouble(from::distSqr)).orElse(null);
        if (nearest == null) {
            source.sendFailure(Component.literal(id + " : 0"));
            return 0;
        }
        Component coordinates = ComponentUtils.wrapInSquareBrackets(Component.translatable("chat.coordinates", nearest.getX(), nearest.getY(), nearest.getZ()))
                .withStyle(style -> style.withColor(net.minecraft.ChatFormatting.GREEN).withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND,
                        "/tp @s " + nearest.getX() + " " + nearest.getY() + " " + nearest.getZ())));
        int distance = (int) Math.sqrt(from.distSqr(nearest));
        source.sendSuccess(() -> Component.empty().append(note.heading()).append(" : ").append(coordinates).append(" à " + distance + " blocs"), false);
        return 1;
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ownote").requires(source -> source.hasPermission(2))
                .executes(context -> list(context.getSource()))
                .then(Commands.argument("note", StringArgumentType.word())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(OWNotes.all().stream().map(OWNote::id), builder))
                        .executes(context -> locate(context.getSource(), StringArgumentType.getString(context, "note")))));
    }
}
