package it.hurts.shatterbyte.clavis.forge.client;

import it.hurts.shatterbyte.clavis.common.Clavis;
import it.hurts.shatterbyte.clavis.common.ClavisClient;
import it.hurts.shatterbyte.clavis.common.client.render.LockWorldRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Clavis.MOD_ID, value = Dist.CLIENT)
public class ChunkEvents {
    @SubscribeEvent
    public static void onLoad(ChunkEvent.Load event) {
        if (event.getChunk() instanceof LevelChunk chunk && event.getLevel() instanceof ClientLevel level) {
            ClavisClient.onLoadChunk(level, chunk);

        }
    }

    @SubscribeEvent
    public static void onUnload(ChunkEvent.Unload event) {
        if (event.getChunk() instanceof LevelChunk chunk && event.getLevel() instanceof ClientLevel level) {
            ClavisClient.onUnloadChunk(level, chunk);
        }
    }

    @SubscribeEvent
    public static void onEntityTravel(EntityTravelToDimensionEvent event) {
        LockWorldRenderer.clear();
    }
}
