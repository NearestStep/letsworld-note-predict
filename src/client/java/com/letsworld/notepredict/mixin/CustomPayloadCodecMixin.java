package com.letsworld.notepredict.mixin;

import com.letsworld.notepredict.spore.RegisterChannelPayload;
import com.letsworld.notepredict.spore.SporeCampfirePayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.network.protocol.common.custom.CustomPacketPayload$1")
public abstract class CustomPayloadCodecMixin {
    @Inject(method = "findCodec", at = @At("HEAD"), cancellable = true)
    private void letsworld$sporeCodec(Identifier id, CallbackInfoReturnable<StreamCodec> cir) {
        if (SporeCampfirePayload.ID.equals(id)) {
            cir.setReturnValue(SporeCampfirePayload.CODEC);
        }
    }

    @Inject(
            method =
                    "encode(Lnet/minecraft/network/FriendlyByteBuf;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void letsworld$encodeRegister(FriendlyByteBuf buf, CustomPacketPayload payload, CallbackInfo ci) {
        if (payload instanceof RegisterChannelPayload reg) {
            buf.writeIdentifier(RegisterChannelPayload.ID);
            reg.write(buf);
            ci.cancel();
        }
    }
}
