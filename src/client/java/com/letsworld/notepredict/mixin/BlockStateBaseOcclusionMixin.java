package com.letsworld.notepredict.mixin;

import com.letsworld.notepredict.SeismicPredict;
import com.letsworld.notepredict.TemperedGlass;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tempered glass is a note_block on the wire. Empty face occlusion lets the grass
 * under it stay visible through the translucent mesh, but note_block still caches
 * isSolidRender=true and lightDampening=15. Sodium then stores sky/block light 0
 * for that cell (LightDataAccess: fo && lu==0) and treats corners as opaque
 * (op = viewBlocking && lightDampening != 0), so adjacent tempered glass on grass
 * paints a soft AO blob on the grass top under the shared vertex.
 *
 * Match vanilla TransparentBlock: not solid for render, sky passes, dampening 0.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseOcclusionMixin {
	@Inject(method = "getFaceOcclusionShape", at = @At("HEAD"), cancellable = true)
	private void letsworld$temperedGlassNoOcclusion(Direction direction, CallbackInfoReturnable<VoxelShape> cir) {
		BlockState state = (BlockState) (Object) this;
		if (TemperedGlass.isTemperedGlass(state)) {
			cir.setReturnValue(Shapes.empty());
		}
	}

	@Inject(method = "isSolidRender", at = @At("HEAD"), cancellable = true)
	private void letsworld$temperedGlassNotSolidRender(CallbackInfoReturnable<Boolean> cir) {
		BlockState state = (BlockState) (Object) this;
		if (TemperedGlass.isTemperedGlass(state)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "getLightDampening", at = @At("HEAD"), cancellable = true)
	private void letsworld$temperedGlassNoLightDampening(CallbackInfoReturnable<Integer> cir) {
		BlockState state = (BlockState) (Object) this;
		if (TemperedGlass.isTemperedGlass(state)) {
			cir.setReturnValue(0);
		}
	}

	@Inject(method = "propagatesSkylightDown", at = @At("HEAD"), cancellable = true)
	private void letsworld$temperedGlassPropagatesSky(CallbackInfoReturnable<Boolean> cir) {
		BlockState state = (BlockState) (Object) this;
		if (TemperedGlass.isTemperedGlass(state)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
	private void letsworld$seismicInstantBreak(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Float> cir) {
		BlockState state = (BlockState) (Object) this;
		if (SeismicPredict.isSeismicBlock(state)) {
			cir.setReturnValue(0.0F);
		}
	}

	@Inject(method = "getShadeBrightness", at = @At("HEAD"), cancellable = true)
	private void letsworld$temperedGlassShadeBrightness(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Float> cir) {
		BlockState state = (BlockState) (Object) this;
		if (TemperedGlass.isTemperedGlass(state)) {
			cir.setReturnValue(1.0F);
		}
	}

	@Inject(method = "skipRendering", at = @At("HEAD"), cancellable = true)
	private void letsworld$temperedGlassConnect(BlockState adjacent, Direction direction, CallbackInfoReturnable<Boolean> cir) {
		BlockState state = (BlockState) (Object) this;
		if (TemperedGlass.isTemperedGlass(state) && TemperedGlass.isTemperedGlass(adjacent)) {
			cir.setReturnValue(true);
		}
	}
}
