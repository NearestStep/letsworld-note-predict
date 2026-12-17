package com.letsworld.notepredict.spore;

import java.nio.charset.StandardCharsets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RegisterChannelPayload(String channels) implements CustomPacketPayload {
    public static final Identifier ID = Identifier.withDefaultNamespace("register");
    public static final CustomPacketPayload.Type<RegisterChannelPayload> TYPE = new CustomPacketPayload.Type<>(ID);

    public void write(FriendlyByteBuf buf) {
        buf.writeBytes(this.channels.getBytes(StandardCharsets.US_ASCII));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
