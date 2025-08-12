package com.bvhfve.potayto.item;

import com.bvhfve.potayto.Potayto;
import com.bvhfve.potayto.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ItemGroups;

public class ModItems {
	public static void registerModItems() {
		Potayto.LOGGER.info("Registering ModItems for " + Potayto.MOD_ID);

		// Add registered block items to creative tabs
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> {
			entries.add(ModBlocks.FLOATATER);
		});
	}
}