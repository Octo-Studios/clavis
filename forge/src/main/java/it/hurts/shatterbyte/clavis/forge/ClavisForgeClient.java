package it.hurts.shatterbyte.clavis.forge;

import it.hurts.shatterbyte.clavis.common.ClavisClient;
import net.minecraftforge.eventbus.api.IEventBus;

public final class ClavisForgeClient {
    public ClavisForgeClient(IEventBus modBus) {
        ClavisClient.init();
    }
}
