package net.kindling.monsoon.impl.index;

import net.acoyt.acornlib.api.registrants.CreativeModeTabRegistrant;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.kindling.monsoon.impl.Monsoon;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;

public interface MonsoonItemGroups {
    CreativeModeTabRegistrant ITEM_GROUPS = new CreativeModeTabRegistrant(Monsoon.MOD_ID);

    RegistryKey<ItemGroup> MAIN_KEY = RegistryKey.of(RegistryKeys.ITEM_GROUP, Monsoon.id("monsoon"));
    ItemGroup MAIN = FabricItemGroup.builder()
            .icon(() -> new ItemStack(MonsoonItems.TEST_ITEM))
            .displayName(Text.translatable("itemGroup.monsoon").styled(style -> style.withColor(0xFF233e37)))
            .build();

    static void init() {
        ITEM_GROUPS.register("monsoon", MAIN);
        ItemGroupEvents.modifyEntriesEvent(MAIN_KEY).register(MonsoonItemGroups::addEntries);
    }

    private static void addEntries(FabricItemGroupEntries itemGroup) {
        for (Item item : MonsoonItems.ITEMS.toRegister) {
            itemGroup.add(item);
        }

        for (Block block : MonsoonBlocks.BLOCKS.toRegister) {
            itemGroup.add(block);
        }

        ItemStack repairedAxe = new ItemStack(MonsoonItems.AXE);
        repairedAxe.set(MonsoonDataComponents.REPAIRED, true);

        ItemStack repairedPick = new ItemStack(MonsoonItems.PICKAXE);
        repairedPick.set(MonsoonDataComponents.REPAIRED, true);

        ItemStack repairedShovel = new ItemStack(MonsoonItems.SHOVEL);
        repairedShovel.set(MonsoonDataComponents.REPAIRED, true);

        itemGroup.addAfter(MonsoonItems.AXE, repairedAxe);
        itemGroup.addAfter(MonsoonItems.PICKAXE, repairedPick);
        itemGroup.addAfter(MonsoonItems.SHOVEL, repairedShovel);
    }
}
