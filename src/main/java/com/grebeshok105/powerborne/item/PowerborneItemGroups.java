package com.grebeshok105.powerborne.item;

import com.grebeshok105.powerborne.Powerborne;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public final class PowerborneItemGroups {
    public static final ItemGroup MAIN = Registry.register(Registries.ITEM_GROUP, Powerborne.id("main"), FabricItemGroup.builder()
            .displayName(Text.translatable("itemGroup.powerborne.main"))
            .icon(() -> new ItemStack(PowerborneItems.MJOLNIR))
            .entries((context, entries) -> {
                entries.add(PowerborneItems.THOR_SUIT);
                entries.add(PowerborneItems.MJOLNIR);
                entries.add(PowerborneItems.URU_INGOT);
                entries.add(PowerborneItems.RAW_URU);
                entries.add(PowerborneItems.URU_BLOCK);
                entries.add(PowerborneItems.RAW_URU_BLOCK);
                entries.add(PowerborneItems.URU_ORE);
            })
            .build());

    private PowerborneItemGroups() {
    }

    public static void initialize() {
    }
}
