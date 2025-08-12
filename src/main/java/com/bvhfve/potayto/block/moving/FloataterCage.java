package com.bvhfve.potayto.block.moving;

import com.bvhfve.potayto.api.WorldChunkUpdateSuppressor;
import com.bvhfve.potayto.debug.FloataterDebugger;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.PressurePlateBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

import java.util.Set;

/**
 * Capture/clear/place cage adapted for Floatater movement using Yarn-friendly APIs.
 */
public class FloataterCage {

    private final int xSize, ySize, zSize;
    private final BlockState[][][] blockStates;
    private final NbtCompound[][][] blockEntityData;
    private final NbtCompound[][][] blockEntityStacks;
    private final BlockPos anchorMin;

    private FloataterCage(int xSize, int ySize, int zSize,
                          BlockState[][][] blockStates,
                          NbtCompound[][][] blockEntityData,
                          NbtCompound[][][] blockEntityStacks,
                          BlockPos anchorMin) {
        this.xSize = xSize;
        this.ySize = ySize;
        this.zSize = zSize;
        this.blockStates = blockStates;
        this.blockEntityData = blockEntityData;
        this.blockEntityStacks = blockEntityStacks;
        this.anchorMin = anchorMin;
    }

    public static FloataterCage createCageAndClear(World world, Set<BlockPos> positions) {
        if (positions == null || positions.isEmpty()) return null;

        // Compute bounds
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos p : positions) {
            minX = Math.min(minX, p.getX());
            minY = Math.min(minY, p.getY());
            minZ = Math.min(minZ, p.getZ());
            maxX = Math.max(maxX, p.getX());
            maxY = Math.max(maxY, p.getY());
            maxZ = Math.max(maxZ, p.getZ());
        }
        int xSize = (maxX - minX) + 1;
        int ySize = (maxY - minY) + 1;
        int zSize = (maxZ - minZ) + 1;

        BlockState[][][] states = new BlockState[xSize][ySize][zSize];
        NbtCompound[][][] entities = new NbtCompound[xSize][ySize][zSize];
        NbtCompound[][][] stacks = new NbtCompound[xSize][ySize][zSize];

        RegistryWrapper.WrapperLookup registries = world.getRegistryManager();

        // Capture
        for (BlockPos p : positions) {
            int x = p.getX() - minX;
            int y = p.getY() - minY;
            int z = p.getZ() - minZ;

            BlockState state = world.getBlockState(p);
            if (state == null || state.isAir()) continue;
            states[x][y][z] = state;

            BlockEntity be = world.getBlockEntity(p);
            if (be != null) {
                // Save full data including id so it can be restored accurately
                NbtCompound tag = be.createNbtWithId(registries);
                entities[x][y][z] = tag;

                // Serialize a fallback itemstack that includes BE custom data
                ItemStack stackFallback = new ItemStack(state.getBlock());
                NbtCompound custom = be.createNbt(registries);
                if (custom != null) {
                    BlockItem.setBlockEntityData(stackFallback, be.getType(), custom);
                    // Serialize using toNbt with registry lookup
                    NbtCompound saved = new NbtCompound();
                    net.minecraft.nbt.NbtElement elem = stackFallback.toNbt(registries);
                    if (elem instanceof NbtCompound compound) {
                        stacks[x][y][z] = compound;
                    }
                }
            }
        }

        FloataterDebugger.logCageCreateEnd(new BlockPos(minX, minY, minZ), xSize, ySize, zSize);

        // Clear captured blocks (notify listeners only to avoid heavy churn)
        for (BlockPos p : positions) {
            int x = p.getX() - minX;
            int y = p.getY() - minY;
            int z = p.getZ() - minZ;
            if (states[x][y][z] == null) continue;

            BlockEntity be = world.getBlockEntity(p);
            if (be != null) {
                be.markRemoved();
                world.removeBlockEntity(p);
            }
            WorldChunk chunk = world.getWorldChunk(p);
            if (chunk instanceof WorldChunkUpdateSuppressor sup) {
                try {
                    sup.potayto$suppressBlockUpdates(true);
                    world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                } finally {
                    sup.potayto$suppressBlockUpdates(false);
                }
            } else {
                world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
            }
        }

        return new FloataterCage(xSize, ySize, zSize, states, entities, stacks, new BlockPos(minX, minY, minZ));
    }

    public void place(World world, BlockPos newAnchor) {
        com.bvhfve.potayto.debug.FloataterDebugger.logCagePlaceStart(newAnchor);
        RegistryWrapper.WrapperLookup registries = world.getRegistryManager();

        // Phase 1: place states (replace any existing blocks)
        for (int x = 0; x < this.xSize; x++) {
            for (int y = 0; y < this.ySize; y++) {
                for (int z = 0; z < this.zSize; z++) {
                    BlockState state = this.blockStates[x][y][z];
                    if (state == null) continue;

                    BlockPos pos = newAnchor.add(x, y, z);
                    WorldChunk chunk = world.getWorldChunk(pos);
                    if (chunk instanceof WorldChunkUpdateSuppressor sup) {
                        try {
                            sup.potayto$suppressBlockUpdates(true);
                            if (!world.getBlockState(pos).isAir()) {
                                world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                            }
                            world.setBlockState(pos, state, Block.NOTIFY_LISTENERS);
                        } finally {
                            sup.potayto$suppressBlockUpdates(false);
                        }
                    } else {
                        if (!world.getBlockState(pos).isAir()) {
                            world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                        }
                        world.setBlockState(pos, state, Block.NOTIFY_LISTENERS);
                    }

                    // Restore block entity if any, else drop basic stack if needed
                    NbtCompound beData = this.blockEntityData[x][y][z];
                    if (beData != null) {
                        BlockEntity restored = BlockEntity.createFromNbt(pos, state, beData, registries);
                        if (restored != null) {
                            world.addBlockEntity(restored);
                        } else {
                            // Fallback: drop the serialized stack if available, else a plain stack
                            NbtCompound saved = this.blockEntityStacks[x][y][z];
                            ItemStack stack = ItemStack.EMPTY;
                            if (saved != null) {
                                stack = ItemStack.fromNbt(registries, saved).orElse(ItemStack.EMPTY);
                            }
                            if (stack.isEmpty()) {
                                stack = new ItemStack(state.getBlock());
                            }
                            Block.dropStack(world, pos, stack);
                        }
                    }
                }
            }
        }

        com.bvhfve.potayto.debug.FloataterDebugger.logCagePlaceEnd(newAnchor);

        // Phase 2: notify neighbors and handle redstone special cases
        for (int x = 0; x < this.xSize; x++) {
            for (int y = 0; y < this.ySize; y++) {
                for (int z = 0; z < this.zSize; z++) {
                    BlockState state = this.blockStates[x][y][z];
                    if (state == null) continue;
                    BlockPos pos = newAnchor.add(x, y, z);

                    world.updateNeighbors(pos, state.getBlock());

                    if (!world.isClient() && world instanceof ServerWorld serverWorld) {
                        if (state.getBlock() instanceof ButtonBlock && state.contains(ButtonBlock.POWERED) && state.get(ButtonBlock.POWERED)) {
                            state.scheduledTick(serverWorld, pos, serverWorld.getRandom());
                        }
                        if (state.getBlock() instanceof PressurePlateBlock && state.contains(PressurePlateBlock.POWERED) && state.get(PressurePlateBlock.POWERED)) {
                            state.scheduledTick(serverWorld, pos, serverWorld.getRandom());
                        }
                    }

                    if (state.isOf(Blocks.REDSTONE_WIRE)) {
                        boolean[] updateDirections = new boolean[6];
                        updateDirections[4] = x == 0;
                        updateDirections[5] = x == this.xSize - 1;
                        updateDirections[0] = y == 0;
                        updateDirections[1] = y == this.ySize - 1;
                        updateDirections[2] = z == 0;
                        updateDirections[3] = z == this.zSize - 1;
                        for (int i = 0; i < updateDirections.length; i++) {
                            if (updateDirections[i]) {
                                Direction dir = Direction.values()[i];
                                world.updateNeighbors(pos.offset(dir), Blocks.REDSTONE_WIRE);
                            }
                        }
                    }
                }
            }
        }
    }

    public int getXSize() { return xSize; }
    public int getYSize() { return ySize; }
    public int getZSize() { return zSize; }
    public BlockPos getAnchorMin() { return anchorMin; }
    
    /**
     * Get the bounding box for the entire cage
     */
    public net.minecraft.util.math.Box getBounds() {
        return new net.minecraft.util.math.Box(0, 0, 0, xSize, ySize, zSize);
    }
    
    /**
     * Get collision boxes for all blocks in the cage
     */
    public java.util.List<net.minecraft.util.math.Box> getCollisionBoxes() {
        java.util.List<net.minecraft.util.math.Box> boxes = new java.util.ArrayList<>();
        
        for (int x = 0; x < xSize; x++) {
            for (int y = 0; y < ySize; y++) {
                for (int z = 0; z < zSize; z++) {
                    if (blockStates[x][y][z] != null) {
                        // Create a 1x1x1 collision box for each block
                        boxes.add(new net.minecraft.util.math.Box(x, y, z, x + 1, y + 1, z + 1));
                    }
                }
            }
        }
        
        return boxes;
    }
    
    /**
     * Get block state at specific position in the cage
     */
    public BlockState getBlockState(int x, int y, int z) {
        if (x >= 0 && x < xSize && y >= 0 && y < ySize && z >= 0 && z < zSize) {
            return blockStates[x][y][z];
        }
        return null;
    }
}
