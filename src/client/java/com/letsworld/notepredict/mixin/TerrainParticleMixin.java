package com.letsworld.notepredict.mixin;

import com.letsworld.notepredict.spore.SporeCampfireModels;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Destroy/crack crumbs sample BlockState particle icon (vanilla). Swap to spore
 * texture when the broken block is a marked spore torch/lantern/campfire.
 */
@Mixin(TerrainParticle.class)
public abstract class TerrainParticleMixin extends SingleQuadParticle {
    protected TerrainParticleMixin(
            ClientLevel level,
            double x,
            double y,
            double z,
            double xd,
            double yd,
            double zd,
            TextureAtlasSprite sprite) {
        super(level, x, y, z, xd, yd, zd, sprite);
    }

    @Inject(
            method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V",
            at = @At("RETURN"))
    private void letsworld$sporeDestroySprite(
            ClientLevel level,
            double x,
            double y,
            double z,
            double xd,
            double yd,
            double zd,
            BlockState state,
            BlockPos pos,
            CallbackInfo ci) {
        TextureAtlasSprite spore = SporeCampfireModels.particleSpriteFor(state, pos);
        if (spore != null) {
            this.setSprite(spore);
        }
    }
}
