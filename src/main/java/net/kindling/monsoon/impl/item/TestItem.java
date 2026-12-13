package net.kindling.monsoon.impl.item;

import net.kindling.monsoon.impl.client.event.VoiceMessageHud;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class TestItem extends Item {
    public TestItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient) {
            VoiceMessageHud.MANAGER.playMessage("intro", Text.literal("Mission Control"));
            System.out.println("used");
        }

        return super.use(world, user, hand);
    }
}
