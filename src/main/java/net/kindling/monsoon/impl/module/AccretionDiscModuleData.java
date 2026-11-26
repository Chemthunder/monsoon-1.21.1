package net.kindling.monsoon.impl.module;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import foundry.veil.api.quasar.data.module.ModuleType;
import foundry.veil.api.quasar.data.module.ParticleModuleData;
import foundry.veil.api.quasar.particle.ParticleModuleSet;

public record AccretionDiscModuleData(
        double orbitSpeed,
        double orbitResponse,
        double inwardStrength,
        double verticalStrength,
        double verticalDamping,
        double range,
        float strength
) implements ParticleModuleData {

    public static final MapCodec<AccretionDiscModuleData> CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    com.mojang.serialization.Codec.DOUBLE
                            .fieldOf("orbit_speed")
                            .forGetter(AccretionDiscModuleData::orbitSpeed),
                    com.mojang.serialization.Codec.DOUBLE
                            .fieldOf("orbit_response")
                            .forGetter(AccretionDiscModuleData::orbitResponse),
                    com.mojang.serialization.Codec.DOUBLE
                            .fieldOf("inward_strength")
                            .forGetter(AccretionDiscModuleData::inwardStrength),
                    com.mojang.serialization.Codec.DOUBLE
                            .fieldOf("vertical_strength")
                            .forGetter(AccretionDiscModuleData::verticalStrength),
                    com.mojang.serialization.Codec.DOUBLE
                            .fieldOf("vertical_damping")
                            .forGetter(AccretionDiscModuleData::verticalDamping),
                    com.mojang.serialization.Codec.DOUBLE
                            .fieldOf("range")
                            .forGetter(AccretionDiscModuleData::range),
                    com.mojang.serialization.Codec.FLOAT
                            .fieldOf("strength")
                            .forGetter(AccretionDiscModuleData::strength)
            ).apply(instance, AccretionDiscModuleData::new));

    @Override
    public void addModules(ParticleModuleSet.Builder builder) {
        builder.addModule(new AccretionDiscModule(
                orbitSpeed,
                orbitResponse,
                inwardStrength,
                verticalStrength,
                verticalDamping,
                range,
                strength
        ));
    }

    @Override
    public ModuleType<?> getType() {
        return AccretionDiscModuleRegistration.TYPE;
    }
}