package it.hurts.shatterbyte.clavis.common.network.packet;

import dev.architectury.networking.NetworkManager;
import it.hurts.shatterbyte.clavis.common.Clavis;
import it.hurts.shatterbyte.clavis.common.ClavisClient;
import it.hurts.shatterbyte.clavis.common.client.screen.LockpickingScreen;
import it.hurts.shatterbyte.clavis.common.data.Lock;
import it.hurts.shatterbyte.clavis.common.octolib.module.network.Packet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public class OpenLockpickingPacket extends Packet {
    public static final ResourceLocation ID = Packet.createId(Clavis.MOD_ID, "lockpicking_packet");

    BlockPos blockPos;
    Lock lock;

    public OpenLockpickingPacket(FriendlyByteBuf buf) {
        this.blockPos = buf.readBlockPos();
        this.lock = buf.readJsonWithCodec(Lock.CODEC);
    }

    public OpenLockpickingPacket(BlockPos blockPos, Lock lock) {
        this.blockPos = blockPos;
        this.lock = lock;
    }
    
    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(blockPos);
        buf.writeJsonWithCodec(Lock.CODEC, lock);
    }

    @Override
    @Environment(EnvType.CLIENT)
    protected void handleClient(NetworkManager.PacketContext packetContext) {
        if (Minecraft.getInstance().screen instanceof LockpickingScreen) {
            return;
        }

        packetContext.queue(() -> ClavisClient.openScreen(lock, blockPos));
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }
}