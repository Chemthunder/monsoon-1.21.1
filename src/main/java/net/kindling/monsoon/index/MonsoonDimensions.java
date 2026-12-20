package net.kindling.monsoon.index;

import net.kindling.monsoon.Monsoon;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.World;

public interface MonsoonDimensions {
    RegistryKey<World> AIRSHIP = create("airship");

    private static RegistryKey<World> create(String name) {
        return RegistryKey.of(RegistryKeys.WORLD, Monsoon.id(name));
    }
}