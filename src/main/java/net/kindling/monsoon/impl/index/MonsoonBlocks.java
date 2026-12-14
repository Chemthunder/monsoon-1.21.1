package net.kindling.monsoon.impl.index;

import com.sun.jna.platform.win32.WinUser;
import net.acoyt.acornlib.api.registrants.BlockRegistrant;
import net.kindling.monsoon.impl.Monsoon;
import net.kindling.monsoon.impl.block.BigSignBlock;
import net.kindling.monsoon.impl.block.CreditsBlock;
import net.kindling.monsoon.impl.block.HelmSeatBlock;
import net.kindling.monsoon.impl.block.SwitchBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.sound.BlockSoundGroup;

public interface MonsoonBlocks {
    BlockRegistrant BLOCKS = new BlockRegistrant(Monsoon.MOD_ID);

    Block SWITCH = BLOCKS.registerWithItem("switch", SwitchBlock::new, AbstractBlock.Settings.copy(Blocks.IRON_BARS).noBlockBreakParticles());

    Block TEST_BLOCK = BLOCKS.registerWithItem("test_block", Block::new, AbstractBlock.Settings.copy(Blocks.ACACIA_WOOD));
    Block CREDITS_BLOCK = BLOCKS.registerWithItem("credits_block", CreditsBlock::new, AbstractBlock.Settings.copy(Blocks.BEDROCK).sounds(BlockSoundGroup.INTENTIONALLY_EMPTY).noBlockBreakParticles());

    Block BIG_SIGN = BLOCKS.registerWithItem("big_sign", BigSignBlock::new, AbstractBlock.Settings.copy(Blocks.GRAY_CONCRETE).noBlockBreakParticles());
    Block HELM_SEAT = BLOCKS.registerWithItem("helm_seat", HelmSeatBlock::new, AbstractBlock.Settings.copy(Blocks.OAK_STAIRS));

    static void init() {}

    static void clientInit() {}
}
