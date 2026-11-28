package net.kindling.monsoon.impl.item.tool;

import com.nitron.nitrogen.util.interfaces.ColorableItem;
import net.kindling.monsoon.impl.Monsoon;
import net.kindling.monsoon.impl.cca.MonsoonComponents;
import net.kindling.monsoon.impl.index.MonsoonDataComponents;
import net.kindling.monsoon.impl.index.MonsoonItemGroups;
import net.kindling.monsoon.impl.index.MonsoonItems;
import net.kindling.monsoon.impl.item.RepairKitItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ClickType;

import java.util.List;

public class MonsoonToolItem extends Item implements ColorableItem {
    String fixedKey;
    String brokenKey;

    public MonsoonToolItem(Settings settings, String fixedKey, String brokenKey) {
        super(settings.maxCount(1).component(MonsoonDataComponents.REPAIRED, false));

        this.fixedKey = fixedKey;
        this.brokenKey = brokenKey;
    }

    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        boolean isRepaired = stack.getOrDefault(MonsoonDataComponents.REPAIRED, false);
        String translationKey = isRepaired ? this.fixedKey : this.brokenKey;

        int color = startColor(stack);
        String[] lines = Text.translatable(translationKey).getString().split("\n");

        for (String line : lines) {
            tooltip.add(Text.literal(line).withColor(color));
        }

        super.appendTooltip(stack, context, tooltip, type);
    }

    @Override
    public boolean onClicked(ItemStack stack, ItemStack otherStack, Slot slot, ClickType clickType, PlayerEntity player, StackReference cursorStackReference) {
        if (!otherStack.isOf(MonsoonItems.REPAIR_KIT)) return false;
        if (Boolean.TRUE.equals(stack.get(MonsoonDataComponents.REPAIRED))) return false;

        otherStack.decrement(1);
        stack.set(MonsoonDataComponents.REPAIRED, true);

        return true;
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

    public Text getName(ItemStack stack) {
        return super.getName(stack).copy().withColor(endColor(stack));
    }
}
