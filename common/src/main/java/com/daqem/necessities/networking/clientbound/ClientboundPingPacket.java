package com.daqem.necessities.networking.clientbound;

import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import com.daqem.necessities.Necessities;
import net.minecraft.network.FriendlyByteBuf;

public class ClientboundPingPacket implements CustomPacketPayload {

    public static final Type<ClientboundPingPacket> TYPE = new Type<>(Necessities.API.getId("ping"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundPingPacket> CODEC =
            StreamCodec.unit(new ClientboundPingPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}