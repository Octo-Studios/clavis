package it.hurts.shatterbyte.clavis.forge;

import dev.architectury.platform.forge.EventBuses;
import it.hurts.shatterbyte.clavis.common.Clavis;
import it.hurts.shatterbyte.clavis.common.network.ChunkListeners;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Clavis.MOD_ID)
@Mod.EventBusSubscriber(modid = Clavis.MOD_ID)
public final class ClavisForge {
    public ClavisForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Architectury's DeferredRegister needs the mod bus registered first on Forge
        EventBuses.registerModEventBus(Clavis.MOD_ID, modBus);

        Clavis.init();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            new ClavisForgeClient(modBus);
        }
    }

    @SubscribeEvent
    public static void loadChunk(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk) || !event.isNewChunk()) {
            return;
        }

        ChunkListeners.onGenerate(level, chunk);
    }
}
