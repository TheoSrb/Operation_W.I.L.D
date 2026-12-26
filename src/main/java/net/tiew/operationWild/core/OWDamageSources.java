package net.tiew.operationWild.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;
import java.util.Random;

public class OWDamageSources {

    // Sélection aléatoire de messages de mort côté serveur uniquement. java.util.Random est thread-safe ;
    // final pour éviter toute réaffectation partagée.
    private static final Random random = new Random();

    public static DamageSource createWaterPressureDamage(ServerLevel level) {
        return new DamageSource(
                level.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DamageTypes.GENERIC)
        ) {
            @Override
            public Component getLocalizedDeathMessage(LivingEntity entity) {
                Component[] messages = {
                        Component.translatable("death.attack.water_pressure", entity.getDisplayName()),
                        Component.translatable("death.attack.water_pressure2", entity.getDisplayName())
                };
                return messages[random.nextInt(messages.length)];
            }
        };
    }

    public static DamageSource createFallingRockDamage(ServerLevel level) {
        return new DamageSource(
                level.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DamageTypes.FALLING_BLOCK)
        ) {
            @Override
            public Component getLocalizedDeathMessage(LivingEntity entity) {
                return Component.translatable("death.attack.abyss_rock", entity.getDisplayName());
            }
        };
    }

    public static DamageSource createToxicMistDamage(ServerLevel level) {
        return new DamageSource(
                level.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DamageTypes.GENERIC)
        ) {
            @Override
            public Component getLocalizedDeathMessage(LivingEntity entity) {
                return Component.translatable(random.nextBoolean() ? "death.attack.toxic_mist" : "death.attack.toxic_mist2", entity.getDisplayName());
            }
        };
    }

    public static DamageSource createElectrifiedDamage(ServerLevel level, @Nullable Entity attacker) {
        return new DamageSource(
                level.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DamageTypes.GENERIC),
                attacker
        ) {
            @Override
            public Component getLocalizedDeathMessage(LivingEntity entity) {
                if (attacker != null) {
                    Component[] messages = {
                            Component.translatable("death.attack.electrified", entity.getDisplayName(), attacker.getDisplayName()),
                            Component.translatable("death.attack.electrified2", entity.getDisplayName(), attacker.getDisplayName())
                    };
                    return messages[random.nextInt(messages.length)];
                } else {
                    return Component.translatable("death.attack.electrified2", entity.getDisplayName());
                }
            }
        };
    }

}
