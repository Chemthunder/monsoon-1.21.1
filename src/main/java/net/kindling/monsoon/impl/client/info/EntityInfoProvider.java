package net.kindling.monsoon.impl.client.info;

import net.minecraft.entity.Entity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface EntityInfoProvider {
    List<InfoSection> describe(World world, Entity entity, @Nullable EntityHitResult hit);

    default void beforeBackground(World world, Entity entity) {
    }
}