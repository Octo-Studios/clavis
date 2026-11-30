package it.hurts.shatterbyte.clavis.forge.client;

import it.hurts.shatterbyte.clavis.common.Clavis;
import it.hurts.shatterbyte.clavis.common.client.render.LockWorldRenderer;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Clavis.MOD_ID, value = Dist.CLIENT)
public class RenderEvent {
    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            LockWorldRenderer.render(e.getCamera(), e.getProjectionMatrix(), e.getPoseStack(), e.getPartialTick(), Minecraft.getInstance().renderBuffers().bufferSource(), Minecraft.getInstance().level, e.getFrustum());
        }
    }
}
