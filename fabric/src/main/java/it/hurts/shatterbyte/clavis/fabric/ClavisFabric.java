package it.hurts.shatterbyte.clavis.fabric;

import it.hurts.shatterbyte.clavis.common.Clavis;
import it.hurts.shatterbyte.clavis.common.network.ChunkListeners;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;

public final class ClavisFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Clavis.init();

        // Fabric API for 1.20.1 has no CHUNK_GENERATE, so newly generated chunks are flagged by LevelChunkMixin
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
            if (((NewChunkMarker) chunk).clavis$consumeNewChunk()) {
                ChunkListeners.onGenerate(level, chunk);
            }
        });
    }
}
