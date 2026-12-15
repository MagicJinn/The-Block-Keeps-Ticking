package magicjinn.theblockkeepsticking.api;

import magicjinn.theblockkeepsticking.util.TickingObject;

/**
 * Entrypoint interface for mods that want to register custom TickingObjects.
 *
 * <p><b>Fabric:</b> implement this interface and register it in {@code fabric.mod.json}:
 *
 * <pre>{@code
 * "entrypoints": {
 *     "theblockkeepsticking": [
 *         "[[YOUR-MODID]].YourTickingBlocksInitializer"
 *     ]
 * }
 * }</pre>
 *
 * <p><b>NeoForge:</b> listen for
 * {@code magicjinn.theblockkeepsticking.neoforge.event.RegisterTickingBlocksEvent}
 * on {@code NeoForge.EVENT_BUS} and call {@code event.register(...)}. Add the listener from your
 * mod constructor. The event is posted while The Block Keeps Ticking is constructing, so a listener
 * added later (for example in {@code FMLCommonSetupEvent}) is never called.
 *
 * <p>Example (Fabric entrypoint class):
 *
 * <pre>{@code
 * public class YourTickingBlocksInitializer implements InitializeTickingBlocks {
 *     @Override
 *     public void registerTickingBlocks(TickingBlockRegistry registry) {
 *         registry.register(new YourCustomTickingBlock());
 *     }
 * }
 * }</pre>
 */
public interface InitializeTickingBlocks {
    /**
     * Called during mod initialization to register custom TickingObjects.
     * 
     * @param registry The registry to register TickingObjects to
     */
    void registerTickingBlocks(TickingBlockRegistry registry);

    /**
     * Registry interface for registering TickingObjects.
     */
    @FunctionalInterface
    interface TickingBlockRegistry {
        /**
         * Registers a TickingObject to be simulated when chunks are loaded.
         * 
         * @param tickingObject The TickingObject to register
         */
        void register(TickingObject tickingObject);
    }
}
