package it.hurts.shatterbyte.clavis.common.network.packet;

import dev.architectury.networking.NetworkManager;
import it.hurts.shatterbyte.clavis.common.Clavis;
import it.hurts.shatterbyte.clavis.common.client.render.LockWorldRenderer;
import it.hurts.shatterbyte.clavis.common.data.Lock;
import it.hurts.shatterbyte.clavis.common.octolib.module.network.Packet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public class AddLockPacket extends Packet {
    public static final ResourceLocation ID = Packet.createId(Clavis.MOD_ID, "add_lock");

    Lock lock;

    public AddLockPacket(FriendlyByteBuf buf) {
        this.lock = buf.readJsonWithCodec(Lock.CODEC);
    }

    public AddLockPacket(Lock lock) {
        this.lock = lock;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeJsonWithCodec(Lock.CODEC, this.lock);
    }

    @Override
    @Environment(EnvType.CLIENT)
    protected void handleClient(NetworkManager.PacketContext packetContext) {
        LockWorldRenderer.FOR_RENDERING.add(lock);
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }
}