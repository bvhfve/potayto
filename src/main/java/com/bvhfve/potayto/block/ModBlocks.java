package com.bvhfve.potayto.block;

import com.bvhfve.potayto.Potayto;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlocks {
	public static final Block FLOATATER = registerFloatater("floatater");

	private static Block registerFloatater(String name) {
		var key = net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.BLOCK, Identifier.of(Potayto.MOD_ID, name));
		AbstractBlock.Settings settings = AbstractBlock.Settings.create()
				.registryKey(key)
				.nonOpaque();
		Block block = new FloataterBlock(settings);
		// Register the block ID
		Block registered = Registry.register(Registries.BLOCK, Identifier.of(Potayto.MOD_ID, name), block);
		// Register a matching BlockItem ID using the same path, providing the item registry key in settings
		var itemKey = net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.ITEM, Identifier.of(Potayto.MOD_ID, name));
		Registry.register(Registries.ITEM, Identifier.of(Potayto.MOD_ID, name), new BlockItem(registered, new Item.Settings().registryKey(itemKey)));
		return registered;
	}

	public static void registerModBlocks() {
		Potayto.LOGGER.info("Registering ModBlocks for " + Potayto.MOD_ID);
	}
}