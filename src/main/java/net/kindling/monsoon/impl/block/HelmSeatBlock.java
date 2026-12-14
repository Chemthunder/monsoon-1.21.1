package net.kindling.monsoon.impl.block;

import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.math.BoundingBox3i;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.kindling.monsoon.impl.entity.SeatEntity;
import net.kindling.monsoon.impl.index.MonsoonEntities;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.*;

public class HelmSeatBlock extends Block {
    private static final int MAX_BLOCKS = 2048;

    public HelmSeatBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }

        List<SeatEntity> existingSeats = world.getEntitiesByClass(SeatEntity.class, new Box(pos), entity -> true);
        if (!existingSeats.isEmpty()) {
            return ActionResult.PASS;
        }

        SeatEntity seat = new SeatEntity(MonsoonEntities.SEAT, world);
        seat.setPosition(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5);
        world.spawnEntity(seat);
        player.startRiding(seat);

        if (!SableCompanion.INSTANCE.isInPlotGrid(world, pos) && world instanceof ServerWorld serverWorld) {
            Set<BlockPos> blocks = gatherBlocks(serverWorld, pos, MAX_BLOCKS);

            if (blocks.isEmpty()) {
                player.sendMessage(Text.literal("Structure too large or invalid to assemble!"), true);
            } else {
                BoundingBox3i bounds = computeBounds(blocks);
                ServerSubLevel subLevel = SubLevelAssemblyHelper.assembleBlocks(serverWorld, pos, blocks, bounds);
                if (subLevel == null) {
                    player.sendMessage(Text.literal("Failed to assemble sub-level!"), true);
                }
            }
        }

        return ActionResult.CONSUME;
    }

    private Set<BlockPos> gatherBlocks(ServerWorld world, BlockPos origin, int maxBlocks) {
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();

        visited.add(origin);
        queue.add(origin);

        while (!queue.isEmpty()) {
            BlockPos current = queue.poll();

            for (Direction dir : Direction.values()) {
                BlockPos next = current.offset(dir);
                if (visited.contains(next)) continue;

                BlockState nextState = world.getBlockState(next);
                if (!nextState.isAir() && nextState.getFluidState().isEmpty() && nextState.getHardness(world, next) >= 0) {
                    visited.add(next);
                    if (visited.size() > maxBlocks) {
                        return Collections.emptySet();
                    }
                    queue.add(next);
                }
            }
        }
        return visited;
    }

    private BoundingBox3i computeBounds(Iterable<BlockPos> blocks) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;

        for (BlockPos p : blocks) {
            if (p.getX() < minX) minX = p.getX();
            if (p.getY() < minY) minY = p.getY();
            if (p.getZ() < minZ) minZ = p.getZ();
            if (p.getX() > maxX) maxX = p.getX();
            if (p.getY() > maxY) maxY = p.getY();
            if (p.getZ() > maxZ) maxZ = p.getZ();
        }
        return new BoundingBox3i(minX, minY, minZ, maxX, maxY, maxZ);
    }
}
