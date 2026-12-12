package net.kindling.monsoon.impl.item;

import com.nitron.nitrogen.util.interfaces.ColorableItem;
import net.kindling.monsoon.api.item.SpecialItem;
import net.kindling.monsoon.impl.entity.DamagedPartEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ClickType;
import net.minecraft.util.Hand;

import java.util.List;

public class RepairKitItem extends SpecialItem implements ColorableItem {
    public RepairKitItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        return super.useOnEntity(stack, user, entity, hand);
    }

    public Text getName(ItemStack stack) {
        return super.getName(stack).copy().withColor(endColor(stack));
    }

    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        int color = startColor(stack);
        String[] lines = Text.translatable("tooltip.monsoon.repair_kit").getString().split("\n");

        for (String line : lines) {
            tooltip.add(Text.literal(line).withColor(color));
        }

        super.appendTooltip(stack, context, tooltip, type);
    }

    public int startColor(ItemStack itemStack) {
        return 0xFF3b2923;
    }

    public int endColor(ItemStack itemStack) {
        return 0xFF998f7b;
    }

    public int backgroundColor(ItemStack itemStack) {
        return 0xF00f0401;
    }

}
