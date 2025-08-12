package com.bvhfve.potayto.block.entity;

import com.bvhfve.potayto.Potayto;
import com.bvhfve.potayto.block.ModBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlockEntities {
	public static final BlockEntityType<FloataterBlockEntity> FLOATATER_BLOCK_ENTITY =
			Registry.register(Registries.BLOCK_ENTITY_TYPE, Identifier.of(Potayto.MOD_ID, "floatater_block_entity"),
					FabricBlockEntityTypeBuilder.create(FloataterBlockEntity::new, ModBlocks.FLOATATER).build());

	public static void registerBlockEntities() {
		Potayto.LOGGER.info("Registering Block Entities for " + Potayto.MOD_ID);
	}
}