package com.bvhfve.potayto.movement;

import com.bvhfve.potayto.block.moving.FloataterCage;
import com.bvhfve.potayto.debug.FloataterDebugger;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Manages smooth continuous movement for a Floatater, similar to MovingElevators' ElevatorGroup.
 * 
 * The Floatater moves itself and connected blocks smoothly in its facing direction until:
 * 1. It hits an obstruction (non-air, non-movable block)
 * 2. Power is removed
 * 3. Manual stop is triggered
 */
public class FloataterMovementGroup {
    
    private static final double ACCELERATION = 0.05;
    private static final double TARGET_SPEED = 0.2;
    private static final int RE_SYNC_INTERVAL = 10;
    
    public final World world;
    public final BlockPos floataterPos;
    public final Direction facing;
    
    private boolean isMoving = false;
    private double currentPosition; // Current position along the movement axis
    private double lastPosition;
    private double speed = 0;
    private FloataterCage cage = null;
    private int syncCounter = 0;
    
    // Obstruction detection
    private BlockPos nextCheckPos = null;
    private boolean shouldStop = false;
    
    public FloataterMovementGroup(World world, BlockPos floataterPos, Direction facing) {
        this.world = world;
        this.floataterPos = floataterPos;
        this.facing = facing;
        this.currentPosition = getAxisPosition(floataterPos);
        this.lastPosition = this.currentPosition;
    }
    
    /**
     * Called every tick to update movement
     */
    public void update() {
        if (!this.isMoving) return;
        
        this.lastPosition = this.currentPosition;
        
        // Accelerate to target speed
        if (this.speed < TARGET_SPEED) {
            this.speed = Math.min(TARGET_SPEED, this.speed + ACCELERATION);
        }
        
        // Check for obstructions ahead
        if (this.shouldCheckObstruction()) {
            if (this.isObstructed()) {
                FloataterDebugger.logMovementAbort(this.floataterPos, "obstruction detected");
                this.stopMovement();
                return;
            }
        }
        
        // Check if we should stop due to power loss
        if (this.shouldStop) {
            this.stopMovement();
            return;
        }
        
        // Move forward
        this.currentPosition += this.speed;
        this.moveFloatingBlocks();
        
        // Sync with clients periodically
        if (this.syncCounter >= RE_SYNC_INTERVAL) {
            this.syncMovement();
            this.syncCounter = 0;
        }
        this.syncCounter++;
    }
    
    /**
     * Start smooth movement with the given connected blocks
     */
    public boolean startMovement(java.util.Set<net.minecraft.util.math.BlockPos> connectedBlocks) {
        if (this.isMoving || this.world.isClient) return false;
        
        FloataterDebugger.logMovementPlanning(this.floataterPos, this.facing, connectedBlocks.size());
        
        // Create and capture the cage
        this.cage = FloataterCage.createCageAndClear(this.world, connectedBlocks);
        if (this.cage == null) {
            FloataterDebugger.logMovementAbort(this.floataterPos, "failed to create cage");
            return false;
        }
        
        this.isMoving = true;
        this.currentPosition = getAxisPosition(this.floataterPos);
        this.lastPosition = this.currentPosition;
        this.speed = 0;
        this.shouldStop = false;
        
        FloataterDebugger.logCageCreateStart(this.floataterPos, connectedBlocks.size());
        return true;
    }
    
    /**
     * Stop movement and place blocks at current position
     */
    public void stopMovement() {
        if (!this.isMoving) return;
        
        this.isMoving = false;
        
        // Calculate final placement position
        BlockPos finalAnchor = this.calculateCurrentAnchorPos();
        
        // Place the cage at the final position
        if (this.cage != null) {
            this.cage.place(this.world, finalAnchor);
            FloataterDebugger.logCagePlaceEnd(finalAnchor);
        }
        
        // Handle entity collisions one final time
        this.moveFloatingBlocks();
        
        this.cage = null;
        this.syncCounter = 0;
    }
    
    /**
     * Request stop (e.g., when power is lost)
     */
    public void requestStop() {
        this.shouldStop = true;
    }
    
    /**
     * Move floating blocks and handle entity collisions
     */
    private void moveFloatingBlocks() {
        if (this.cage == null) return;
        
        Vec3d oldPos = this.getWorldPosition(this.lastPosition);
        Vec3d newPos = this.getWorldPosition(this.currentPosition);
        Vec3d motion = newPos.subtract(oldPos);
        
        // Handle entity collisions during movement
        FloataterCollisionHandler.handleEntityCollisions(
            this.world, 
            this.cage.getBounds(), 
            this.cage.getCollisionBoxes(), 
            oldPos, 
            motion
        );
    }
    
    /**
     * Check if we should look for obstructions
     */
    private boolean shouldCheckObstruction() {
        BlockPos currentCheck = this.calculateObstructionCheckPos();
        if (!currentCheck.equals(this.nextCheckPos)) {
            this.nextCheckPos = currentCheck;
            return true;
        }
        return false;
    }
    
    /**
     * Check if there's an obstruction blocking further movement
     */
    private boolean isObstructed() {
        BlockPos checkPos = this.calculateObstructionCheckPos();
        
        // Check if the space ahead is clear for our cage
        BlockPos cageAnchor = this.calculateCurrentAnchorPos();
        int sizeX = this.cage.getXSize();
        int sizeY = this.cage.getYSize(); 
        int sizeZ = this.cage.getZSize();
        
        // Check one block ahead in the movement direction
        BlockPos aheadAnchor = cageAnchor.offset(this.facing);
        
        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                for (int z = 0; z < sizeZ; z++) {
                    BlockPos checkBlockPos = aheadAnchor.add(x, y, z);
                    
                    if (!this.world.getBlockState(checkBlockPos).isAir() && 
                        !this.world.getBlockState(checkBlockPos).isReplaceable()) {
                        
                        // Found an obstruction
                        return true;
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * Calculate the current anchor position for the cage
     */
    private BlockPos calculateCurrentAnchorPos() {
        Vec3d worldPos = this.getWorldPosition(this.currentPosition);
        return new BlockPos((int)Math.floor(worldPos.x), (int)Math.floor(worldPos.y), (int)Math.floor(worldPos.z));
    }
    
    /**
     * Calculate position to check for obstructions
     */
    private BlockPos calculateObstructionCheckPos() {
        // Check one block ahead of current position
        double checkPosition = this.currentPosition + 1.0;
        Vec3d worldPos = this.getWorldPosition(checkPosition);
        return new BlockPos((int)Math.floor(worldPos.x), (int)Math.floor(worldPos.y), (int)Math.floor(worldPos.z));
    }
    
    /**
     * Get world position from axis position
     */
    private Vec3d getWorldPosition(double axisPosition) {
        return switch (this.facing) {
            case NORTH -> new Vec3d(this.floataterPos.getX(), this.floataterPos.getY(), axisPosition);
            case SOUTH -> new Vec3d(this.floataterPos.getX(), this.floataterPos.getY(), axisPosition);
            case WEST -> new Vec3d(axisPosition, this.floataterPos.getY(), this.floataterPos.getZ());
            case EAST -> new Vec3d(axisPosition, this.floataterPos.getY(), this.floataterPos.getZ());
            case UP -> new Vec3d(this.floataterPos.getX(), axisPosition, this.floataterPos.getZ());
            case DOWN -> new Vec3d(this.floataterPos.getX(), axisPosition, this.floataterPos.getZ());
        };
    }
    
    /**
     * Get axis position from block position
     */
    private double getAxisPosition(BlockPos pos) {
        return switch (this.facing) {
            case NORTH, SOUTH -> pos.getZ();
            case WEST, EAST -> pos.getX();
            case UP, DOWN -> pos.getY();
        };
    }
    
    /**
     * Get world position from axis position (public for rendering)
     */
    public Vec3d getWorldPosition(double axisPosition) {
        return switch (this.facing) {
            case NORTH -> new Vec3d(this.floataterPos.getX(), this.floataterPos.getY(), axisPosition);
            case SOUTH -> new Vec3d(this.floataterPos.getX(), this.floataterPos.getY(), axisPosition);
            case WEST -> new Vec3d(axisPosition, this.floataterPos.getY(), this.floataterPos.getZ());
            case EAST -> new Vec3d(axisPosition, this.floataterPos.getY(), this.floataterPos.getZ());
            case UP -> new Vec3d(this.floataterPos.getX(), axisPosition, this.floataterPos.getZ());
            case DOWN -> new Vec3d(this.floataterPos.getX(), axisPosition, this.floataterPos.getZ());
        };
    }
    
    /**
     * Sync movement with clients (server-side only)
     */
    private void syncMovement() {
        if (this.world.isClient) return;
        
        // TODO: Send packet to clients with current position and speed
        // This would be similar to MovingElevators' PacketSyncElevatorMovement
    }
    
    // Getters for rendering
    public boolean isMoving() { return this.isMoving; }
    public double getCurrentPosition() { return this.currentPosition; }
    public double getLastPosition() { return this.lastPosition; }
    public FloataterCage getCage() { return this.cage; }
    public double getSpeed() { return this.speed; }
    
    // NBT serialization for world save/load
    public NbtCompound writeNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putBoolean("isMoving", this.isMoving);
        if (this.isMoving) {
            nbt.putDouble("currentPosition", this.currentPosition);
            nbt.putDouble("lastPosition", this.lastPosition);
            nbt.putDouble("speed", this.speed);
            if (this.cage != null) {
                // TODO: Serialize cage data
            }
        }
        return nbt;
    }
    
    public void readNbt(NbtCompound nbt) {
        this.isMoving = nbt.getBoolean("isMoving");
        if (this.isMoving) {
            this.currentPosition = nbt.getDouble("currentPosition");
            this.lastPosition = nbt.getDouble("lastPosition");
            this.speed = nbt.getDouble("speed");
            // TODO: Deserialize cage data
        }
    }
}