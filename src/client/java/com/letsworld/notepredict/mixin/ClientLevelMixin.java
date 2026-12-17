package com.letsworld.notepredict.mixin;

import com.letsworld.notepredict.AragonitePredict;
import com.letsworld.notepredict.CarbidePredict;
import com.letsworld.notepredict.GraphitePredict;
import com.letsworld.notepredict.MixerPredict;
import com.letsworld.notepredict.SeismicPredict;
import com.letsworld.notepredict.SiliconPredict;
import com.letsworld.notepredict.spore.SporeCampfirePayload;
import com.letsworld.notepredict.spore.SporeCampfires;
import java.util.function.BooleanSupplier;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Invoker("getBlockStatePredictionHandler")
    protected abstract BlockStatePredictionHandler invokeGetBlockStatePredictionHandler();

    @ModifyVariable(method = "setBlock", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private BlockState letsworld$predictCustomBlocks(BlockState state) {
        if (!this.invokeGetBlockStatePredictionHandler().isPredicting()) {
            return state;
        }
        if (MixerPredict.isHoldingMixer() && (state.is(Blocks.BARRIER) || state.is(Blocks.NOTE_BLOCK))) {
            return MixerPredict.noteBlockState();
        }
        if (AragonitePredict.isHoldingAragonite() && (state.is(Blocks.BARRIER) || state.is(Blocks.NOTE_BLOCK))) {
            return AragonitePredict.noteBlockState();
        }
        if (GraphitePredict.isHoldingGraphiteBlock() && (state.is(Blocks.BARRIER) || state.is(Blocks.NOTE_BLOCK))) {
            return GraphitePredict.noteBlockState();
        }
        if (SiliconPredict.isHoldingSiliconBlock() && (state.is(Blocks.BARRIER) || state.is(Blocks.NOTE_BLOCK))) {
            return SiliconPredict.noteBlockState();
        }
        if (CarbidePredict.isHoldingCarbideBlock() && (state.is(Blocks.BARRIER) || state.is(Blocks.NOTE_BLOCK))) {
            return CarbidePredict.noteBlockState();
        }
        if (SeismicPredict.isHoldingSeismicTnt() && (state.is(Blocks.BARRIER) || state.is(Blocks.NOTE_BLOCK))) {
            return SeismicPredict.noteBlockState();
        }
        return state;
    }

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"))
    private void letsworld$sporePredict(
            BlockPos pos, BlockState state, int flags, int limit, CallbackInfoReturnable<Boolean> cir) {
        if (!SporeCampfires.placingSpore || !this.invokeGetBlockStatePredictionHandler().isPredicting()) {
            if (!state.is(Blocks.SOUL_CAMPFIRE)
                    && !state.is(Blocks.TORCH)
                    && !state.is(Blocks.WALL_TORCH)
                    && !state.is(Blocks.LANTERN)) {
                SporeCampfires.onBlockState(pos, state);
            }
            return;
        }
        byte type = SporeCampfires.placingType;
        boolean match = switch (type) {
            case SporeCampfirePayload.TYPE_CAMPFIRE -> state.is(Blocks.SOUL_CAMPFIRE);
            case SporeCampfirePayload.TYPE_TORCH -> state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH);
            case SporeCampfirePayload.TYPE_LAMP -> state.is(Blocks.LANTERN);
            default -> false;
        };
        if (match) {
            SporeCampfires.predict(pos.asLong(), type);
        } else {
            SporeCampfires.onBlockState(pos, state);
        }
    }

    @Inject(
            method = "setServerVerifiedBlockState",
            at = @At(
                    value = "INVOKE",
                    target =
                            "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z"))
    private void letsworld$sporeServerState(BlockPos pos, BlockState state, int flags, CallbackInfo ci) {
        SporeCampfires.onBlockState(pos, state);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void letsworld$sporeTick(BooleanSupplier haveTime, CallbackInfo ci) {
        SporeCampfires.tick();
    }
}
