package com.letsworld.notepredict.mixin;

import com.letsworld.notepredict.AragonitePredict;
import com.letsworld.notepredict.CarbidePredict;
import com.letsworld.notepredict.GraphitePredict;
import com.letsworld.notepredict.MixerPredict;
import com.letsworld.notepredict.SeismicPredict;
import com.letsworld.notepredict.SiliconPredict;
import com.letsworld.notepredict.spore.SporeCampfireClient;
import com.letsworld.notepredict.spore.SporeCampfires;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void letsworld$beginUse(
            LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (player == null) {
            SporeCampfires.placingSpore = false;
            return;
        }
        byte type = SporeCampfireClient.placingType(player.getItemInHand(hand));
        SporeCampfires.placingSpore = type >= 0;
        SporeCampfires.placingType = type >= 0 ? type : 0;
    }

    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void letsworld$endUse(
            LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        SporeCampfires.placingSpore = false;
    }

    @Inject(method = "performUseItemOn", at = @At("HEAD"), cancellable = true)
    private void letsworld$predictCustomNoteBlocks(
            LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (player == null || player.isSpectator()) {
            return;
        }
        ItemStack held = player.getItemInHand(hand);
        BlockState predicted = predictedState(held);
        if (predicted == null) {
            return;
        }
        Level level = player.level();
        BlockPos clickedPos = hit.getBlockPos();
        BlockState clicked = level.getBlockState(clickedPos);
        if (!clicked.is(BlockTags.REPLACEABLE)) {
            return;
        }
        if (clicked.canBeReplaced(new BlockPlaceContext(player, hand, held, hit))) {
            return;
        }
        level.setBlock(clickedPos, predicted, 11);
        cir.setReturnValue(InteractionResult.SUCCESS);
    }

    private static BlockState predictedState(ItemStack held) {
        if (held.isEmpty()) {
            return null;
        }
        if (MixerPredict.isMixerItem(held)) {
            return MixerPredict.noteBlockState();
        }
        if (GraphitePredict.isGraphiteBlockItem(held)) {
            return GraphitePredict.noteBlockState();
        }
        if (SiliconPredict.isSiliconBlockItem(held)) {
            return SiliconPredict.noteBlockState();
        }
        if (CarbidePredict.isCarbideBlockItem(held)) {
            return CarbidePredict.noteBlockState();
        }
        if (AragonitePredict.isAragoniteItem(held)) {
            return AragonitePredict.noteBlockState();
        }
        if (SeismicPredict.isSeismicTntItem(held)) {
            return SeismicPredict.noteBlockState();
        }
        return null;
    }
}
