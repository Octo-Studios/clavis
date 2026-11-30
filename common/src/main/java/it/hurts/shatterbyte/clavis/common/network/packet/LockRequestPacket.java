package it.hurts.shatterbyte.clavis.common.network.packet;

import dev.architectury.networking.NetworkManager;
import it.hurts.shatterbyte.clavis.common.Clavis;
import it.hurts.shatterbyte.clavis.common.LockManager;
import it.hurts.shatterbyte.clavis.common.data.Lock;
import it.hurts.shatterbyte.clavis.common.octolib.module.network.Packet;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

import java.util.List;

public class LockRequestPacket extends Packet {
    public static final ResourceLocation ID = Packet.createId(Clavis.MOD_ID, "request_locks");

    ChunkPos pos;

    public LockRequestPacket(FriendlyByteBuf buf) {
        this.pos = new ChunkPos(buf.readInt(), buf.readInt());
    }

    public LockRequestPacket(ChunkPos pos) {
        this.pos = pos;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeInt(pos.x);
        buf.writeInt(pos.z);
    }

    @Override
    protected void handleServer(NetworkManager.PacketContext packetContext) {
        if (Clavis.CONFIG.isDisableLockRendering()) {
            return;
        }

        ServerPlayer player = (ServerPlayer) packetContext.getPlayer();
        ServerLevel level = player.serverLevel();

        List<Lock> locks = LockManager.getLocksAt(level, player, pos);
        if (locks.isEmpty()) {
            return;
        }

        Packet.sendToPlayer((ServerPlayer) packetContext.getPlayer(), new ReceiveLocksForRenderingPacket(locks));
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }
}