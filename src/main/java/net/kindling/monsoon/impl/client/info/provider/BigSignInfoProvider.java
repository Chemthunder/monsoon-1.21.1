package net.kindling.monsoon.impl.client.info.provider;

import net.kindling.monsoon.impl.block.BigSignBlock;
import net.kindling.monsoon.impl.client.info.BlockInfoProvider;
import net.kindling.monsoon.impl.client.info.InfoSection;
import net.kindling.monsoon.impl.client.info.TooltipBorder;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BigSignInfoProvider implements BlockInfoProvider {
    private static final int RED_TOP    = 0x50FF4040;
    private static final int RED_BOTTOM = 0x50800000;

    private static final int GREEN_TOP    = 0x5040FF40;
    private static final int GREEN_BOTTOM = 0x50008000;

    private boolean newTasks = false;

    @Override
    public List<InfoSection> describe(World world, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!(state.getBlock() instanceof BigSignBlock)) {
            return List.of();
        }

        Text heading = newTasks
                ? Text.literal("New Tasks!").formatted(Formatting.GOLD)
                : Text.literal("Tasks").formatted(Formatting.WHITE);

        return List.of(InfoSection.of(
                heading,
                List.of(Text.literal("\u2610 Load the Docking Bay").formatted(Formatting.GRAY))
        ));
    }

    @Override
    public void beforeBackground(World world, BlockPos pos, BlockState state) {
        if (!(world.getBlockState(pos).getBlock() instanceof BigSignBlock)) return;
        if (newTasks) {
            TooltipBorder.mark(GREEN_TOP, GREEN_BOTTOM);
        } else {
            TooltipBorder.mark(RED_TOP, RED_BOTTOM);
        }
    }

    @Override
    public @Nullable BlockBox getGroup(World world, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof BigSignBlock)) return null;

        Direction facing = state.get(BigSignBlock.FACING);
        if (!facing.getAxis().isHorizontal()) return null;

        BigSignBlock.Part part = state.get(BigSignBlock.PART);
        BlockPos origin = pos.subtract(partOffset(part, facing));

        Direction across = facing.rotateYClockwise();
        BlockPos corner = origin.offset(across, 2).up(1);

        return BlockBox.create(origin, corner);
    }

    private static BlockPos partOffset(BigSignBlock.Part part, Direction facing) {
        Direction across = facing.rotateYClockwise();
        int col = switch (part) {
            case BOTTOM_LEFT,  TOP_LEFT    -> 0;
            case BOTTOM_MIDDLE, TOP_MIDDLE -> 1;
            case BOTTOM_RIGHT, TOP_RIGHT   -> 2;
        };
        int row = part.isTop() ? 1 : 0;
        return BlockPos.ORIGIN.offset(across, col).up(row);
    }
}
