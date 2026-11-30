package it.hurts.shatterbyte.clavis.forge;

import it.hurts.shatterbyte.clavis.common.Clavis;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Clavis.MOD_ID)
public class InteractionBlockers {
    @SubscribeEvent
    public static void onPiston(PistonEvent.Pre e) {

    }
}
