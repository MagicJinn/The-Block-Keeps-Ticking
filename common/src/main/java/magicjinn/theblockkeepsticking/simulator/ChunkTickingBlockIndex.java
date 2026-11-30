package magicjinn.theblockkeepsticking.simulator;

import java.util.Arrays;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Compact per-chunk list of block positions that may need catch-up simulation.
 * Positions are packed as local X/Z (4 bits each) and absolute world Y (upper bits).
 */
public final class ChunkTickingBlockIndex {
    private static final Codec<List<Long>> PACKED_LIST_CODEC = Codec.LONG.listOf();

    public static final Codec<ChunkTickingBlockIndex> CODEC = PACKED_LIST_CODEC
            .xmap(ChunkTickingBlockIndex::fromPackedList, ChunkTickingBlockIndex::toPackedList);

    /** NeoForge attachment serialization. */
    public static final MapCodec<ChunkTickingBlockIndex> MAP_CODEC = PACKED_LIST_CODEC
            .fieldOf("positions")
            .xmap(ChunkTickingBlockIndex::fromPackedList, ChunkTickingBlockIndex::toPackedList);

    private long[] packed = new long[0];
    private int size;

    public ChunkTickingBlockIndex() {
    }

    private ChunkTickingBlockIndex(List<Long> values) {
        int n = values.size();
        packed = new long[n];
        for (int i = 0; i < n; i++)
            packed[i] = values.get(i);
        size = n;
    }

    public static ChunkTickingBlockIndex fromPackedList(List<Long> values) {
        if (values == null || values.isEmpty())
            return new ChunkTickingBlockIndex();
        return new ChunkTickingBlockIndex(values);
    }

    public List<Long> toPackedList() {
        if (size == 0)
            return List.of();
        Long[] boxed = new Long[size];
        for (int i = 0; i < size; i++)
            boxed[i] = packed[i];
        return Arrays.asList(boxed);
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public long getPacked(int index) {
        return packed[index];
    }

    public static long pack(LevelChunk chunk, BlockPos pos) {
        ChunkPos chunkPos = chunk.getPos();
        int localX = pos.getX() - chunkPos.getMinBlockX();
        int localZ = pos.getZ() - chunkPos.getMinBlockZ();
        return ((long) pos.getY() << 16) | ((long) localZ << 8) | (localX & 0xFF);
    }

    public static BlockPos unpack(LevelChunk chunk, long packed) {
        int localX = (int) (packed & 0xFF);
        int localZ = (int) ((packed >> 8) & 0xFF);
        int y = (int) (packed >> 16);
        ChunkPos chunkPos = chunk.getPos();
        return new BlockPos(chunkPos.getMinBlockX() + localX, y,
                chunkPos.getMinBlockZ() + localZ);
    }

    public boolean contains(LevelChunk chunk, BlockPos pos) {
        return containsPacked(pack(chunk, pos));
    }

    public boolean containsPacked(long value) {
        for (int i = 0; i < size; i++) {
            if (packed[i] == value)
                return true;
        }
        return false;
    }

    public void add(LevelChunk chunk, BlockPos pos) {
        addPacked(pack(chunk, pos));
    }

    public void addPacked(long value) {
        if (containsPacked(value))
            return;
        ensureCapacity(size + 1);
        packed[size++] = value;
    }

    public void remove(LevelChunk chunk, BlockPos pos) {
        removePacked(pack(chunk, pos));
    }

    public void removePacked(long value) {
        for (int i = 0; i < size; i++) {
            if (packed[i] != value)
                continue;
            int last = size - 1;
            if (i != last)
                packed[i] = packed[last];
            packed[last] = 0L;
            size--;
            return;
        }
    }

    private void ensureCapacity(int min) {
        if (packed.length >= min)
            return;
        int next = Math.max(min, packed.length == 0 ? 8 : packed.length * 2);
        packed = Arrays.copyOf(packed, next);
    }
}