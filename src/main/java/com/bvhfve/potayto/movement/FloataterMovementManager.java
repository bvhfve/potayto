package com.bvhfve.potayto.movement;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Manages all active Floatater movements in a world.
 * This is similar to MovingElevators' ElevatorGroupCapability.
 */
public class FloataterMovementManager extends PersistentState {
    
    private static final String DATA_NAME = "potayto_floatater_movements";
    
    private final Map<BlockPos, FloataterMovementGroup> activeMovements = new HashMap<>();
    private final World world;
    
    public FloataterMovementManager(World world) {
        this.world = world;
    }
    
    /**
     * Get or create the movement manager for a world
     */
    public static FloataterMovementManager get(World world) {
        if (world.isClient) {
            // Client-side manager (no persistence)
            return new FloataterMovementManager(world);
        }
        
        ServerWorld serverWorld = (ServerWorld) world;
        return serverWorld.getPersistentStateManager().getOrCreate(
            new PersistentState.Type<>(
                () -> new FloataterMovementManager(world),
                (nbt, registryLookup) -> {
                    FloataterMovementManager manager = new FloataterMovementManager(world);
                    manager.readNbt(nbt, registryLookup);
                    return manager;
                },
                null
            ),
            DATA_NAME
        );
    }
    
    /**
     * Start movement for a Floatater
     */
    public boolean startMovement(BlockPos floataterPos, Direction facing, Set<BlockPos> connectedBlocks) {
        if (this.activeMovements.containsKey(floataterPos)) {
            return false; // Already moving
        }
        
        FloataterMovementGroup movement = new FloataterMovementGroup(this.world, floataterPos, facing);
        if (movement.startMovement(connectedBlocks)) {
            this.activeMovements.put(floataterPos, movement);
            this.markDirty();
            return true;
        }
        
        return false;
    }
    
    /**
     * Stop movement for a Floatater
     */
    public void stopMovement(BlockPos floataterPos) {
        FloataterMovementGroup movement = this.activeMovements.remove(floataterPos);
        if (movement != null) {
            movement.stopMovement();
            this.markDirty();
        }
    }
    
    /**
     * Request stop for a Floatater (graceful stop)
     */
    public void requestStop(BlockPos floataterPos) {
        FloataterMovementGroup movement = this.activeMovements.get(floataterPos);
        if (movement != null) {
            movement.requestStop();
        }
    }
    
    /**
     * Check if a Floatater is currently moving
     */
    public boolean isMoving(BlockPos floataterPos) {
        FloataterMovementGroup movement = this.activeMovements.get(floataterPos);
        return movement != null && movement.isMoving();
    }
    
    /**
     * Get movement group for a Floatater
     */
    public FloataterMovementGroup getMovement(BlockPos floataterPos) {
        return this.activeMovements.get(floataterPos);
    }
    
    /**
     * Get all active movements (for rendering)
     */
    public java.util.Collection<FloataterMovementGroup> getActiveMovements() {
        return this.activeMovements.values();
    }
    
    /**
     * Update all movements (called every tick)
     */
    public void tick() {
        // Create a copy to avoid concurrent modification
        java.util.List<BlockPos> toRemove = new java.util.ArrayList<>();
        
        for (Map.Entry<BlockPos, FloataterMovementGroup> entry : this.activeMovements.entrySet()) {
            FloataterMovementGroup movement = entry.getValue();
            movement.update();
            
            // Remove completed movements
            if (!movement.isMoving()) {
                toRemove.add(entry.getKey());
            }
        }
        
        // Clean up completed movements
        for (BlockPos pos : toRemove) {
            this.activeMovements.remove(pos);
            this.markDirty();
        }
    }
    
    @Override
    public NbtCompound writeNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        NbtList movementsList = new NbtList();
        
        for (Map.Entry<BlockPos, FloataterMovementGroup> entry : this.activeMovements.entrySet()) {
            NbtCompound movementNbt = new NbtCompound();
            
            BlockPos pos = entry.getKey();
            movementNbt.putLong("floataterPos", pos.asLong());
            movementNbt.putString("facing", entry.getValue().facing.getName());
            
            NbtCompound groupData = entry.getValue().writeNbt();
            movementNbt.put("groupData", groupData);
            
            movementsList.add(movementNbt);
        }
        
        nbt.put("movements", movementsList);
        return nbt;
    }
    
    public void readNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        this.activeMovements.clear();
        
        if (nbt.contains("movements")) {
            NbtList movementsList = nbt.getList("movements", 10); // 10 = compound tag
            
            for (int i = 0; i < movementsList.size(); i++) {
                NbtCompound movementNbt = movementsList.getCompound(i);
                
                BlockPos floataterPos = BlockPos.fromLong(movementNbt.getLong("floataterPos"));
                Direction facing = Direction.byName(movementNbt.getString("facing"));
                
                if (facing != null) {
                    FloataterMovementGroup movement = new FloataterMovementGroup(this.world, floataterPos, facing);
                    movement.readNbt(movementNbt.getCompound("groupData"));
                    
                    this.activeMovements.put(floataterPos, movement);
                }
            }
        }
    }
    
    @Override
    public boolean isDirty() {
        return true; // Always save when changed
    }
}