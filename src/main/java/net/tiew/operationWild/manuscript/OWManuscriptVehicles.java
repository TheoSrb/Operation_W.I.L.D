package net.tiew.operationWild.manuscript;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.misc.Submarine;

import java.util.List;

public final class OWManuscriptVehicles {

    private OWManuscriptVehicles() {
    }

    public static List<EntityType<? extends Submarine>> types() {
        return List.of(OWEntityRegistry.SEABUG.get(), OWEntityRegistry.SEAWRAITH.get(), OWEntityRegistry.SEACRAWLER.get(), OWEntityRegistry.SEATITAN.get());
    }

    public static String id(EntityType<?> vehicle) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(vehicle).getPath();
    }
}
