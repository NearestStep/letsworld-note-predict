package com.letsworld.notepredict.mixin;

import com.letsworld.notepredict.LetsWorldNotePredictClient;
import com.letsworld.notepredict.spore.SporeCampfires;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.RisingParticle;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Spore torch: swap flame sprite for spore_flame.
 * Texture = soul_fire_flame with hue → campfire purple (keeps 4 tones; naive
 * hue on orange flame collapses to 2 colors). AtlasIds.PARTICLES, not LOCATION_*.
 */
@Mixin(FlameParticle.class)
public abstract class FlameParticleMixin extends RisingParticle {
    private static final Identifier SPORE_FLAME = Identifier.withDefaultNamespace("spore_flame");
    private static boolean warnedMissing;

    protected FlameParticleMixin(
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

    @Inject(method = "<init>", at = @At("RETURN"))
    private void letsworld$sporeFlameSprite(
            ClientLevel level,
            double x,
            double y,
            double z,
            double xd,
            double yd,
            double zd,
            TextureAtlasSprite sprite,
            CallbackInfo ci) {
        if (!isSporeTorchNear(x, y, z)) {
            return;
        }
        TextureAtlasSprite purple = sporeFlameSprite();
        if (purple == null) {
            return;
        }
        this.setSprite(purple);
        this.rCol = 1.0f;
        this.gCol = 1.0f;
        this.bCol = 1.0f;
    }

    private static TextureAtlasSprite sporeFlameSprite() {
        try {
            TextureAtlas atlas =
                    Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES);
            TextureAtlasSprite s = atlas.getSprite(SPORE_FLAME);
            if (s == null || s.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
                warnMissing("missing sprite minecraft:spore_flame");
                return null;
            }
            return s;
        } catch (Exception e) {
            warnMissing(e.toString());
            return null;
        }
    }

    private static void warnMissing(String detail) {
        if (warnedMissing) {
            return;
        }
        warnedMissing = true;
        LetsWorldNotePredictClient.LOGGER.warn(
                "spore_flame not available on particles atlas ({}); spore torch keeps vanilla flame",
                detail);
    }

    private static boolean isSporeTorchNear(double x, double y, double z) {
        BlockPos near = BlockPos.containing(x, y, z);
        for (BlockPos p : new BlockPos[]{near, near.below(), near.below(2)}) {
            if (!SporeCampfires.isSporeTorch(p)) {
                continue;
            }
            ClientLevel clientLevel = Minecraft.getInstance().level;
            if (clientLevel == null) {
                return true;
            }
            BlockState state = clientLevel.getBlockState(p);
            if (state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH)) {
                return true;
            }
        }
        return false;
    }
}
