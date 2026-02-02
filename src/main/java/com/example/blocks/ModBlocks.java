package com.example.blocks;

import com.example.Modaaa;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.*;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModBlocks {

    public static final Block URANIUM_TNT_BLOCK = registerBlock(
            "uranium_tnt_block",
            AbstractBlock.Settings.copy(Blocks.TNT)
    );

    private static Block registerBlock(String name, AbstractBlock.Settings blockSettings) {
        RegistryKey<Block> key = RegistryKey.of(RegistryKeys.BLOCK,
                Identifier.of(Modaaa.MOD_ID, name));

        Block block = new UraniumTntBlock(blockSettings.registryKey(key));
        registerBlockItem(name, block);

        return Registry.register(Registries.BLOCK, key, block);
    }

    private static void registerBlockItem(String name, Block block) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM,
                Identifier.of(Modaaa.MOD_ID, name));

        BlockItem item = new BlockItem(block,
                new Item.Settings().registryKey(key));

        Registry.register(Registries.ITEM, key, item);
    }

    public static void registerModBlocks() {
        Modaaa.LOGGER.info("Registering Mod Blocks for " + Modaaa.MOD_ID);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE)
                .register(entries -> {
                    entries.add(URANIUM_TNT_BLOCK);
                });
    }
}