package com.entropy.tacz_turrets.network;

import com.entropy.tacz_turrets.config.TACZTurretsConfig;
import com.entropy.tacz_turrets.mixin.CreativeModeTabsAccessor;
//? if forge {
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;
//?} else {
/*import com.entropy.tacz_turrets.TACZTurrets;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
*///?}

//? if forge {
public record EnabledTurretsPacket(int mask) {
    public static void encode(EnabledTurretsPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.mask);
    }

    public static EnabledTurretsPacket decode(FriendlyByteBuf buf) {
        return new EnabledTurretsPacket(buf.readVarInt());
    }

    public static void handle(EnabledTurretsPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(packet::apply);
        context.get().setPacketHandled(true);
    }
//?} else {
/*public record EnabledTurretsPacket(int mask) implements CustomPacketPayload {
    public static final Type<EnabledTurretsPacket> TYPE = new Type<>(TACZTurrets.id("enabled_turrets"));
    public static final StreamCodec<ByteBuf, EnabledTurretsPacket> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(EnabledTurretsPacket::new, EnabledTurretsPacket::mask);

    @Override
    public Type<EnabledTurretsPacket> type() {
        return TYPE;
    }

    public static void handle(EnabledTurretsPacket packet, IPayloadContext context) {
        context.enqueueWork(packet::apply);
    }
*///?}

    private void apply() {
        TACZTurretsConfig.setServerEnabledTypes(mask);
        CreativeModeTabsAccessor.setCachedParameters(null);
    }
}
