package com.bvhfve.potayto.block;

import com.bvhfve.potayto.block.entity.FloataterBlockEntity;
import com.bvhfve.potayto.block.entity.ModBlockEntities;
import com.bvhfve.potayto.debug.FloataterDebugger;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;
import org.jetbrains.annotations.Nullable;

public class FloataterBlock extends BlockWithEntity {
	public static final MapCodec<FloataterBlock> CODEC = createCodec(FloataterBlock::new);
	public static final EnumProperty<Direction> FACING = Properties.FACING;
	public static final BooleanProperty POWERED = Properties.POWERED;

	public FloataterBlock(Settings settings) {
		super(settings);
		this.setDefaultState(this.stateManager.getDefaultState()
				.with(FACING, Direction.NORTH)
				.with(POWERED, false));
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	@Override
	public BlockRenderType getRenderType(BlockState state) {
		// Ensure block uses model rendering
		return BlockRenderType.MODEL;
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext ctx) {
		// Determine state at placement time using redstone power and player facing
		Direction facing = ctx.getPlayerLookDirection().getOpposite();
		boolean powered = ctx.getWorld().isReceivingRedstonePower(ctx.getBlockPos());
		
		FloataterDebugger.logFloataterCreation(ctx.getBlockPos(), facing, powered);
		FloataterDebugger.logRedstoneCheck(ctx.getBlockPos(), powered, "placement");
		
		return this.getDefaultState()
				.with(FACING, facing)
				.with(POWERED, powered);
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(FACING, POWERED);
	}

	@Override
	public BlockState rotate(BlockState state, BlockRotation rotation) {
		return state.with(FACING, rotation.rotate(state.get(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, BlockMirror mirror) {

		return state.rotate(mirror.getRotation(state.get(FACING)));
	}

	public void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
		// Sync POWERED with actual redstone power changes from neighbors
		if (!world.isClient) {
			boolean oldPowered = state.get(POWERED);
			boolean newPowered = world.isReceivingRedstonePower(pos);
			
			FloataterDebugger.logRedstoneCheck(pos, newPowered, "neighbor update from " + sourceBlock.getName().getString() + " at " + sourcePos);
			
			if (newPowered != oldPowered) {
				FloataterDebugger.logPowerStateChange(pos, oldPowered, newPowered, "neighbor update");
				world.setBlockState(pos, state.with(POWERED, newPowered), Block.NOTIFY_LISTENERS);
				// schedule a short re-check to catch racey update orders
				world.scheduleBlockTick(pos, this, 1);
			}
		}
	}

	@Override
	public BlockState getStateForNeighborUpdate(BlockState state,
											  WorldView world, ScheduledTickView tickView,
											  BlockPos pos, Direction direction,
											  BlockPos neighborPos, BlockState neighborState,
											  Random random) {
		// Schedule a short re-check on next tick to catch all neighbor-update paths
		tickView.scheduleBlockTick(pos, this, 1);
		// Log current perceived power for visibility at INFO level
		boolean powered = world.isReceivingRedstonePower(pos);
		FloataterDebugger.logRedstoneCheck(pos, powered, "getStateForNeighborUpdate from " + direction.getName() + " at " + neighborPos);
		return state;
	}

	@Override
	public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
		boolean powered = world.isReceivingRedstonePower(pos);
		if (powered != state.get(POWERED)) {
			FloataterDebugger.logPowerStateChange(pos, state.get(POWERED), powered, "scheduledTick");
			world.setBlockState(pos, state.with(POWERED, powered), Block.NOTIFY_LISTENERS);
		}
	}

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new FloataterBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
		// When first placed into world, ensure POWERED matches actual redstone power
		if (!world.isClient) {
			boolean powered = world.isReceivingRedstonePower(pos);
			if (powered != state.get(POWERED)) {
				world.setBlockState(pos, state.with(POWERED, powered), Block.NOTIFY_LISTENERS);
			}
		}
		super.onBlockAdded(state, world, pos, oldState, notify);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
		return world.isClient ? null : validateTicker(type, ModBlockEntities.FLOATATER_BLOCK_ENTITY, FloataterBlockEntity::tick);
	}
}