package net.tiew.operationWild.particle;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tiew.operationWild.OperationWild;

import java.util.function.Supplier;

public class OWParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, OperationWild.MOD_ID);
    public static void register(IEventBus bus) { PARTICLE_TYPES.register(bus);}

    public static final Supplier<SimpleParticleType> ELECTRIC_PARTICLES = PARTICLE_TYPES.register("electric_particles", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> NAP_PARTICLES = PARTICLE_TYPES.register("nap_particles", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> TRANQUILIZER_DART_TRAIL = PARTICLE_TYPES.register("tranquilizer_dart_trail", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> WIND_TRAIL = PARTICLE_TYPES.register("wind_trail", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> GOLD_TRAIL_PARTICLE = PARTICLE_TYPES.register("gold_trail_particle", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> WATER_JET_PARTICLE = PARTICLE_TYPES.register("water_jet_particle", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> WATER_SPLAT_PARTICLE = PARTICLE_TYPES.register("water_splat_particle", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> DIZZY_STAR = PARTICLE_TYPES.register("dizzy_star", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> AIM_MARKER = PARTICLE_TYPES.register("aim_marker", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> FROST_PATCH = PARTICLE_TYPES.register("frost_patch", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> OIL_SMOKE = PARTICLE_TYPES.register("oil_smoke", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> TOXIC_MIST = PARTICLE_TYPES.register("toxic_mist", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> GROUND_HAZE = PARTICLE_TYPES.register("ground_haze", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> TEMPLE_DUST = PARTICLE_TYPES.register("temple_dust", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> MIDNIGHT_VAPOR = PARTICLE_TYPES.register("midnight_vapor", () -> new SimpleParticleType(false));
    public static final Supplier<ParticleType<EmpressFxOptions>> PLANT_EMPRESS_FX = PARTICLE_TYPES.register("plant_empress_fx", () -> new ParticleType<EmpressFxOptions>(true) {
        @Override
        public MapCodec<EmpressFxOptions> codec() {
            return EmpressFxOptions.CODEC;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, EmpressFxOptions> streamCodec() {
            return EmpressFxOptions.STREAM_CODEC;
        }
    });
}
