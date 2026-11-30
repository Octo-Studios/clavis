package it.hurts.shatterbyte.clavis.common.network;

import it.hurts.shatterbyte.clavis.common.network.packet.*;
import it.hurts.shatterbyte.clavis.common.octolib.module.network.Packet;

public class PacketRegistry {
    public static void register() {
        Packet.registerS2C(OpenLockpickingPacket.ID, OpenLockpickingPacket::new);
        Packet.registerC2S(FinishLockpickingPacket.ID, FinishLockpickingPacket::new);
        Packet.registerC2S(LockRequestPacket.ID, LockRequestPacket::new);
        Packet.registerS2C(ReceiveLocksForRenderingPacket.ID, ReceiveLocksForRenderingPacket::new);
        Packet.registerS2C(RemoveLockPacket.ID, RemoveLockPacket::new);
        Packet.registerS2C(AddLockPacket.ID, AddLockPacket::new);
        Packet.registerC2S(CheckIfLockedPacket.ID, CheckIfLockedPacket::new);
    }
}
