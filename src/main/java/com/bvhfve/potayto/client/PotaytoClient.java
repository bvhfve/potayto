package com.bvhfve.potayto.client;

import com.bvhfve.potayto.block.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;

public class PotaytoClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Set render layer for the floatater block if needed
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.FLOATATER, RenderLayer.getCutout());
	}
}