package com.letsworld.notepredict.spore;

import com.letsworld.notepredict.LetsWorldNotePredictClient;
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
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class SporeCampfireModels {
    private static final Identifier SOUL_FIRE = Identifier.withDefaultNamespace("block/soul_campfire_fire");
    private static final Identifier SOUL_LOG = Identifier.withDefaultNamespace("block/soul_campfire_log_lit");
    private static final Identifier SPORE_FIRE = Identifier.withDefaultNamespace("block/spore_campfire_fire");
    private static final Identifier SPORE_LOG = Identifier.withDefaultNamespace("block/spore_campfire_log_lit");
    private static final Identifier SPORE_FIRE_MOD =
            Identifier.fromNamespaceAndPath("letsworld_note_predict", "block/spore_campfire_fire");
    private static final Identifier SPORE_LOG_MOD =
            Identifier.fromNamespaceAndPath("letsworld_note_predict", "block/spore_campfire_log_lit");

    private static final Identifier VANILLA_TORCH = Identifier.withDefaultNamespace("block/torch");
    private static final Identifier SPORE_TORCH_MC = Identifier.withDefaultNamespace("block/spore_torch");
    private static final Identifier SPORE_TORCH_DEFAULT = Identifier.withDefaultNamespace("default/spore_torch");
    private static final Identifier SPORE_TORCH_MOD =
            Identifier.fromNamespaceAndPath("letsworld_note_predict", "block/spore_torch");
    private static final Identifier SPORE_TORCH_ORAXEN =
            Identifier.fromNamespaceAndPath("oraxen", "default/spore_torch");

    private static final Identifier VANILLA_LANTERN = Identifier.withDefaultNamespace("block/lantern");
    private static final Identifier SPORE_LANTERN_MC = Identifier.withDefaultNamespace("block/spore_lantern");
    private static final Identifier SPORE_LANTERN_BLOCK_MC = Identifier.withDefaultNamespace("block/spore_lantern_block");
    private static final Identifier SPORE_LANTERN_DEFAULT = Identifier.withDefaultNamespace("default/spore_lantern");
    private static final Identifier SPORE_LANTERN_MOD =
            Identifier.fromNamespaceAndPath("letsworld_note_predict", "block/spore_lantern");
    private static final Identifier SPORE_LANTERN_ORAXEN =
            Identifier.fromNamespaceAndPath("oraxen", "default/spore_lantern");

    private static final Direction[] DIRS = Direction.values();
    private static final Map<BlockStateModel, BlockStateModel> CAMPFIRE_MODELS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<BlockStateModel, BlockStateModel> TORCH_MODELS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<BlockStateModel, BlockStateModel> LAMP_MODELS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile boolean failed;
    private static final RecordComponent[] MI_COMPONENTS;
    private static final Constructor<BakedQuad.MaterialInfo> MI_CTOR;

    private SporeCampfireModels() {
    }

    public static BlockStateModel forPos(BlockState state, BlockPos pos, BlockStateModel model) {
        if (failed || model == null) {
            return model;
        }
        try {
            if (state.is(Blocks.SOUL_CAMPFIRE) && SporeCampfires.isSpore(pos)) {
                return CAMPFIRE_MODELS.computeIfAbsent(model, SporeRemapModel::campfire);
            }
            if ((state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH)) && SporeCampfires.isSporeTorch(pos)) {
                return TORCH_MODELS.computeIfAbsent(model, SporeRemapModel::torch);
            }
            if (state.is(Blocks.LANTERN) && SporeCampfires.isSporeLamp(pos)) {
                return LAMP_MODELS.computeIfAbsent(model, SporeRemapModel::lamp);
            }
            return model;
        } catch (LinkageError | RuntimeException e) {
            if (!failed) {
                failed = true;
                LetsWorldNotePredictClient.LOGGER.error("[spore] purple light render disabled", e);
            }
            return model;
        }
    }

    /**
     * Sprite for destroy/crack crumbs. TerrainParticle looks up by BlockState only
     * (no remap via forPos), so callers must pass the block pos and check marks here.
     */
    public static TextureAtlasSprite particleSpriteFor(BlockState state, BlockPos pos) {
        if (failed || state == null || pos == null) {
            return null;
        }
        try {
            TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
            if (state.is(Blocks.SOUL_CAMPFIRE) && SporeCampfires.isSpore(pos)) {
                TextureAtlasSprite fire = SporeRemapModel.firstValid(atlas, SPORE_FIRE, SPORE_FIRE_MOD);
                return fire != null ? fire : SporeRemapModel.firstValid(atlas, SPORE_LOG, SPORE_LOG_MOD);
            }
            if ((state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH)) && SporeCampfires.isSporeTorch(pos)) {
                return SporeRemapModel.firstValid(
                        atlas, SPORE_TORCH_MOD, SPORE_TORCH_MC, SPORE_TORCH_DEFAULT, SPORE_TORCH_ORAXEN);
            }
            if (state.is(Blocks.LANTERN) && SporeCampfires.isSporeLamp(pos)) {
                return SporeRemapModel.firstValid(
                        atlas, SPORE_LANTERN_MOD, SPORE_LANTERN_BLOCK_MC, SPORE_LANTERN_MC);
            }
            return null;
        } catch (LinkageError | RuntimeException e) {
            return null;
        }
    }

    private static BakedQuad.MaterialInfo withSprite(BakedQuad.MaterialInfo mi, TextureAtlasSprite sprite) {
        try {
            Object[] args = new Object[MI_COMPONENTS.length];
            for (int i = 0; i < args.length; ++i) {
                args[i] = MI_COMPONENTS[i].getType() == TextureAtlasSprite.class
                        ? sprite
                        : MI_COMPONENTS[i].getAccessor().invoke(mi);
            }
            return MI_CTOR.newInstance(args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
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

    private record SporePart(BlockStateModelPart base, List<BakedQuad>[] byDir, Material.Baked particle)
            implements BlockStateModelPart {
        @Override
        public List<BakedQuad> getQuads(Direction direction) {
            return this.byDir[direction == null ? DIRS.length : direction.ordinal()];
        }

        @Override
        public boolean useAmbientOcclusion() {
            return this.base.useAmbientOcclusion();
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

    private static final class SporeRemapModel implements BlockStateModel {
        private final BlockStateModel base;
        private final TextureAtlasSprite[] from;
        private final TextureAtlasSprite[] to;
        /** Destroy/crack crumbs use this instead of vanilla particle icon. */
        private final TextureAtlasSprite particleSprite;
        private final Map<BlockStateModelPart, BlockStateModelPart> parts =
                Collections.synchronizedMap(new WeakHashMap<>());

        private SporeRemapModel(
                BlockStateModel base,
                TextureAtlasSprite[] from,
                TextureAtlasSprite[] to,
                TextureAtlasSprite particleSprite) {
            this.base = base;
            this.from = from;
            this.to = to;
            this.particleSprite = particleSprite;
        }

        static BlockStateModel campfire(BlockStateModel base) {
            TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
            TextureAtlasSprite soulFire = atlas.getSprite(SOUL_FIRE);
            TextureAtlasSprite soulLog = atlas.getSprite(SOUL_LOG);
            TextureAtlasSprite sporeFire = firstValid(atlas, SPORE_FIRE, SPORE_FIRE_MOD);
            TextureAtlasSprite sporeLog = firstValid(atlas, SPORE_LOG, SPORE_LOG_MOD);
            if (sporeFire == null && sporeLog == null) {
                return base;
            }
            TextureAtlasSprite particle = sporeFire != null ? sporeFire : sporeLog;
            return new SporeRemapModel(
                    base,
                    new TextureAtlasSprite[]{soulFire, soulLog},
                    new TextureAtlasSprite[]{sporeFire, sporeLog},
                    particle);
        }

        static BlockStateModel torch(BlockStateModel base) {
            TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
            TextureAtlasSprite vanilla = atlas.getSprite(VANILLA_TORCH);
            TextureAtlasSprite spore =
                    firstValid(atlas, SPORE_TORCH_MOD, SPORE_TORCH_MC, SPORE_TORCH_DEFAULT, SPORE_TORCH_ORAXEN);
            if (spore == null) {
                return base;
            }
            return new SporeRemapModel(
                    base, new TextureAtlasSprite[]{vanilla}, new TextureAtlasSprite[]{spore}, spore);
        }

        static BlockStateModel lamp(BlockStateModel base) {
            TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
            TextureAtlasSprite vanilla = atlas.getSprite(VANILLA_LANTERN);
            // Only 16x48 block sheets — never item/default 16x16 (breaks UVs).
            TextureAtlasSprite spore = firstValid(
                    atlas,
                    SPORE_LANTERN_MOD,
                    SPORE_LANTERN_BLOCK_MC,
                    SPORE_LANTERN_MC);
            if (spore == null) {
                return base;
            }
            return new SporeRemapModel(
                    base, new TextureAtlasSprite[]{vanilla}, new TextureAtlasSprite[]{spore}, spore);
        }

        static TextureAtlasSprite firstValid(TextureAtlas atlas, Identifier... ids) {
            for (Identifier id : ids) {
                TextureAtlasSprite s = valid(atlas.getSprite(id));
                if (s != null) {
                    return s;
                }
            }
            return null;
        }

        static TextureAtlasSprite valid(TextureAtlasSprite s) {
            return s == null || s.contents().name().equals(MissingTextureAtlasSprite.getLocation()) ? null : s;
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
            if (this.particleSprite == null) {
                return this.base.particleMaterial();
            }
            Material.Baked baseMat = this.base.particleMaterial();
            boolean translucent = baseMat != null && baseMat.forceTranslucent();
            return new Material.Baked(this.particleSprite, translucent);
        }

        @Override
        public int materialFlags() {
            return this.base.materialFlags();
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
            return new SporePart(part, byDir, this.particleMaterial());
        }

        private BakedQuad remap(BakedQuad q) {
            TextureAtlasSprite fromSprite = q.materialInfo().sprite();
            TextureAtlasSprite toSprite = null;
            for (int i = 0; i < this.from.length; ++i) {
                if (fromSprite == this.from[i] && this.to[i] != null) {
                    toSprite = this.to[i];
                    break;
                }
            }
            if (toSprite == null) {
                return q;
            }
            float fu = fromSprite.getU1() - fromSprite.getU0();
            float fv = fromSprite.getV1() - fromSprite.getV0();
            float tu = toSprite.getU1() - toSprite.getU0();
            float tv = toSprite.getV1() - toSprite.getV0();
            long[] uv = new long[4];
            for (int i = 0; i < 4; ++i) {
                long p = q.packedUV(i);
                float u = (UVPair.unpackU(p) - fromSprite.getU0()) / fu;
                float v = (UVPair.unpackV(p) - fromSprite.getV0()) / fv;
                uv[i] = UVPair.pack(toSprite.getU0() + u * tu, toSprite.getV0() + v * tv);
            }
            BakedQuad.MaterialInfo nmi = SporeCampfireModels.withSprite(q.materialInfo(), toSprite);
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
