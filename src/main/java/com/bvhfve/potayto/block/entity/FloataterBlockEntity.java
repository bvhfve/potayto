package com.bvhfve.potayto.block.entity;

import com.bvhfve.potayto.block.FloataterBlock;
import com.bvhfve.potayto.block.moving.FloataterCage;
import com.bvhfve.potayto.debug.FloataterDebugger;
import com.bvhfve.potayto.movement.FloataterMovementManager;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.*;

public class FloataterBlockEntity extends BlockEntity {
	// Maximum blocks that can be moved - loaded from config
	private static final int MOVE_DELAY = 10; // Ticks between movements

	private int tickCounter = 0;
	private Set<BlockPos> connectedBlocks = new HashSet<>();
	private boolean lastPoweredState = false;

	public FloataterBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.FLOATATER_BLOCK_ENTITY, pos, state);
		FloataterDebugger.logBlockEntityCreation(pos);
	}

	public static void tick(World world, BlockPos pos, BlockState state, FloataterBlockEntity blockEntity) {
		if (world.isClient) {
			FloataterDebugger.logTickSkipped(pos, "client side");
			return;
		}

		try {
			// Debug world and server state
			FloataterDebugger.logWorldState(world, pos);
			MinecraftServer server = world.getServer();
			FloataterDebugger.logServerState(server);

			if (server != null && !server.isRunning()) {
				FloataterDebugger.logServerStateError(pos, "tick");
				return;
			}

			blockEntity.tickCounter++;
			boolean powered = state.get(FloataterBlock.POWERED);

			FloataterDebugger.logTickStart(pos, blockEntity.tickCounter, powered);

			FloataterMovementManager movementManager = FloataterMovementManager.get(world);
			
			// Handle smooth continuous movement
			if (powered) {
				if (!movementManager.isMoving(pos)) {
					// Start new movement if powered and not already moving
					if (blockEntity.tickCounter >= MOVE_DELAY) {
						FloataterDebugger.logMovementTriggered(pos, blockEntity.tickCounter);
						blockEntity.tickCounter = 0;
						
						// Find connected blocks
						if (blockEntity.connectedBlocks.isEmpty()) {
							blockEntity.findConnectedBlocks(world, pos);
						}
						
						if (!blockEntity.connectedBlocks.isEmpty()) {
							Direction facing = state.get(FloataterBlock.FACING);
							boolean success = movementManager.startMovement(pos, facing, blockEntity.connectedBlocks);
							
							if (success) {
								FloataterDebugger.logMovementPlanning(pos, facing, blockEntity.connectedBlocks.size());
								// Clear the connected blocks as they're now managed by the movement system
								blockEntity.connectedBlocks.clear();
							} else {
								FloataterDebugger.logMovementAbort(pos, "failed to start smooth movement");
							}
						}
					} else {
						FloataterDebugger.logTickSkipped(pos, "waiting for delay (" + (MOVE_DELAY - blockEntity.tickCounter) + " ticks remaining)");
					}
				}
				// If already moving, the movement system handles everything
			} else {
				// Power lost - request stop if currently moving
				if (movementManager.isMoving(pos)) {
					FloataterDebugger.logMovementAbort(pos, "power lost");
					movementManager.requestStop(pos);
				} else {
					FloataterDebugger.logTickSkipped(pos, "not powered");
				}
			}

			// Update connected blocks when power state changes
			if (powered != blockEntity.lastPoweredState) {
				FloataterDebugger.logPowerStateChange(pos, blockEntity.lastPoweredState, powered, "tick update");
				blockEntity.lastPoweredState = powered;
				if (powered) {
					long startTime = System.currentTimeMillis();
					blockEntity.findConnectedBlocks(world, pos);
					long endTime = System.currentTimeMillis();
					FloataterDebugger.logPerformanceWarning(pos, "findConnectedBlocks", endTime - startTime);
				} else {
					FloataterDebugger.logConnectedBlocksState(pos, blockEntity.connectedBlocks);
					blockEntity.connectedBlocks.clear();
					FloataterDebugger.logConnectedBlocksState(pos, blockEntity.connectedBlocks);
				}
			}
		} catch (Exception e) {
			FloataterDebugger.logUnexpectedError(pos, "tick", e);
		}
	}

	private void findConnectedBlocks(World world, BlockPos floataterPos) {
		try {
			connectedBlocks.clear();
			Direction facing = getCachedState().get(FloataterBlock.FACING);

			FloataterDebugger.logBlockDetectionStart(floataterPos, facing);

			// Find all connected blocks using simple flood-fill algorithm
			Queue<BlockPos> toCheck = new LinkedList<>();
			Set<BlockPos> visited = new HashSet<>();

			BlockPos startPos = floataterPos.offset(facing);
			toCheck.add(startPos);
			visited.add(startPos);

			int maxBlocks = com.bvhfve.potayto.config.PotaytoConfig.getMaxFloataterBlocks();
		while (!toCheck.isEmpty() && connectedBlocks.size() < maxBlocks) {
				BlockPos currentPos = toCheck.poll();
				BlockState currentState;

				try {
					currentState = world.getBlockState(currentPos);
				} catch (Exception e) {
					FloataterDebugger.logBlockStateError(currentPos, "getBlockState during detection", e);
					continue;
				}

				// Skip air, unbreakable blocks, and the floatater itself
				if (currentState.isAir()) {
					FloataterDebugger.logBlockSkipped(currentPos, currentState, "is air");
					continue;
				}

				if (currentState.getHardness(world, currentPos) < 0) {
					FloataterDebugger.logBlockSkipped(currentPos, currentState, "unbreakable (hardness < 0)");
					continue;
				}

				if (currentPos.equals(floataterPos)) {
					FloataterDebugger.logBlockSkipped(currentPos, currentState, "is floatater position");
					continue;
				}

				connectedBlocks.add(currentPos);
				FloataterDebugger.logBlockAdded(currentPos, currentState, "valid connected block");

				// Check all 6 directions for connected blocks
				for (Direction direction : Direction.values()) {
					BlockPos neighborPos = currentPos.offset(direction);

					if (!visited.contains(neighborPos) && !neighborPos.equals(floataterPos)) {
						BlockState neighborState;

						try {
							neighborState = world.getBlockState(neighborPos);
						} catch (Exception e) {
							FloataterDebugger.logBlockStateError(neighborPos, "getBlockState for neighbor", e);
							continue;
						}

						// Add to queue if it's a solid, movable block
						if (!neighborState.isAir() &&
							neighborState.getHardness(world, neighborPos) >= 0 &&
							!neighborState.isOf(world.getBlockState(floataterPos).getBlock())) {
							toCheck.add(neighborPos);
							visited.add(neighborPos);
						}
					}
				}
			}

			if (connectedBlocks.size() >= maxBlocks) {
				FloataterDebugger.logMaxBlocksReached(floataterPos, maxBlocks);
			}

			FloataterDebugger.logBlockDetectionEnd(floataterPos, connectedBlocks.size());
			FloataterDebugger.logConnectedBlocksState(floataterPos, connectedBlocks);

		} catch (Exception e) {
			FloataterDebugger.logUnexpectedError(floataterPos, "findConnectedBlocks", e);
		}
	}

	// Note: Old discrete movement method removed - now using smooth movement system via FloataterMovementManager

	@Override
	protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		super.writeNbt(nbt, registryLookup);
		nbt.putInt("tickCounter", tickCounter);
		nbt.putBoolean("lastPoweredState", lastPoweredState);
	}

	@Override
	protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		super.readNbt(nbt, registryLookup);
		tickCounter = nbt.getInt("tickCounter");
		lastPoweredState = nbt.getBoolean("lastPoweredState");
	}
}
