package com.letsworld.notepredict.mixin;

import com.letsworld.notepredict.TemperedGlass;
import com.letsworld.notepredict.spore.SporeCampfireModels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Destroy/crack crumbs sample BlockState particle icon (vanilla). Swap to spore
 * texture when the broken block is a marked spore torch/lantern/campfire.
 *
 * Tempered glass (note block basedrum note 9) uses the opaque pack texture
 * block/tempered_glass as particle icon, so its crumbs are opaque squares.
 * Swap to vanilla block/glass and use the translucent terrain particle layer.
 */
@Mixin(TerrainParticle.class)
public abstract class TerrainParticleMixin extends SingleQuadParticle {
    @Shadow
    @Final
    @Mutable
    private SingleQuadParticle.Layer layer;

    private static final Identifier VANILLA_GLASS = Identifier.withDefaultNamespace("block/glass");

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
        if (TemperedGlass.isTemperedGlass(state)) {
            try {
                TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
                TextureAtlasSprite glass = atlas.getSprite(VANILLA_GLASS);
                if (glass != null && !glass.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
                    this.setSprite(glass);
                    this.layer = SingleQuadParticle.Layer.bySprite(glass);
                }
            } catch (LinkageError | RuntimeException ignored) {
                // keep vanilla crumbs if atlas is not ready
            }
        }
    }
}