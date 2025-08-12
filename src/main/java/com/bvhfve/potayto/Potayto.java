package com.bvhfve.potayto;

import com.bvhfve.potayto.block.ModBlocks;
import com.bvhfve.potayto.block.entity.ModBlockEntities;
import com.bvhfve.potayto.item.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Potayto implements ModInitializer {
	private static volatile boolean RUNTIME_MIXIN_CHECKED = false;
	public static final String MOD_ID = "potayto";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Potayto mod - Adding the Floatater!");

		// Load debug configuration
		try {
			com.bvhfve.potayto.config.PotaytoConfig.load();
			com.bvhfve.potayto.debug.FloataterDebugger.setLevel(com.bvhfve.potayto.config.PotaytoConfig.getDebugLevel());
			if (com.bvhfve.potayto.config.PotaytoConfig.isDebugEnabled()) {
				com.bvhfve.potayto.debug.FloataterDebugger.enableDebug();
			} else {
				com.bvhfve.potayto.debug.FloataterDebugger.disableDebug();
			}
		} catch (Exception ignored) {}

		if (com.bvhfve.potayto.config.PotaytoConfig.isMixinSelfCheckEnabled()) {
		// Self-check: verify WorldChunk mixin implements suppression API
		try {
			// Try to get a chunk from the main world if present later; at init time, create a proxy check using the class loader
			Class<?> worldChunkClass = Class.forName("net.minecraft.world.chunk.WorldChunk");
			boolean implementsIface = false;
			for (Class<?> iface : worldChunkClass.getInterfaces()) {
				if (iface.getName().equals("com.bvhfve.potayto.api.WorldChunkUpdateSuppressor")) {
					implementsIface = true;
					break;
				}
			}
			com.bvhfve.potayto.debug.FloataterDebugger.logMixinStatus("WorldChunkUpdateSuppressor", implementsIface);
		} catch (Throwable t) {
			com.bvhfve.potayto.debug.FloataterDebugger.logMixinStatus("WorldChunkUpdateSuppressor", false);
		}
		}
		
		ModBlocks.registerModBlocks();
		ModBlockEntities.registerBlockEntities();
		ModItems.registerModItems();

		if (com.bvhfve.potayto.config.PotaytoConfig.isMixinSelfCheckEnabled()) {
			// Use Fabric API server tick callback for a one-shot runtime verification
			net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.START_WORLD_TICK.register(world -> {
				if (RUNTIME_MIXIN_CHECKED) return;
				RUNTIME_MIXIN_CHECKED = true;
				try {
					// Find any loaded chunk to probe (use first player's current chunk if present)
					int cx = Integer.MIN_VALUE, cz = Integer.MIN_VALUE;
					if (!world.getPlayers().isEmpty()) {
						var player = world.getPlayers().get(0);
						var pos = player.getBlockPos();
						cx = pos.getX() >> 4;
						cz = pos.getZ() >> 4;
					}
					boolean ok = false;
					String impl = "<unknown>";
					if (cx != Integer.MIN_VALUE) {
						var chunk = world.getChunk(cx, cz);
						ok = chunk instanceof com.bvhfve.potayto.api.WorldChunkUpdateSuppressor;
						impl = chunk.getClass().getName();
					}
					com.bvhfve.potayto.debug.FloataterDebugger.logMixinStatusDetailed(
						"WorldChunkUpdateSuppressor (runtime)", ok,
						world.getRegistryKey().getValue(), cx, cz, impl
					);
				} catch (Throwable t) {
					com.bvhfve.potayto.debug.FloataterDebugger.logMixinStatusDetailed(
						"WorldChunkUpdateSuppressor (runtime)", false,
						world.getRegistryKey().getValue(), Integer.MIN_VALUE, Integer.MIN_VALUE, t.getClass().getName()
					);
				}
			});
		}

		// Register smooth movement system tick handler
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_WORLD_TICK.register(world -> {
			try {
				com.bvhfve.potayto.movement.FloataterMovementManager.get(world).tick();
			} catch (Exception e) {
				LOGGER.error("Error ticking Floatater movement manager", e);
			}
		});
	}
}