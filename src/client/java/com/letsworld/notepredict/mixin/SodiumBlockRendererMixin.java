package com.letsworld.notepredict.mixin;

import com.letsworld.notepredict.TemperedGlassModels;
import com.letsworld.notepredict.spore.SporeCampfireModels;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
public abstract class SodiumBlockRendererMixin {
    @ModifyVariable(method = "renderModel", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private BlockStateModel letsworld$sporeCampfireModel(
            BlockStateModel model, BlockStateModel originalModel, BlockState state, BlockPos pos) {
        return TemperedGlassModels.forState(state, SporeCampfireModels.forPos(state, pos, model));
    }
}
