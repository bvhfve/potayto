package com.bvhfve.potayto.debug;

import com.bvhfve.potayto.Potayto;
import net.minecraft.block.BlockState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Set;

public class FloataterDebugger {
    private static final Logger LOGGER = LoggerFactory.getLogger(Potayto.MOD_ID + "-DEBUG");
    private static boolean DEBUG_ENABLED = false; // loaded from config at runtime

    // Debug levels (ordered by verbosity: TRACE < INFO < WARN < ERROR)
    public enum DebugLevel {
        TRACE,
        INFO,
        WARN,
        ERROR
    }

    private static DebugLevel CURRENT_LEVEL = DebugLevel.INFO;

    public static void setLevel(String level) {
        if (level == null) return;
        try {
            CURRENT_LEVEL = DebugLevel.valueOf(level.trim().toUpperCase());
        } catch (IllegalArgumentException ignored) {
            CURRENT_LEVEL = DebugLevel.INFO;
        }
    }
    
    // === INITIALIZATION DEBUGGING ===
    
    public static void logFloataterCreation(BlockPos pos, Direction facing, boolean powered) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "FLOATATER_CREATED", 
            "Floatater created at {} facing {} (powered: {})", pos, facing, powered);
    }
    
    public static void logBlockEntityCreation(BlockPos pos) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "BLOCK_ENTITY_CREATED", 
            "FloataterBlockEntity created at {}", pos);
    }
    
    // === POWER STATE DEBUGGING ===
    
    public static void logPowerStateChange(BlockPos pos, boolean oldState, boolean newState, String reason) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "POWER_STATE_CHANGE", 
            "Floatater at {} power changed: {} -> {} (reason: {})", pos, oldState, newState, reason);
    }
    
    public static void logRedstoneCheck(BlockPos pos, boolean isPowered, String source) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "REDSTONE_CHECK", 
            "Redstone check at {}: powered={} (source: {})", pos, isPowered, source);
    }
    
    // === TICK DEBUGGING ===
    
    public static void logTickStart(BlockPos pos, int tickCounter, boolean powered) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "TICK_START", 
            "Tick #{} at {} (powered: {})", tickCounter, pos, powered);
    }
    
    public static void logTickSkipped(BlockPos pos, String reason) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "TICK_SKIPPED", 
            "Tick skipped at {}: {}", pos, reason);
    }
    
    public static void logMovementTriggered(BlockPos pos, int tickCounter) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "MOVEMENT_TRIGGERED", 
            "Movement triggered at {} (tick #{})", pos, tickCounter);
    }
    
    // === BLOCK DETECTION DEBUGGING ===
    
    public static void logBlockDetectionStart(BlockPos floataterPos, Direction facing) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "DETECTION_START", 
            "Starting block detection from {} facing {}", floataterPos, facing);
    }
    
    public static void logBlockDetectionEnd(BlockPos floataterPos, int blocksFound) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "DETECTION_END", 
            "Block detection complete at {}: {} blocks found", floataterPos, blocksFound);
    }
    
    public static void logBlockAdded(BlockPos pos, BlockState state, String reason) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "BLOCK_ADDED", 
            "Block added to movement list: {} {} ({})", pos, state.getBlock().getName().getString(), reason);
    }
    
    public static void logBlockSkipped(BlockPos pos, BlockState state, String reason) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "BLOCK_SKIPPED", 
            "Block skipped: {} {} ({})", pos, state.getBlock().getName().getString(), reason);
    }
    
    public static void logMaxBlocksReached(BlockPos floataterPos, int maxBlocks) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.WARN, "MAX_BLOCKS_REACHED", 
            "Maximum block limit ({}) reached for Floatater at {}", maxBlocks, floataterPos);
    }
    
    // === MOVEMENT VALIDATION DEBUGGING ===
    
    public static void logMovementValidationStart(BlockPos floataterPos, Direction facing, int blockCount) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "MOVEMENT_VALIDATION_START", 
            "Validating movement of {} blocks from {} in direction {}", blockCount, floataterPos, facing);
    }
    
    public static void logBlockMovementValid(BlockPos from, BlockPos to, BlockState state) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "BLOCK_MOVEMENT_VALID", 
            "Valid movement: {} -> {} ({})", from, to, state.getBlock().getName().getString());
    }
    
    public static void logBlockMovementInvalid(BlockPos from, BlockPos to, BlockState state, String reason) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.WARN, "BLOCK_MOVEMENT_INVALID", 
            "Invalid movement: {} -> {} ({}) - {}", from, to, state.getBlock().getName().getString(), reason);
    }
    
    public static void logTargetPositionOccupied(BlockPos pos, BlockState occupyingState) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.WARN, "TARGET_OCCUPIED", 
            "Target position {} occupied by {}", pos, occupyingState.getBlock().getName().getString());
    }
    
    // === MOVEMENT EXECUTION DEBUGGING ===

    public static void logMovementPlanning(BlockPos floataterPos, Direction facing, int blockCount) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "MOVEMENT_PLAN", "Planning movement from {} facing {} with {} blocks", floataterPos, facing, blockCount);
    }

    public static void logCageCreateStart(BlockPos floataterPos, int blockCount) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "CAGE_CREATE_START", "Creating cage at {} with {} blocks", floataterPos, blockCount);
    }

    public static void logCageCreateEnd(BlockPos minAnchor, int x, int y, int z) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "CAGE_CREATE_END", "Cage bounds anchored at {} size=({}, {}, {})", minAnchor, x, y, z);
    }

    public static void logCagePlaceStart(BlockPos newAnchor) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "CAGE_PLACE_START", "Placing cage at new anchor {}", newAnchor);
    }

    public static void logCagePlaceEnd(BlockPos newAnchor) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "CAGE_PLACE_END", "Placed cage at {}", newAnchor);
    }

    public static void logMovementAbort(BlockPos floataterPos, String reason) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.WARN, "MOVEMENT_ABORT", "Aborting movement at {}: {}", floataterPos, reason);
    }
    
    public static void logMovementPhaseStart(String phase, int blockCount) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "MOVEMENT_PHASE_START", 
            "Starting {} phase for {} blocks", phase, blockCount);
    }
    
    public static void logBlockRemoved(BlockPos pos, BlockState state) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "BLOCK_REMOVED", 
            "Block removed from {}: {}", pos, state.getBlock().getName().getString());
    }
    
    public static void logBlockPlaced(BlockPos pos, BlockState state, boolean success) {
        if (!DEBUG_ENABLED) return;
        if (success) {
            log(DebugLevel.TRACE, "BLOCK_PLACED", 
                "Block placed at {}: {}", pos, state.getBlock().getName().getString());
        } else {
            log(DebugLevel.ERROR, "BLOCK_PLACEMENT_FAILED", 
                "Failed to place block at {}: {}", pos, state.getBlock().getName().getString());
        }
    }
    
    public static void logMovementComplete(BlockPos floataterPos, int movedBlocks, int totalBlocks) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "MOVEMENT_COMPLETE", 
            "Movement complete at {}: {}/{} blocks moved successfully", floataterPos, movedBlocks, totalBlocks);
    }
    
    // === ERROR DEBUGGING ===
    
    public static void logWorldError(BlockPos pos, String operation, String error) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.ERROR, "WORLD_ERROR", 
            "World error at {} during {}: {}", pos, operation, error);
    }
    
    public static void logServerStateError(BlockPos pos, String operation) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.ERROR, "SERVER_STATE_ERROR", 
            "Server state error at {} during {}: server not running or accessible", pos, operation);
    }
    
    public static void logBlockStateError(BlockPos pos, String operation, Exception e) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.ERROR, "BLOCK_STATE_ERROR", 
            "Block state error at {} during {}: {}", pos, operation, e.getMessage());
    }
    
    public static void logUnexpectedError(BlockPos pos, String operation, Exception e) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.ERROR, "UNEXPECTED_ERROR", 
            "Unexpected error at {} during {}: {}", pos, operation, e.getMessage());
        e.printStackTrace();
    }
    
    // === PERFORMANCE DEBUGGING ===
    
    public static void logPerformanceWarning(BlockPos pos, String operation, long timeMs) {
        if (!DEBUG_ENABLED) return;
        if (timeMs > 50) { // Warn if operation takes more than 50ms
            log(DebugLevel.WARN, "PERFORMANCE_WARNING", 
                "Slow operation at {}: {} took {}ms", pos, operation, timeMs);
        }
    }
    
    public static void logMemoryUsage(BlockPos pos, String operation) {
        if (!DEBUG_ENABLED) return;
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        log(DebugLevel.TRACE, "MEMORY_USAGE", 
            "Memory usage during {} at {}: {}MB", operation, pos, usedMemory / 1024 / 1024);
    }
    
    // === STATE DEBUGGING ===
    
    public static void logConnectedBlocksState(BlockPos floataterPos, Set<BlockPos> connectedBlocks) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "CONNECTED_BLOCKS_STATE", 
            "Floatater at {} tracking {} connected blocks: {}", 
            floataterPos, connectedBlocks.size(), connectedBlocks);
    }
    
    public static void logMovementMap(BlockPos floataterPos, Map<BlockPos, BlockPos> moveMap) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "MOVEMENT_MAP", 
            "Movement map for Floatater at {} ({} movements):", floataterPos, moveMap.size());
        moveMap.forEach((from, to) -> 
            log(DebugLevel.TRACE, "MOVEMENT_MAP_ENTRY", "  {} -> {}", from, to));
    }
    
    // === WORLD STATE DEBUGGING ===
    
    public static void logWorldState(World world, BlockPos pos) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.TRACE, "WORLD_STATE", 
            "World state at {}: isClient={}, dimension={}", 
            pos, world.isClient, world.getRegistryKey().getValue());
    }
    
    public static void logServerState(MinecraftServer server) {
        if (!DEBUG_ENABLED) return;
        if (server != null) {
            log(DebugLevel.TRACE, "SERVER_STATE", 
                "Server state: running={}, ticks={}", server.isRunning(), server.getTicks());
        } else {
            log(DebugLevel.WARN, "SERVER_STATE", "Server is null!");
        }
    }
    
    // === UTILITY METHODS ===
    
    private static void log(DebugLevel level, String category, String message, Object... args) {
        if (!DEBUG_ENABLED) return;
        // Level threshold: TRACE < INFO < WARN < ERROR
        int incoming = toWeight(level);
        int current = toWeight(CURRENT_LEVEL);
        if (incoming < current) return;

        String formattedMessage = String.format("[%s] %s", category, message);

        switch (level) {
            case INFO -> LOGGER.info(formattedMessage, args);
            case WARN -> LOGGER.warn(formattedMessage, args);
            case ERROR -> LOGGER.error(formattedMessage, args);
            case TRACE -> LOGGER.debug(formattedMessage, args);
        }
    }

    private static int toWeight(DebugLevel level) {
        return switch (level) {
            case TRACE -> 0;
            case INFO -> 1;
            case WARN -> 2;
            case ERROR -> 3;
        };
    }
    
    public static void enableDebug() {
        DEBUG_ENABLED = true;
        log(DebugLevel.INFO, "DEBUG_CONTROL", "Floatater debugging ENABLED");
    }
    
    public static void disableDebug() {
        DEBUG_ENABLED = false;
        log(DebugLevel.INFO, "DEBUG_CONTROL", "Floatater debugging DISABLED");
    }
    
    // === MIXIN STATUS ===
    public static void logMixinStatus(String target, boolean ok) {
        if (!DEBUG_ENABLED) return;
        if (ok) {
            log(DebugLevel.INFO, "MIXIN_STATUS", "Mixin applied: {}", target);
        } else {
            log(DebugLevel.ERROR, "MIXIN_STATUS", "Mixin NOT applied: {}", target);
        }
    }

    public static void logMixinStatusDetailed(String target, boolean ok, Object dimensionKey, int chunkX, int chunkZ, String implClass) {
        if (!DEBUG_ENABLED) return;
        if (ok) {
            log(DebugLevel.INFO, "MIXIN_STATUS", "Mixin applied: {} in {} at chunk ({}, {}), implClass={} ", target, dimensionKey, chunkX, chunkZ, implClass);
        } else {
            log(DebugLevel.ERROR, "MIXIN_STATUS", "Mixin NOT applied: {} in {} at chunk ({}, {}), implClass={} ", target, dimensionKey, chunkX, chunkZ, implClass);
        }
    }
    
    // === TESTING UTILITIES ===
    
    public static void logTestStart(String testName) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "TEST_START", "=== Starting test: {} ===", testName);
    }
    
    public static void logTestEnd(String testName, boolean success) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "TEST_END", "=== Test {} {}: {} ===", 
            testName, success ? "PASSED" : "FAILED", testName);
    }
    
    public static void logTestStep(String testName, String step) {
        if (!DEBUG_ENABLED) return;
        log(DebugLevel.INFO, "TEST_STEP", "[{}] {}", testName, step);
    }
}