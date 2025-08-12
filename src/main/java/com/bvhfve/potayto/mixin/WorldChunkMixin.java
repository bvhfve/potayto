package com.bvhfve.potayto.mixin;

import com.bvhfve.potayto.api.WorldChunkUpdateSuppressor;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WorldChunk.class)
public class WorldChunkMixin implements WorldChunkUpdateSuppressor {

    @Unique
    private boolean potayto$suppressBlockUpdates;

    @Override
    public boolean potayto$suppressBlockUpdates(boolean suppress) {
        return this.potayto$suppressBlockUpdates = suppress;
    }

    // Conditionally skip invoking BlockState.onStateReplaced from WorldChunk.setBlockState
    @Redirect(
        method = "setBlockState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockState;onStateReplaced(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Z)V"
        )
    )
    private void potayto$maybeSkipOnStateReplaced(BlockState instance, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!this.potayto$suppressBlockUpdates) {
            instance.onStateReplaced(world, pos, newState, moved);
        }
    }

    // Conditionally skip invoking BlockState.onBlockAdded from WorldChunk.setBlockState
    @Redirect(
        method = "setBlockState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockState;onBlockAdded(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Z)V"
        )
    )
    private void potayto$maybeSkipOnBlockAdded(BlockState instance, World world, BlockPos pos, BlockState oldState, boolean notify) {
        if (!this.potayto$suppressBlockUpdates) {
            instance.onBlockAdded(world, pos, oldState, notify);
        }
    }
}
