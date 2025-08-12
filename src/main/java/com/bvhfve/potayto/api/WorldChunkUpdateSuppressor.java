package com.bvhfve.potayto.api;

/**
 * Exposes a flag on WorldChunk to temporarily suppress block neighbor/update callbacks
 * during bulk setBlockState operations.
 */
public interface WorldChunkUpdateSuppressor {
    /**
     * @return the new suppression flag value that was set
     */
    boolean potayto$suppressBlockUpdates(boolean suppress);
}
