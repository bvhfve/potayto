package com.bvhfve.potayto.client;

import com.bvhfve.potayto.movement.FloataterMovementGroup;
import com.bvhfve.potayto.movement.FloataterMovementManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Renders moving blocks during Floatater smooth movement.
 * Adapted from MovingElevators' ElevatorGroupRenderer.
 */
@Environment(EnvType.CLIENT)
public class FloataterMovementRenderer {
    
    /**
     * Render all moving blocks for all active Floatater movements
     */
    public static void renderMovingBlocks(MatrixStack matrices, RenderLayer renderLayer, VertexConsumerProvider bufferSource) {
        MinecraftClient client = MinecraftClient.getInstance();
        World world = client.world;
        if (world == null) return;
        
        FloataterMovementManager manager = FloataterMovementManager.get(world);
        
        matrices.push();
        Vec3d camera = client.gameRenderer.getCamera().getPos();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        
        VertexConsumer buffer = null;
        boolean rendered = false;
        
        for (FloataterMovementGroup movement : manager.getActiveMovements()) {
            if (movement.isMoving() && isWithinRenderDistance(movement)) {
                if (buffer == null) {
                    buffer = bufferSource.getBuffer(renderLayer);
                }
                renderMovementBlocks(matrices, movement, renderLayer, buffer, client.getRenderTickCounter().getTickDelta(false));
                rendered = true;
            }
        }
        
        matrices.pop();
        
        // Ensure blocks are rendered before matrix updates (similar to MovingElevators)
        if (rendered && renderLayer != RenderLayer.getTranslucent() && 
            bufferSource instanceof VertexConsumerProvider.Immediate) {
            ((VertexConsumerProvider.Immediate) bufferSource).draw(renderLayer);
        }
    }
    
    /**
     * Render moving blocks for a specific movement group
     */
    private static void renderMovementBlocks(MatrixStack matrices, FloataterMovementGroup movement, 
                                           RenderLayer renderLayer, VertexConsumer buffer, float partialTicks) {
        
        if (movement.getCage() == null) return;
        
        // Calculate interpolated position
        double lastPos = movement.getLastPosition();
        double currentPos = movement.getCurrentPosition();
        double renderPos = lastPos + (currentPos - lastPos) * partialTicks;
        
        Vec3d worldPos = movement.getWorldPosition(renderPos);
        BlockPos cageAnchor = movement.getCage().getAnchorMin();
        Vec3d anchorPos = new Vec3d(cageAnchor.getX(), cageAnchor.getY(), cageAnchor.getZ()).add(worldPos);
        
        BlockPos renderAnchor = new BlockPos((int)Math.floor(anchorPos.x), (int)Math.floor(anchorPos.y), (int)Math.floor(anchorPos.z));
        
        // Create a fake world context for rendering
        World world = MinecraftClient.getInstance().world;
        BlockRenderManager blockRenderer = MinecraftClient.getInstance().getBlockRenderManager();
        
        BlockPos.Mutable pos = new BlockPos.Mutable();
        
        // Render each block in the cage
        for (int x = 0; x < movement.getCage().getXSize(); x++) {
            for (int y = 0; y < movement.getCage().getYSize(); y++) {
                for (int z = 0; z < movement.getCage().getZSize(); z++) {
                    // Get block state from cage
                    net.minecraft.block.BlockState state = movement.getCage().getBlockState(x, y, z);
                    if (state == null || state.isAir()) continue;
                    
                    // Only render blocks for the current render layer
                    if (RenderLayers.getBlockLayer(state) != renderLayer) continue;
                    
                    matrices.push();
                    matrices.translate(anchorPos.x + x, anchorPos.y + y, anchorPos.z + z);
                    
                    pos.set(renderAnchor.getX() + x, renderAnchor.getY() + y, renderAnchor.getZ() + z);
                    
                    // Render the block
                    blockRenderer.renderBlock(state, pos, world, matrices, buffer, true, world.random);
                    
                    matrices.pop();
                }
            }
        }
    }
    
    /**
     * Check if movement is within render distance
     */
    private static boolean isWithinRenderDistance(FloataterMovementGroup movement) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return false;
        
        float renderDistance = client.options.getViewDistance().getValue() * 16 + 64; // Add some buffer
        BlockPos playerPos = client.player.getBlockPos();
        BlockPos floataterPos = movement.floataterPos;
        
        double distanceSq = floataterPos.getSquaredDistance(playerPos);
        return distanceSq < renderDistance * renderDistance;
    }
    
    /**
     * Render debug outlines for moving blocks (when F3+B is enabled)
     */
    public static void renderDebugOutlines(MatrixStack matrices) {
        MinecraftClient client = MinecraftClient.getInstance();
        World world = client.world;
        if (world == null || !client.getEntityRenderDispatcher().shouldRenderHitboxes()) return;
        
        FloataterMovementManager manager = FloataterMovementManager.get(world);
        
        matrices.push();
        Vec3d camera = client.gameRenderer.getCamera().getPos();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        
        for (FloataterMovementGroup movement : manager.getActiveMovements()) {
            if (movement.isMoving() && isWithinRenderDistance(movement)) {
                renderMovementDebugOutline(matrices, movement, client.getRenderTickCounter().getTickDelta(false));
            }
        }
        
        matrices.pop();
    }
    
    /**
     * Render debug outline for a specific movement
     */
    private static void renderMovementDebugOutline(MatrixStack matrices, FloataterMovementGroup movement, float partialTicks) {
        if (movement.getCage() == null) return;
        
        // Calculate interpolated position
        double lastPos = movement.getLastPosition();
        double currentPos = movement.getCurrentPosition();
        double renderPos = lastPos + (currentPos - lastPos) * partialTicks;
        
        Vec3d worldPos = movement.getWorldPosition(renderPos);
        BlockPos cageAnchor = movement.getCage().getAnchorMin();
        Vec3d anchorPos = new Vec3d(cageAnchor.getX(), cageAnchor.getY(), cageAnchor.getZ()).add(worldPos);
        
        // Render bounding box
        net.minecraft.util.math.Box bounds = new net.minecraft.util.math.Box(
            anchorPos.x, anchorPos.y, anchorPos.z,
            anchorPos.x + movement.getCage().getXSize(),
            anchorPos.y + movement.getCage().getYSize(),
            anchorPos.z + movement.getCage().getZSize()
        );
        
        // TODO: Use appropriate debug rendering utility
        // This would be similar to RenderUtils.renderBox from MovingElevators
        // For now, we can use vanilla's debug renderer or create our own
    }
}