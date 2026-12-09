package dev.imb11.sync.remote;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record C2SRemoteAppliedPacket(RemoteSubscriptionId subscription, long sequence) implements CustomPacketPayload {
    public static final Type<C2SRemoteAppliedPacket> PACKET_ID = new Type<>(Identifier.fromNamespaceAndPath("glass", "remote_applied"));
    public static final StreamCodec<RegistryFriendlyByteBuf, C2SRemoteAppliedPacket> PACKET_CODEC = StreamCodec.ofMember(C2SRemoteAppliedPacket::write, C2SRemoteAppliedPacket::read);

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }

    private void write(RegistryFriendlyByteBuf buf) {
        subscription.write(buf);
        buf.writeVarLong(sequence);
    }

    private static C2SRemoteAppliedPacket read(RegistryFriendlyByteBuf buf) {
        return new C2SRemoteAppliedPacket(RemoteSubscriptionId.read(buf), buf.readVarLong());
    }
}
