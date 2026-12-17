package com.letsworld.notepredict.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * MC 26.4 routes inventory item tooltips through {@link Tooltip} and, when
 * {@code TooltipDisplay.split_lines} is true (default), wraps at 170px via
 * {@link Tooltip#splitTooltip}. That breaks BetterGUI lore centered with
 * leading/trailing spaces. Keep soft newlines, do not width-wrap (26.2-style).
 */
@Mixin(Tooltip.class)
public abstract class TooltipSplitMixin {
	@Inject(method = "splitTooltip", at = @At("HEAD"), cancellable = true)
	private static void letsworld$keepFullTooltipWidth(
			Minecraft minecraft,
			Component message,
			CallbackInfoReturnable<List<FormattedCharSequence>> cir
	) {
		cir.setReturnValue(minecraft.font.split(message, Integer.MAX_VALUE));
	}
}
