package net.tiew.operationWild.entity.misc;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.Locale;

public enum SubmarineModule {
    HULL_REINFORCEMENT_1(Fleet.ALL),
    HULL_REINFORCEMENT_2(Fleet.ALL),
    ELECTRIC_INSULATION(Fleet.ALL),
    POWER_SAVER(Fleet.ALL),
    RECHARGE_TURBINE(Fleet.ALL),
    AUTO_REPAIR(Fleet.ALL),
    LONG_RANGE_LIGHTS(Fleet.ALL),
    SILENT_LIGHTS(Fleet.ALL),
    STEAM_PURGE(Fleet.SQUID_PREY, 2, 3600),
    RACING_PROPELLER(Fleet.BUG),
    LIGHT_DECOY(Fleet.BUG, 0, 1200),
    EMERGENCY_EJECTION(Fleet.BUG),
    SILENT_ENGINE(Fleet.WRAITH),
    SONAR(Fleet.WRAITH, 0, 300),
    INK_CLOUD(Fleet.WRAITH, 1, 800),
    EXTENDED_HOLD(Fleet.CRAWLER),
    CHARGING_STATION(Fleet.CRAWLER),
    OXYGEN_HALO(Fleet.CRAWLER),
    MOTHER_BEACON(Fleet.CRAWLER),
    HEAVY_SOLES(Fleet.TITAN),
    CAPACITOR(Fleet.TITAN),
    TERRAIN_SCANNER(Fleet.TITAN, 0, 300),
    DOUBLE_JUMP(Fleet.TITAN),
    VERSATILITY(Fleet.TITAN),
    AUXILIARY_TANK(Fleet.TITAN);

    public static final int ABILITY_SLOTS = 3;
    private static final int PASSIVE = -1;

    private final List<String> vehicles;
    private final int abilitySlot;
    private final int cooldown;

    SubmarineModule(List<String> vehicles) {
        this(vehicles, PASSIVE, 0);
    }

    SubmarineModule(List<String> vehicles, int abilitySlot, int cooldown) {
        this.vehicles = vehicles;
        this.abilitySlot = abilitySlot;
        this.cooldown = cooldown;
    }

    public int bit() {
        return 1 << ordinal();
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public List<String> getVehicles() {
        return vehicles;
    }

    public boolean fits(EntityType<?> vehicle) {
        return vehicles.contains(BuiltInRegistries.ENTITY_TYPE.getKey(vehicle).getPath());
    }

    public int getAbilitySlot() {
        return abilitySlot;
    }

    public int getCooldown() {
        return cooldown;
    }

    public int exclusionMask() {
        return switch (this) {
            case HULL_REINFORCEMENT_1, HULL_REINFORCEMENT_2 -> HULL_REINFORCEMENT_1.bit() | HULL_REINFORCEMENT_2.bit();
            default -> bit();
        };
    }

    private static final class Fleet {
        static final List<String> BUG = List.of("seabug");
        static final List<String> WRAITH = List.of("seawraith");
        static final List<String> CRAWLER = List.of("seacrawler");
        static final List<String> TITAN = List.of("seatitan");
        static final List<String> SQUID_PREY = List.of("seabug", "seawraith", "seatitan");
        static final List<String> ALL = List.of("seabug", "seawraith", "seacrawler", "seatitan");
    }
}
