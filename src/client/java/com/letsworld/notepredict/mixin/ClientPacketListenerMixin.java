package com.letsworld.notepredict.mixin;

import com.letsworld.notepredict.spore.RegisterChannelPayload;
import com.letsworld.notepredict.spore.SporeCampfirePayload;
import com.letsworld.notepredict.spore.SporeCampfires;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(
            method = "handleCustomPayload(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void letsworld$sporeCampfires(CustomPacketPayload payload, CallbackInfo ci) {
        if (payload instanceof SporeCampfirePayload p) {
            SporeCampfires.handle(p);
            ci.cancel();
        }
    }

    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void letsworld$registerChannel(ClientboundLoginPacket packet, CallbackInfo ci) {
        SporeCampfires.clear();
        ((ClientPacketListener) (Object) this)
                .send(new ServerboundCustomPayloadPacket(new RegisterChannelPayload(SporeCampfirePayload.ID.toString())));
    }
}
