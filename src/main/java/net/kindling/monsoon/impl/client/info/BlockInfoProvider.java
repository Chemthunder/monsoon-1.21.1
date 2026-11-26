package net.kindling.monsoon.impl.client.info;

import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface BlockInfoProvider {
    List<InfoSection> describe(World world, BlockPos pos, BlockState state, @Nullable BlockHitResult hit);

    default void beforeBackground(World world, BlockPos pos, BlockState state) {
    }

    default @Nullable BlockBox getGroup(World world, BlockPos pos, BlockState state) {
        return null;
    }
}