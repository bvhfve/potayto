package com.bvhfve.potayto.debug;

import com.bvhfve.potayto.Potayto;
import com.bvhfve.potayto.block.ModBlocks;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * Helper class for testing Floatater functionality
 * Use these methods in-game via commands or debug tools
 */
public class FloataterTestHelper {
    
    /**
     * Creates a simple test setup with a Floatater and some blocks to move
     */
    public static void createBasicTestSetup(ServerWorld world, BlockPos center) {
        FloataterDebugger.logTestStart("BasicTestSetup");
        
        try {
            // Clear area
            FloataterDebugger.logTestStep("BasicTestSetup", "Clearing test area");
            for (int x = -3; x <= 3; x++) {
                for (int y = -1; y <= 3; y++) {
                    for (int z = -3; z <= 3; z++) {
                        world.setBlockState(center.add(x, y, z), Blocks.AIR.getDefaultState());
                    }
                }
            }
            
            // Place Floatater facing north
            FloataterDebugger.logTestStep("BasicTestSetup", "Placing Floatater");
            BlockPos floataterPos = center;
            world.setBlockState(floataterPos, ModBlocks.FLOATATER.getDefaultState()
                .with(com.bvhfve.potayto.block.FloataterBlock.FACING, Direction.NORTH));
            
            // Place test blocks in front of Floatater
            FloataterDebugger.logTestStep("BasicTestSetup", "Placing test blocks");
            world.setBlockState(center.north(), Blocks.STONE.getDefaultState());
            world.setBlockState(center.north().up(), Blocks.COBBLESTONE.getDefaultState());
            world.setBlockState(center.north().east(), Blocks.DIRT.getDefaultState());
            
            // Place redstone block to power it
            FloataterDebugger.logTestStep("BasicTestSetup", "Adding redstone power");
            world.setBlockState(center.down(), Blocks.REDSTONE_BLOCK.getDefaultState());
            
            FloataterDebugger.logTestEnd("BasicTestSetup", true);
            Potayto.LOGGER.info("Basic test setup created at {}", center);
            
        } catch (Exception e) {
            FloataterDebugger.logTestEnd("BasicTestSetup", false);
            FloataterDebugger.logUnexpectedError(center, "createBasicTestSetup", e);
        }
    }
    
    /**
     * Creates a stress test with maximum blocks
     */
    public static void createStressTestSetup(ServerWorld world, BlockPos center) {
        FloataterDebugger.logTestStart("StressTestSetup");
        
        try {
            // Clear larger area
            FloataterDebugger.logTestStep("StressTestSetup", "Clearing test area");
            for (int x = -5; x <= 5; x++) {
                for (int y = -2; y <= 5; y++) {
                    for (int z = -5; z <= 5; z++) {
                        world.setBlockState(center.add(x, y, z), Blocks.AIR.getDefaultState());
                    }
                }
            }
            
            // Place Floatater
            FloataterDebugger.logTestStep("StressTestSetup", "Placing Floatater");
            world.setBlockState(center, ModBlocks.FLOATATER.getDefaultState()
                .with(com.bvhfve.potayto.block.FloataterBlock.FACING, Direction.NORTH));
            
            // Create a 3x3x2 structure (18 blocks - exceeds limit to test max block handling)
            FloataterDebugger.logTestStep("StressTestSetup", "Creating large connected structure");
            for (int x = -1; x <= 1; x++) {
                for (int y = 0; y <= 1; y++) {
                    for (int z = 1; z <= 3; z++) {
                        world.setBlockState(center.add(x, y, z), Blocks.STONE.getDefaultState());
                    }
                }
            }
            
            // Add power
            FloataterDebugger.logTestStep("StressTestSetup", "Adding redstone power");
            world.setBlockState(center.down(), Blocks.REDSTONE_BLOCK.getDefaultState());
            
            FloataterDebugger.logTestEnd("StressTestSetup", true);
            Potayto.LOGGER.info("Stress test setup created at {}", center);
            
        } catch (Exception e) {
            FloataterDebugger.logTestEnd("StressTestSetup", false);
            FloataterDebugger.logUnexpectedError(center, "createStressTestSetup", e);
        }
    }
    
    /**
     * Creates a test with obstacles to test collision detection
     */
    public static void createObstacleTestSetup(ServerWorld world, BlockPos center) {
        FloataterDebugger.logTestStart("ObstacleTestSetup");
        
        try {
            // Clear area
            FloataterDebugger.logTestStep("ObstacleTestSetup", "Clearing test area");
            for (int x = -4; x <= 4; x++) {
                for (int y = -1; y <= 3; y++) {
                    for (int z = -2; z <= 6; z++) {
                        world.setBlockState(center.add(x, y, z), Blocks.AIR.getDefaultState());
                    }
                }
            }
            
            // Place Floatater
            FloataterDebugger.logTestStep("ObstacleTestSetup", "Placing Floatater");
            world.setBlockState(center, ModBlocks.FLOATATER.getDefaultState()
                .with(com.bvhfve.potayto.block.FloataterBlock.FACING, Direction.NORTH));
            
            // Place movable blocks
            FloataterDebugger.logTestStep("ObstacleTestSetup", "Placing movable blocks");
            world.setBlockState(center.north(), Blocks.DIRT.getDefaultState());
            world.setBlockState(center.north().up(), Blocks.GRASS_BLOCK.getDefaultState());
            
            // Place obstacles in the path
            FloataterDebugger.logTestStep("ObstacleTestSetup", "Placing obstacles");
            world.setBlockState(center.north(3), Blocks.BEDROCK.getDefaultState()); // Unmovable obstacle
            world.setBlockState(center.north(4), Blocks.OBSIDIAN.getDefaultState()); // Another obstacle
            
            // Add power
            FloataterDebugger.logTestStep("ObstacleTestSetup", "Adding redstone power");
            world.setBlockState(center.down(), Blocks.REDSTONE_BLOCK.getDefaultState());
            
            FloataterDebugger.logTestEnd("ObstacleTestSetup", true);
            Potayto.LOGGER.info("Obstacle test setup created at {}", center);
            
        } catch (Exception e) {
            FloataterDebugger.logTestEnd("ObstacleTestSetup", false);
            FloataterDebugger.logUnexpectedError(center, "createObstacleTestSetup", e);
        }
    }
    
    /**
     * Tests all 6 directions
     */
    public static void createDirectionalTestSetup(ServerWorld world, BlockPos center) {
        FloataterDebugger.logTestStart("DirectionalTestSetup");
        
        try {
            // Clear large area
            FloataterDebugger.logTestStep("DirectionalTestSetup", "Clearing test area");
            for (int x = -10; x <= 10; x++) {
                for (int y = -5; y <= 5; y++) {
                    for (int z = -10; z <= 10; z++) {
                        world.setBlockState(center.add(x, y, z), Blocks.AIR.getDefaultState());
                    }
                }
            }
            
            Direction[] directions = Direction.values();
            for (int i = 0; i < directions.length; i++) {
                Direction dir = directions[i];
                BlockPos floataterPos = center.add(i * 3, 0, 0);
                
                FloataterDebugger.logTestStep("DirectionalTestSetup", "Setting up " + dir.name() + " test");
                
                // Place Floatater
                world.setBlockState(floataterPos, ModBlocks.FLOATATER.getDefaultState()
                    .with(com.bvhfve.potayto.block.FloataterBlock.FACING, dir));
                
                // Place test block
                world.setBlockState(floataterPos.offset(dir), Blocks.WHITE_WOOL.getDefaultState());
                
                // Add power
                world.setBlockState(floataterPos.down(), Blocks.REDSTONE_BLOCK.getDefaultState());
            }
            
            FloataterDebugger.logTestEnd("DirectionalTestSetup", true);
            Potayto.LOGGER.info("Directional test setup created at {}", center);
            
        } catch (Exception e) {
            FloataterDebugger.logTestEnd("DirectionalTestSetup", false);
            FloataterDebugger.logUnexpectedError(center, "createDirectionalTestSetup", e);
        }
    }
    
    /**
     * Removes power from all Floataters in the area for testing
     */
    public static void removePowerFromArea(ServerWorld world, BlockPos center, int radius) {
        FloataterDebugger.logTestStart("RemovePower");
        
        try {
            int removed = 0;
            for (int x = -radius; x <= radius; x++) {
                for (int y = -radius; y <= radius; y++) {
                    for (int z = -radius; z <= radius; z++) {
                        BlockPos pos = center.add(x, y, z);
                        if (world.getBlockState(pos).isOf(Blocks.REDSTONE_BLOCK)) {
                            world.setBlockState(pos, Blocks.AIR.getDefaultState());
                            removed++;
                        }
                    }
                }
            }
            
            FloataterDebugger.logTestEnd("RemovePower", true);
            Potayto.LOGGER.info("Removed {} redstone blocks in radius {} around {}", removed, radius, center);
            
        } catch (Exception e) {
            FloataterDebugger.logTestEnd("RemovePower", false);
            FloataterDebugger.logUnexpectedError(center, "removePowerFromArea", e);
        }
    }
}