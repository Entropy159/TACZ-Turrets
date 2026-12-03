package com.entropy.tacz_turrets.network;

//? if forge {
import com.entropy.tacz_turrets.TACZTurrets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
//?} else {
/*import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
*///?}

public class TACZTurretsNetwork {
    //? if forge {
    private static final String VERSION = "3";

    private static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(TACZTurrets.id("main"))
            .networkProtocolVersion(() -> VERSION)
            .clientAcceptedVersions(VERSION::equals)
            .serverAcceptedVersions(VERSION::equals)
            .simpleChannel();

    public static void register() {
        CHANNEL.registerMessage(0, ToggleAllyPacket.class, ToggleAllyPacket::encode, ToggleAllyPacket::decode, ToggleAllyPacket::handle);
        CHANNEL.registerMessage(1, DesignatorFirePacket.class, DesignatorFirePacket::encode, DesignatorFirePacket::decode, DesignatorFirePacket::handle);
        CHANNEL.registerMessage(2, EnabledTurretsPacket.class, EnabledTurretsPacket::encode, EnabledTurretsPacket::decode, EnabledTurretsPacket::handle);
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendToPlayer(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
    //?} else {
    /*public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("3")
                .playToServer(ToggleAllyPacket.TYPE, ToggleAllyPacket.STREAM_CODEC, ToggleAllyPacket::handle)
                .playToServer(DesignatorFirePacket.TYPE, DesignatorFirePacket.STREAM_CODEC, DesignatorFirePacket::handle)
                .playToClient(EnabledTurretsPacket.TYPE, EnabledTurretsPacket.STREAM_CODEC, EnabledTurretsPacket::handle);
    }

    public static void sendToServer(CustomPacketPayload packet) {
        PacketDistributor.sendToServer(packet);
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload packet) {
        PacketDistributor.sendToPlayer(player, packet);
    }
    *///?}
}
