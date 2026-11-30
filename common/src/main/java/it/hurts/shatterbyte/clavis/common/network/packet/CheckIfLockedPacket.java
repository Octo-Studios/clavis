package it.hurts.shatterbyte.clavis.common.network.packet;

import dev.architectury.networking.NetworkManager;
import it.hurts.shatterbyte.clavis.common.Clavis;
import it.hurts.shatterbyte.clavis.common.LockManager;
import it.hurts.shatterbyte.clavis.common.data.Lock;
import it.hurts.shatterbyte.clavis.common.data.LootUtils;
import it.hurts.shatterbyte.clavis.common.registry.ItemRegistry;
import it.hurts.shatterbyte.clavis.common.octolib.module.network.Packet;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class CheckIfLockedPacket extends Packet {
    public static final ResourceLocation ID = Packet.createId(Clavis.MOD_ID, "check_locked");

    BlockPos blockPos;
    InteractionHand hand;

    public CheckIfLockedPacket(FriendlyByteBuf buf) {
        this.blockPos = buf.readBlockPos();
        this.hand = buf.readEnum(InteractionHand.class);
    }

    public CheckIfLockedPacket(BlockPos blockPos, InteractionHand hand) {
        this.blockPos = blockPos;
        this.hand = hand;
    }
    
    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(blockPos);
        buf.writeEnum(hand);
    }

    @Override
    protected void handleServer(NetworkManager.PacketContext packetContext) {
        ServerPlayer player = (ServerPlayer) packetContext.getPlayer();
        List<Lock> locks = LockManager.getLocksAt(player.serverLevel(), player, blockPos);
        if (locks.isEmpty()) {
            return;
        }

        ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.is(ItemRegistry.LOCK_PICK.get())) {
            LootUtils.unlockWithQuality(player.serverLevel(), player, blockPos, locks.get(0), Clavis.CONFIG.getStartingQuality());
            itemInHand.shrink(1);
            return;
        }

        Packet.sendToPlayer(player, new OpenLockpickingPacket(blockPos, locks.get(0)));
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }
}