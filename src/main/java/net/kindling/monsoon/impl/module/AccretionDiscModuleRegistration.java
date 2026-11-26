package net.kindling.monsoon.impl.module;

import com.mojang.serialization.MapCodec;
import foundry.veil.api.quasar.data.ParticleModuleTypeRegistry;
import foundry.veil.api.quasar.data.module.ModuleType;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class AccretionDiscModuleRegistration {
    public static final ModuleType<AccretionDiscModuleData> TYPE =
            Registry.register(
                    ParticleModuleTypeRegistry.REGISTRY,
                    Identifier.of("monsoon", "accretion_disc"),
                    new ModuleType<>() {
                        @Override
                        public MapCodec<AccretionDiscModuleData> codec() {
                            return AccretionDiscModuleData.CODEC;
                        }

                        @Override
                        public java.util.function.Supplier<AccretionDiscModuleData> defaultValue() {
                            return () -> new AccretionDiscModuleData(
                                    0.35,
                                    0.12,
                                    0.003,
                                    0.08,
                                    0.92,
                                    12.0,
                                    1.0F
                            );
                        }
                    }
            );

    private AccretionDiscModuleRegistration() {
    }

    public static void init() {
    }
}