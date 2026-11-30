package magicjinn.theblockkeepsticking.simulator;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import magicjinn.theblockkeepsticking.platform.Services;

/**
 * Keeps per-chunk ticking-block indexes in sync with the world and handles migration.
 */
public final class ChunkTickingBlockTracker {
    private ChunkTickingBlockTracker() {
    }

    public static void onBlockStateChanged(LevelChunk chunk, BlockPos pos, BlockState previous,
            BlockState current) {
        if (chunk.getLevel() == null || chunk.getLevel().isClientSide())
            return;

        boolean wasTicking = WorldSimulator.isTickingBlockState(previous);
        boolean isTicking = WorldSimulator.isTickingBlockState(current);
        if (wasTicking == isTicking)
            return;

        ChunkTickingBlockIndex index = Services.PLATFORM.getTickingBlockIndex(chunk);
        if (index == null) {
            if (!isTicking)
                return;
            index = new ChunkTickingBlockIndex();
        }

        if (isTicking)
            index.add(chunk, pos);
        else
            index.remove(chunk, pos);

        save(chunk, index);
    }

    public static ChunkTickingBlockIndex ensureIndex(LevelChunk chunk) {
        ChunkTickingBlockIndex existing = Services.PLATFORM.getTickingBlockIndex(chunk);
        if (existing != null)
            return existing;

        ChunkTickingBlockIndex built = new ChunkTickingBlockIndex();
        WorldSimulator.forEachTickingBlockScan(chunk,
                (tickingObject, state, pos) -> built.add(chunk, pos));
        save(chunk, built);
        return built;
    }

    public static void save(LevelChunk chunk, ChunkTickingBlockIndex index) {
        Services.PLATFORM.setTickingBlockIndex(chunk, index);
    }
}