package com.letsworld.notepredict.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoteBlock.class)
public abstract class NoteBlockMixin {
	@Inject(method = "setInstrument", at = @At("HEAD"), cancellable = true)
	private void letsworld$skipClientInstrumentGuess(
			LevelReader level,
			BlockPos position,
			BlockState state,
			CallbackInfoReturnable<BlockState> cir
	) {
		if (level instanceof Level world && world.isClientSide()) {
			cir.setReturnValue(state);
		}
	}
}
