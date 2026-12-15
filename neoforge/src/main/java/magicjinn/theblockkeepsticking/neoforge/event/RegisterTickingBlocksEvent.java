package magicjinn.theblockkeepsticking.neoforge.event;

import magicjinn.theblockkeepsticking.api.InitializeTickingBlocks;
import magicjinn.theblockkeepsticking.util.TickingObject;
import net.neoforged.bus.api.Event;

/**
 * Fired during The Block Keeps Ticking init so NeoForge mods can register custom
 * {@link TickingObject}s.
 *
 * <p>
 * The event is posted while The Block Keeps Ticking is constructing, so add your
 * listener from your own mod constructor. Listeners added later (for example in
 * {@code FMLCommonSetupEvent}) are never called.
 */
public final class RegisterTickingBlocksEvent extends Event {
    private final InitializeTickingBlocks.TickingBlockRegistry registry;

    public RegisterTickingBlocksEvent(InitializeTickingBlocks.TickingBlockRegistry registry) {
        this.registry = registry;
    }

    public void register(TickingObject tickingObject) {
        registry.register(tickingObject);
    }
}
