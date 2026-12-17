package com.letsworld.notepredict.spore;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Channel {@code letsworld:spore_campfire}. Ops 0–2 = campfire (1.2.x).
 * Ops 3–4 = typed lights (STA-81): torch/lamp; older clients ignored these.
 */
public record SporeCampfirePayload(byte op, byte lightType, int chunkX, int chunkZ, long[] positions)
        implements CustomPacketPayload {
    public static final byte SET_CHUNK = 0;
    public static final byte ADD = 1;
    public static final byte REMOVE = 2;
    public static final byte ADD_TYPED = 3;
    public static final byte REMOVE_TYPED = 4;

    public static final byte TYPE_CAMPFIRE = 0;
    public static final byte TYPE_TORCH = 1;
    public static final byte TYPE_LAMP = 2;

    public static final Identifier ID = Identifier.fromNamespaceAndPath("letsworld", "spore_campfire");
    public static final CustomPacketPayload.Type<SporeCampfirePayload> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<FriendlyByteBuf, SporeCampfirePayload> CODEC =
            StreamCodec.of(SporeCampfirePayload::write, SporeCampfirePayload::read);

    private static void write(FriendlyByteBuf buf, SporeCampfirePayload p) {
        buf.writeByte(p.op);
        switch (p.op) {
            case SET_CHUNK -> {
                buf.writeInt(p.chunkX);
                buf.writeInt(p.chunkZ);
                buf.writeVarInt(p.positions.length);
                for (long l : p.positions) {
                    buf.writeLong(l);
                }
            }
            case ADD, REMOVE -> buf.writeLong(p.positions[0]);
            case ADD_TYPED, REMOVE_TYPED -> {
                buf.writeByte(p.lightType);
                buf.writeLong(p.positions[0]);
            }
            default -> {
            }
        }
    }

    private static SporeCampfirePayload read(FriendlyByteBuf buf) {
        byte op = buf.readByte();
        switch (op) {
            case SET_CHUNK -> {
                int cx = buf.readInt();
                int cz = buf.readInt();
                int n = buf.readVarInt();
                if (n < 0 || n > 98304) {
                    throw new IllegalArgumentException("bad spore campfire count " + n);
                }
                long[] a = new long[n];
                for (int i = 0; i < n; ++i) {
                    a[i] = buf.readLong();
                }
                return new SporeCampfirePayload(op, TYPE_CAMPFIRE, cx, cz, a);
            }
            case ADD, REMOVE -> {
                return new SporeCampfirePayload(op, TYPE_CAMPFIRE, 0, 0, new long[]{buf.readLong()});
            }
            case ADD_TYPED, REMOVE_TYPED -> {
                byte type = buf.readByte();
                return new SporeCampfirePayload(op, type, 0, 0, new long[]{buf.readLong()});
            }
            default -> {
                buf.skipBytes(buf.readableBytes());
                return new SporeCampfirePayload(op, (byte) 0, 0, 0, new long[0]);
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
