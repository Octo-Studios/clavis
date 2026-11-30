package it.hurts.shatterbyte.clavis.common.octolib.module.network;

import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.function.Function;

/**
 * Backport of OctoLib 0.6.x {@code Packet} to Architectury 9 (1.20.1), which works with raw
 * {@link FriendlyByteBuf}s and {@link ResourceLocation} ids instead of payload types/stream codecs.
 * <p>
 * Packets are decoded on the network thread and handled on the main thread, matching how
 * payload handlers behave on 1.21.
 */
public abstract class Packet {
    protected Packet() {

    }

    public Packet(FriendlyByteBuf buf) {

    }

    public abstract ResourceLocation getId();

    public abstract void write(FriendlyByteBuf buf);

    public final void handle(NetworkManager.PacketContext packetContext) {
        switch (packetContext.getEnvironment()) {
            case CLIENT -> this.handleClient(packetContext);
            case SERVER -> this.handleServer(packetContext);
        }
    }

    @Environment(EnvType.CLIENT)
    protected void handleClient(NetworkManager.PacketContext packetContext) {

    }

    protected void handleServer(NetworkManager.PacketContext packetContext) {

    }

    public FriendlyByteBuf toBuf() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        this.write(buf);
        return buf;
    }

    public static ResourceLocation createId(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    public static <T extends Packet> void registerS2C(ResourceLocation id, Function<FriendlyByteBuf, T> decoder) {
        if (Platform.getEnvironment() != Env.CLIENT) {
            return;
        }

        NetworkManager.registerReceiver(NetworkManager.Side.S2C, id, (buf, context) -> {
            T packet = decoder.apply(buf);
            context.queue(() -> packet.handle(context));
        });
    }

    public static <T extends Packet> void registerC2S(ResourceLocation id, Function<FriendlyByteBuf, T> decoder) {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, id, (buf, context) -> {
            T packet = decoder.apply(buf);
            context.queue(() -> packet.handle(context));
        });
    }

    @Environment(EnvType.CLIENT)
    public static void sendToServer(Packet packet) {
        NetworkManager.sendToServer(packet.getId(), packet.toBuf());
    }

    public static void sendToPlayer(ServerPlayer player, Packet packet) {
        NetworkManager.sendToPlayer(player, packet.getId(), packet.toBuf());
    }

    public static void sendToPlayers(Collection<ServerPlayer> players, Packet packet) {
        if (players.isEmpty()) {
            return;
        }

        NetworkManager.sendToPlayers(players, packet.getId(), packet.toBuf());
    }
}
