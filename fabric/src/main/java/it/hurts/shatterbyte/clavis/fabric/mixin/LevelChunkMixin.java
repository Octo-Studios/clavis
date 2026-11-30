package it.hurts.shatterbyte.clavis.fabric.mixin;

import it.hurts.shatterbyte.clavis.fabric.NewChunkMarker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fabric API for 1.20.1 has no {@code ServerChunkEvents.CHUNK_GENERATE}. A full chunk is only built from a
 * {@link ProtoChunk} when it was (at least partially) generated rather than loaded as a full chunk from disk,
 * which is the same rule Forge uses for {@code ChunkEvent.Load#isNewChunk()}.
 */
@Mixin(LevelChunk.class)
public class LevelChunkMixin implements NewChunkMarker {
    @Unique
    private boolean clavis$newChunk;

    @Inject(method = "<init>(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ProtoChunk;Lnet/minecraft/world/level/chunk/LevelChunk$PostLoadProcessor;)V", at = @At("TAIL"))
    private void clavis$markNew(ServerLevel level, ProtoChunk chunk, LevelChunk.PostLoadProcessor postLoad, CallbackInfo ci) {
        this.clavis$newChunk = true;
    }

    @Override
    public boolean clavis$consumeNewChunk() {
        boolean isNew = this.clavis$newChunk;
        this.clavis$newChunk = false;
        return isNew;
    }
}
