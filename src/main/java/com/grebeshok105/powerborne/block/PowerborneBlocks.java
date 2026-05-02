package com.grebeshok105.powerborne.block;

import com.grebeshok105.powerborne.Powerborne;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class PowerborneBlocks {
    public static final Block URU_BLOCK = register("uru_block", new Block(AbstractBlock.Settings.copy(Blocks.NETHERITE_BLOCK).strength(50.0F, 1200.0F)));
    public static final Block RAW_URU_BLOCK = register("raw_uru_block", new Block(AbstractBlock.Settings.copy(Blocks.RAW_IRON_BLOCK).strength(6.0F, 9.0F)));
    public static final Block URU_ORE = register("uru_ore", new Block(AbstractBlock.Settings.copy(Blocks.DEEPSLATE_DIAMOND_ORE).strength(7.0F, 9.0F)));

    private PowerborneBlocks() {
    }

    public static void initialize() {
    }

    private static Block register(String name, Block block) {
        return Registry.register(Registries.BLOCK, Powerborne.id(name), block);
    }
}
