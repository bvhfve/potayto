package com.bvhfve.potayto;

import com.bvhfve.potayto.client.FloataterMovementRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

/**
 * Client-side initialization for Potayto mod.
 * Handles rendering of smooth moving blocks.
 */
public class PotaytoClient implements ClientModInitializer {
    
    @Override
    public void onInitializeClient() {
        // Register world render events for smooth moving blocks
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context) -> {
            // Render debug outlines when F3+B is enabled
            FloataterMovementRenderer.renderDebugOutlines(context.matrixStack());
            return true;
        });
        
        // Register block layer rendering for moving blocks
        WorldRenderEvents.AFTER_TRANSLUCENT.register((context) -> {
            // Render moving blocks in all layers
            renderMovingBlocksInAllLayers(context);
        });
    }
    
    private void renderMovingBlocksInAllLayers(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext context) {
        // Render solid blocks
        FloataterMovementRenderer.renderMovingBlocks(
            context.matrixStack(), 
            net.minecraft.client.render.RenderLayer.getSolid(), 
            context.consumers()
        );
        
        // Render cutout blocks
        FloataterMovementRenderer.renderMovingBlocks(
            context.matrixStack(), 
            net.minecraft.client.render.RenderLayer.getCutout(), 
            context.consumers()
        );
        
        // Render cutout mipped blocks
        FloataterMovementRenderer.renderMovingBlocks(
            context.matrixStack(), 
            net.minecraft.client.render.RenderLayer.getCutoutMipped(), 
            context.consumers()
        );
        
        // Render translucent blocks
        FloataterMovementRenderer.renderMovingBlocks(
            context.matrixStack(), 
            net.minecraft.client.render.RenderLayer.getTranslucent(), 
            context.consumers()
        );
    }
}