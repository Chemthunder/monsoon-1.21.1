package net.kindling.monsoon.api.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipData;

import java.util.Optional;

public class SpecialItem extends Item {
    public SpecialItem(Settings settings) {
        super(settings);
    }
}

/*
Items that have abilities that can be used for tasks or during extractions.
I.e. Radar Scanners, Flashlights, or Radios.
 */