package com.letsworld.notepredict.mixin;

import com.letsworld.notepredict.spore.SporeCampfires;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Suppress blue SOUL_FIRE_FLAME on marked spore torches.
 * Vanilla FLAME stays (hue shifted in FlameParticleMixin); smoke untouched.
 */
@Mixin(ClientLevel.class)
public abstract class ClientLevelParticleMixin {
    @Inject(
            method = "addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V",
            at = @At("HEAD"),
            cancellable = true)
    private void letsworld$suppressSoulFlame(
            ParticleOptions options,
            double x,
            double y,
            double z,
            double xd,
            double yd,
            double zd,
            CallbackInfo ci) {
        if (options.getType() != ParticleTypes.SOUL_FIRE_FLAME) {
            return;
        }
        if (findSporeTorch(BlockPos.containing(x, y, z)) == null) {
            return;
        }
        ci.cancel();
    }

    private static BlockPos findSporeTorch(BlockPos near) {
        for (BlockPos p : new BlockPos[]{near, near.below(), near.below(2)}) {
            if (!SporeCampfires.isSporeTorch(p)) {
                continue;
            }
            ClientLevel level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null) {
                return p;
            }
            BlockState state = level.getBlockState(p);
            if (state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH)) {
                return p;
            }
        }
        return null;
    }
}
