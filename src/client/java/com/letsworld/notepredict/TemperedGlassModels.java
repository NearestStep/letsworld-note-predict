package com.letsworld.notepredict;

import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public final class TemperedGlassModels {
    private static final Identifier PACK_TEXTURE = Identifier.withDefaultNamespace("block/tempered_glass");
    private static final Identifier MOD_TEXTURE =
            Identifier.fromNamespaceAndPath("letsworld_note_predict", "block/tempered_glass_transparent");

    private static final Direction[] DIRS = Direction.values();
    private static final Map<BlockStateModel, BlockStateModel> MODELS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile boolean failed;
    private static final RecordComponent[] MI_COMPONENTS;
    private static final Constructor<BakedQuad.MaterialInfo> MI_CTOR;

    private TemperedGlassModels() {
    }

    public static BlockStateModel forState(BlockState state, BlockStateModel model) {
        if (failed || model == null || !TemperedGlass.isTemperedGlass(state)) {
            return model;
        }
        try {
            return MODELS.computeIfAbsent(model, TemperedGlassModels::wrap);
        } catch (LinkageError | RuntimeException e) {
            if (!failed) {
                failed = true;
                LetsWorldNotePredictClient.LOGGER.error("[tempered-glass] transparent render disabled", e);
            }
            return model;
        }
    }

    private static BlockStateModel wrap(BlockStateModel base) {
        TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
        TextureAtlasSprite transparent = valid(atlas.getSprite(MOD_TEXTURE));
        if (transparent == null) {
            return base;
        }
        return new RemapModel(base, transparent);
    }

    private static TextureAtlasSprite valid(TextureAtlasSprite s) {
        return s == null || s.contents().name().equals(MissingTextureAtlasSprite.getLocation()) ? null : s;
    }

    private static boolean isPackTexture(TextureAtlasSprite sprite) {
        return sprite != null && PACK_TEXTURE.equals(sprite.contents().name());
    }

    static {
        MI_COMPONENTS = BakedQuad.MaterialInfo.class.getRecordComponents();
        Class<?>[] types = new Class<?>[MI_COMPONENTS.length];
        for (int i = 0; i < types.length; ++i) {
            types[i] = MI_COMPONENTS[i].getType();
        }
        try {
            MI_CTOR = BakedQuad.MaterialInfo.class.getDeclaredConstructor(types);
            MI_CTOR.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static BakedQuad.MaterialInfo withTransparent(BakedQuad.MaterialInfo mi, TextureAtlasSprite sprite) {
        try {
            Object[] args = new Object[MI_COMPONENTS.length];
            for (int i = 0; i < args.length; ++i) {
                Class<?> type = MI_COMPONENTS[i].getType();
                if (type == TextureAtlasSprite.class) {
                    args[i] = sprite;
                } else if (type == ChunkSectionLayer.class) {
                    args[i] = ChunkSectionLayer.TRANSLUCENT;
                } else {
                    args[i] = MI_COMPONENTS[i].getAccessor().invoke(mi);
                }
            }
            return MI_CTOR.newInstance(args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private record GlassPart(BlockStateModelPart base, List<BakedQuad>[] byDir, Material.Baked particle)
            implements BlockStateModelPart {
        @Override
        public List<BakedQuad> getQuads(Direction direction) {
            return this.byDir[direction == null ? DIRS.length : direction.ordinal()];
        }

        @Override
        public boolean useAmbientOcclusion() {
            // Pack/model on some clients still has ao:true; glass must not self-AO.
            return false;
        }

        @Override
        public Material.Baked particleMaterial() {
            return this.particle != null ? this.particle : this.base.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return this.base.materialFlags();
        }
    }

    private static final class RemapModel implements BlockStateModel {
        private final BlockStateModel base;
        private final TextureAtlasSprite transparent;
        private final Map<BlockStateModelPart, BlockStateModelPart> parts =
                Collections.synchronizedMap(new WeakHashMap<>());

        private RemapModel(BlockStateModel base, TextureAtlasSprite transparent) {
            this.base = base;
            this.transparent = transparent;
        }

        @Override
        public void collectParts(RandomSource random, List<BlockStateModelPart> out) {
            int start = out.size();
            this.base.collectParts(random, out);
            for (int i = start; i < out.size(); ++i) {
                out.set(i, this.parts.computeIfAbsent(out.get(i), this::wrapPart));
            }
        }

        @Override
        public Material.Baked particleMaterial() {
            return new Material.Baked(this.transparent, true);
        }

        @Override
        public int materialFlags() {
            return this.base.materialFlags() | BakedQuad.FLAG_TRANSLUCENT;
        }

        @SuppressWarnings("unchecked")
        private BlockStateModelPart wrapPart(BlockStateModelPart part) {
            List<BakedQuad>[] byDir = new List[DIRS.length + 1];
            boolean changed = false;
            for (int d = 0; d <= DIRS.length; ++d) {
                List<BakedQuad> src = part.getQuads(d == DIRS.length ? null : DIRS[d]);
                ArrayList<BakedQuad> dst = new ArrayList<>(src.size());
                for (BakedQuad q : src) {
                    BakedQuad r = this.remap(q);
                    changed |= r != q;
                    dst.add(r);
                }
                byDir[d] = List.copyOf(dst);
            }
            if (!changed) {
                return part;
            }
            return new GlassPart(part, byDir, this.particleMaterial());
        }

        private BakedQuad remap(BakedQuad q) {
            if (!isPackTexture(q.materialInfo().sprite())) {
                return q;
            }
            TextureAtlasSprite fromSprite = q.materialInfo().sprite();
            float fu = fromSprite.getU1() - fromSprite.getU0();
            float fv = fromSprite.getV1() - fromSprite.getV0();
            float tu = this.transparent.getU1() - this.transparent.getU0();
            float tv = this.transparent.getV1() - this.transparent.getV0();
            long[] uv = new long[4];
            for (int i = 0; i < 4; ++i) {
                long packed = q.packedUV(i);
                float u = (UVPair.unpackU(packed) - fromSprite.getU0()) / fu;
                float v = (UVPair.unpackV(packed) - fromSprite.getV0()) / fv;
                uv[i] = UVPair.pack(this.transparent.getU0() + u * tu, this.transparent.getV0() + v * tv);
            }
            BakedQuad.MaterialInfo nmi = withTransparent(q.materialInfo(), this.transparent);
            return new BakedQuad(
                    q.position0(),
                    q.position1(),
                    q.position2(),
                    q.position3(),
                    uv[0],
                    uv[1],
                    uv[2],
                    uv[3],
                    q.direction(),
                    nmi);
        }
    }
}