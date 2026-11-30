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

import java.util.List;

public class ReceiveLocksForRenderingPacket extends Packet {
    public static final ResourceLocation ID = Packet.createId(Clavis.MOD_ID, "receive_locks");

    List<Lock> locks;

    public ReceiveLocksForRenderingPacket(FriendlyByteBuf buf) {
        this.locks = buf.readJsonWithCodec(Lock.CODEC.listOf());
    }

    public ReceiveLocksForRenderingPacket(List<Lock> locks) {
        this.locks = locks;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeJsonWithCodec(Lock.CODEC.listOf(), locks);
    }

    @Override
    @Environment(EnvType.CLIENT)
    protected void handleClient(NetworkManager.PacketContext packetContext) {
        LockWorldRenderer.FOR_RENDERING.addAll(locks);
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }
}