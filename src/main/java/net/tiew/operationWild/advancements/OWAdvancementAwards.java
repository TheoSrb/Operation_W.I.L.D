package net.tiew.operationWild.advancements;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

public final class OWAdvancementAwards {

    private OWAdvancementAwards() {
    }

    public static void grant(@Nullable Entity recipient, ResourceLocation id) {
        if (!(recipient instanceof ServerPlayer player)) return;
        AdvancementHolder advancement = player.server.getAdvancements().get(id);
        if (advancement == null) return;
        PlayerAdvancements progress = player.getAdvancements();
        for (String criterion : progress.getOrStartProgress(advancement).getRemainingCriteria()) {
            progress.award(advancement, criterion);
        }
    }

    public static void grantToPassengers(Entity vehicle, ResourceLocation id) {
        for (Entity passenger : vehicle.getPassengers()) grant(passenger, id);
    }

    public static void grantTaming(ServerPlayer player, EntityType<?> species, ResourceLocation id) {
        grant(player, id);
        recordSpecies(player, BuiltInRegistries.ENTITY_TYPE.getKey(species).getPath());
    }

    public static void refreshCollections(ServerPlayer player) {
        OWAdvancements.TAMING.forEach((species, id) -> {
            AdvancementHolder advancement = player.server.getAdvancements().get(id);
            if (advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone()) {
                recordSpecies(player, species);
            }
        });
    }

    private static void recordSpecies(ServerPlayer player, String species) {
        grant(player, OWAdvancements.FIRST_FRIEND);
        award(player, OWAdvancements.WELL_FILLED_NOTEBOOK, species);
        OWAdvancements.COLLECTIONS.keySet().forEach(collection -> award(player, collection, species));
    }

    private static void award(ServerPlayer player, ResourceLocation id, String criterion) {
        AdvancementHolder advancement = player.server.getAdvancements().get(id);
        if (advancement != null) player.getAdvancements().award(advancement, criterion);
    }
}
