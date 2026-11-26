package net.kindling.monsoon.impl.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * @author AcoYT
 */
public class BigSignBlock extends Block {
    public static final EnumProperty<Part> PART = EnumProperty.of("part", Part.class);
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

    public BigSignBlock(Settings settings) {
        super(settings.pistonBehavior(PistonBehavior.IGNORE));
        this.setDefaultState(this.getDefaultState().with(PART, Part.BOTTOM_MIDDLE).with(FACING, Direction.NORTH));
    }

    @Nullable
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        World world = ctx.getWorld();
        BlockPos pos = ctx.getBlockPos();
        Direction direction = ctx.getHorizontalPlayerFacing().getOpposite();

        boolean allEmpty = true;
        for (BlockPos blockPos : getParts(pos, direction, Part.BOTTOM_MIDDLE, false)) {
            if (!world.getBlockState(blockPos).isReplaceable()) {
                allEmpty = false;
                break;
            }
        }

        return allEmpty ? this.getDefaultState().with(FACING, direction) : null;
    }

    public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        Direction direction = state.get(FACING);

        Direction left = direction.rotateYCounterclockwise();
        Direction right = direction.rotateYClockwise();

        world.setBlockState(pos.offset(left), state.with(PART, Part.BOTTOM_LEFT));
        world.setBlockState(pos.offset(right), state.with(PART, Part.BOTTOM_RIGHT));

        world.setBlockState(pos.up().offset(left), state.with(PART, Part.TOP_LEFT));
        world.setBlockState(pos.up(), state.with(PART, Part.TOP_MIDDLE));
        world.setBlockState(pos.up().offset(right), state.with(PART, Part.TOP_RIGHT));
    }

    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        for (BlockPos blockPos : getParts(pos, state.get(FACING), state.get(PART), false)) {
            world.setBlockState(blockPos, Blocks.AIR.getDefaultState()); // maybe use World#breakBlock instead, whatever feels the best dev-wise
        }

        super.onStateReplaced(state, world, pos, newState, moved);
    }

    /// TODO: Make this actually good, this was just a proof of concept
    public static List<BlockPos> getParts(BlockPos pos, Direction facing, Part part, boolean include) {
        List<BlockPos> positions = new ArrayList<>();

        if (include) positions.add(pos);

        switch (part) {
            case TOP_LEFT -> {
                Direction right = facing.rotateYClockwise();

                positions.add(pos.offset(right));
                positions.add(pos.offset(right, 2));

                positions.add(pos.down());
                positions.add(pos.down().offset(right));
                positions.add(pos.down().offset(right, 2));
            }
            case BOTTOM_LEFT -> {
                Direction right = facing.rotateYClockwise();

                positions.add(pos.offset(right));
                positions.add(pos.offset(right, 2));

                positions.add(pos.up());
                positions.add(pos.up().offset(right));
                positions.add(pos.up().offset(right, 2));
            }
            case TOP_MIDDLE -> {
                Direction left = facing.rotateYCounterclockwise();
                Direction right = facing.rotateYClockwise();

                positions.add(pos.offset(left));
                positions.add(pos.offset(right));

                positions.add(pos.down().offset(left));
                positions.add(pos.down());
                positions.add(pos.down().offset(right));
            }
            case BOTTOM_MIDDLE -> {
                Direction left = facing.rotateYCounterclockwise();
                Direction right = facing.rotateYClockwise();

                positions.add(pos.offset(left));
                positions.add(pos.offset(right));

                positions.add(pos.up().offset(left));
                positions.add(pos.up());
                positions.add(pos.up().offset(right));
            }
            case TOP_RIGHT -> {
                Direction left = facing.rotateYCounterclockwise();

                positions.add(pos.offset(left));
                positions.add(pos.offset(left, 2));

                positions.add(pos.down());
                positions.add(pos.down().offset(left));
                positions.add(pos.down().offset(left, 2));
            }
            case BOTTOM_RIGHT -> {
                Direction left = facing.rotateYCounterclockwise();

                positions.add(pos.offset(left));
                positions.add(pos.offset(left, 2));

                positions.add(pos.up());
                positions.add(pos.up().offset(left));
                positions.add(pos.up().offset(left, 2));
            }
        }

        return positions;
    }

    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
        super.appendProperties(builder);
    }

    public enum Part implements StringIdentifiable {
        TOP_LEFT("top_left"),
        BOTTOM_LEFT("bottom_left"),
        TOP_MIDDLE("top_middle"),
        BOTTOM_MIDDLE("bottom_middle"),
        TOP_RIGHT("top_right"),
        BOTTOM_RIGHT("bottom_right");

        private final String name;

        Part(String name) {
            this.name = name;
        }

        public String asString() {
            return this.name;
        }

        public boolean isTop() {
            return this == TOP_LEFT || this == TOP_MIDDLE || this == TOP_RIGHT;
        }

        public boolean isBottom() {
            return this == BOTTOM_LEFT || this == BOTTOM_MIDDLE || this == BOTTOM_RIGHT;
        }
    }
}
