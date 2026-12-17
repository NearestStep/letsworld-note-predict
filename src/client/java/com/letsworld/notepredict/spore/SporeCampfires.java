package com.letsworld.notepredict.spore;

import com.letsworld.notepredict.LetsWorldNotePredictClient;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class SporeCampfires {
    /** packed pos -> light type (campfire/torch/lamp) */
    private static final Map<Long, Byte> MARKED = new ConcurrentHashMap<>();
    /** After REMOVE: keep type briefly so destroy crumbs still resolve spore sprites. */
    private static final Map<Long, long[]> LINGER = new ConcurrentHashMap<>();
    private static final Map<Long, Long> PREDICTED = new HashMap<>();
    private static final long PREDICT_TIMEOUT_MS = 10000L;
    private static final long LINGER_MS = 750L;
    public static boolean placingSpore;
    public static byte placingType = SporeCampfirePayload.TYPE_CAMPFIRE;
    private static volatile ClientLevel level;
    public static final boolean DEBUG = Boolean.getBoolean("letsworld.spore.debug");

    private SporeCampfires() {
    }

    public static boolean isSpore(BlockPos pos) {
        return typeOf(pos) == SporeCampfirePayload.TYPE_CAMPFIRE;
    }

    public static boolean isSporeTorch(BlockPos pos) {
        return typeOf(pos) == SporeCampfirePayload.TYPE_TORCH;
    }

    public static boolean isSporeLamp(BlockPos pos) {
        return typeOf(pos) == SporeCampfirePayload.TYPE_LAMP;
    }

    public static byte typeOf(BlockPos pos) {
        ClientLevel l = level;
        if (l == null || l != Minecraft.getInstance().level) {
            return -1;
        }
        long key = pos.asLong();
        Byte t = MARKED.get(key);
        if (t != null) {
            return t;
        }
        long[] linger = LINGER.get(key);
        if (linger == null) {
            return -1;
        }
        if (System.currentTimeMillis() > linger[1]) {
            LINGER.remove(key, linger);
            return -1;
        }
        return (byte) linger[0];
    }

    public static int size() {
        return MARKED.size();
    }

    private static void syncLevel() {
        ClientLevel now = Minecraft.getInstance().level;
        if (now != level) {
            MARKED.clear();
            LINGER.clear();
            PREDICTED.clear();
            level = now;
        }
    }

    private static void unmarkWithLinger(long packed) {
        Byte was = MARKED.remove(packed);
        if (was != null) {
            LINGER.put(packed, new long[]{was, System.currentTimeMillis() + LINGER_MS});
            dirty(packed);
        }
    }

    private static void dirty(long packed) {
        ClientLevel l = level;
        if (l == null) {
            return;
        }
        l.setSectionDirtyWithNeighbors(
                SectionPos.blockToSectionCoord(BlockPos.getX(packed)),
                SectionPos.blockToSectionCoord(BlockPos.getY(packed)),
                SectionPos.blockToSectionCoord(BlockPos.getZ(packed)));
    }

    private static boolean inChunk(long packed, int cx, int cz) {
        return SectionPos.blockToSectionCoord(BlockPos.getX(packed)) == cx
                && SectionPos.blockToSectionCoord(BlockPos.getZ(packed)) == cz;
    }

    public static void handle(SporeCampfirePayload p) {
        syncLevel();
        if (DEBUG) {
            LetsWorldNotePredictClient.LOGGER.info(
                    "[spore] payload op={} type={} chunk={},{} n={} total={}",
                    p.op(), p.lightType(), p.chunkX(), p.chunkZ(), p.positions().length, MARKED.size());
        }
        switch (p.op()) {
            case SporeCampfirePayload.SET_CHUNK -> {
                MARKED.entrySet().removeIf(e -> {
                    if (e.getValue() == SporeCampfirePayload.TYPE_CAMPFIRE
                            && inChunk(e.getKey(), p.chunkX(), p.chunkZ())
                            && !PREDICTED.containsKey(e.getKey())) {
                        dirty(e.getKey());
                        return true;
                    }
                    return false;
                });
                for (long l2 : p.positions()) {
                    MARKED.put(l2, SporeCampfirePayload.TYPE_CAMPFIRE);
                    PREDICTED.remove(l2);
                    dirty(l2);
                }
            }
            case SporeCampfirePayload.ADD -> {
                PREDICTED.remove(p.positions()[0]);
                LINGER.remove(p.positions()[0]);
                mark(p.positions()[0], SporeCampfirePayload.TYPE_CAMPFIRE);
            }
            case SporeCampfirePayload.REMOVE -> {
                PREDICTED.remove(p.positions()[0]);
                unmarkWithLinger(p.positions()[0]);
            }
            case SporeCampfirePayload.ADD_TYPED -> {
                PREDICTED.remove(p.positions()[0]);
                LINGER.remove(p.positions()[0]);
                mark(p.positions()[0], p.lightType());
            }
            case SporeCampfirePayload.REMOVE_TYPED -> {
                PREDICTED.remove(p.positions()[0]);
                unmarkWithLinger(p.positions()[0]);
            }
            default -> {
            }
        }
    }

    public static void mark(long packed, byte type) {
        syncLevel();
        LINGER.remove(packed);
        Byte prev = MARKED.put(packed, type);
        if (prev == null || prev != type) {
            dirty(packed);
        }
    }

    public static void predict(long packed, byte type) {
        syncLevel();
        PREDICTED.put(packed, System.currentTimeMillis() + PREDICT_TIMEOUT_MS);
        mark(packed, type);
        if (DEBUG) {
            LetsWorldNotePredictClient.LOGGER.info("[spore] predict {} type={}", BlockPos.of(packed), type);
        }
    }

    /** @deprecated use {@link #predict(long, byte)} */
    public static void predict(long packed) {
        predict(packed, SporeCampfirePayload.TYPE_CAMPFIRE);
    }

    public static void mark(long packed) {
        mark(packed, SporeCampfirePayload.TYPE_CAMPFIRE);
    }

    public static void onBlockState(BlockPos pos, BlockState state) {
        if (MARKED.isEmpty()) {
            return;
        }
        long l = pos.asLong();
        Byte type = MARKED.get(l);
        if (type == null) {
            return;
        }
        boolean ok = switch (type) {
            case SporeCampfirePayload.TYPE_CAMPFIRE -> state.is(Blocks.SOUL_CAMPFIRE);
            case SporeCampfirePayload.TYPE_TORCH -> state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH);
            case SporeCampfirePayload.TYPE_LAMP -> state.is(Blocks.LANTERN);
            default -> false;
        };
        if (ok) {
            return;
        }
        MARKED.remove(l);
        PREDICTED.remove(l);
        dirty(l);
        if (DEBUG) {
            LetsWorldNotePredictClient.LOGGER.info("[spore] unmark {} -> {}", pos, state);
        }
    }

    public static void tick() {
        if (PREDICTED.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<Long, Long>> it = PREDICTED.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Long, Long> e = it.next();
            if (e.getValue() >= now) {
                continue;
            }
            // Drop only the prediction window; keep MARKED until REMOVE_TYPED / block change / unload.
            it.remove();
            if (DEBUG) {
                LetsWorldNotePredictClient.LOGGER.info("[spore] prediction expired (mark kept) {}", BlockPos.of(e.getKey()));
            }
        }
    }

    public static void unloadChunk(int cx, int cz) {
        if (!MARKED.isEmpty()) {
            MARKED.keySet().removeIf(l -> inChunk(l, cx, cz));
        }
        PREDICTED.keySet().removeIf(l -> inChunk(l, cx, cz));
    }

    public static void clear() {
        MARKED.clear();
        PREDICTED.clear();
        level = null;
    }
}
