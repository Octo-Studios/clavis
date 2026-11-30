package it.hurts.shatterbyte.clavis.fabric;

/**
 * Implemented on {@code LevelChunk} by {@code LevelChunkMixin}.
 */
public interface NewChunkMarker {
    /**
     * @return whether this chunk was freshly generated, clearing the flag so it's only handled once
     */
    boolean clavis$consumeNewChunk();
}
