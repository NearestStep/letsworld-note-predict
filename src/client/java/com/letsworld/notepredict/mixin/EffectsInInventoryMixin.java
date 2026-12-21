package com.letsworld.notepredict.mixin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EffectsInInventory.class)
public abstract class EffectsInInventoryMixin {
	@Redirect(
		method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/player/LocalPlayer;getActiveEffects()Ljava/util/Collection;"
		)
	)
	private Collection<MobEffectInstance> letsworld$filterVisibleEffects(LocalPlayer player) {
		Collection<MobEffectInstance> active = player.getActiveEffects();
		if (active.isEmpty()) {
			return active;
		}
		List<MobEffectInstance> visible = new ArrayList<>(active.size());
		for (MobEffectInstance inst : active) {
			if (inst.showIcon()) {
				visible.add(inst);
			}
		}
		return visible;
	}
}