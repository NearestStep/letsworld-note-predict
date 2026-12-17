package com.letsworld.notepredict.mixin;

import com.letsworld.notepredict.SeismicPredict;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.entity.state.TntRenderState;
import net.minecraft.world.entity.item.PrimedTnt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TntRenderer.class)
public abstract class TntRendererMixin {
	@Shadow
	@Final
	private BlockModelResolver blockModelResolver;

	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/item/PrimedTnt;Lnet/minecraft/client/renderer/entity/state/TntRenderState;F)V",
			at = @At("TAIL"))
	private void letsworld$seismicPrimedLook(PrimedTnt tnt, TntRenderState state, float partialTick, CallbackInfo ci) {
		if (!SeismicPredict.isSeismicPrimed(tnt)) {
			return;
		}
		this.blockModelResolver.update(state.blockState, SeismicPredict.noteBlockState(), TntRenderer.BLOCK_DISPLAY_CONTEXT);
	}
}
