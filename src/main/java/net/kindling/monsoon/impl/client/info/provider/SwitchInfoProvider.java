package net.kindling.monsoon.impl.client.info.provider;

import net.kindling.monsoon.impl.block.SwitchBlock;
import net.kindling.monsoon.impl.client.info.BlockInfoProvider;
import net.kindling.monsoon.impl.client.info.InfoSection;
import net.minecraft.block.BlockState;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SwitchInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(World world, BlockPos pos, BlockState state,
                                      @Nullable BlockHitResult hit) {
        if (!(state.getBlock() instanceof SwitchBlock)) {            return List.of();
        }
        return List.of(InfoSection.of(
                Text.literal("Switch"),
                List.of(Text.literal("this is a test").formatted(Formatting.GRAY))
        ));
    }
}