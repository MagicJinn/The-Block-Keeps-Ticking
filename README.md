# The Block Keeps Ticking

[![icon](https://raw.githubusercontent.com/MagicJinn/The-Block-Keeps-Ticking/main/icon.png)](https://x.com/Sulmino_/status/1979955766074261928)

<sup>This wonderful mod icon was created by [Sulmino_ on Twitter/X](https://x.com/Sulmino_).</sup>

[![Modrinth: The Block Keeps Ticking](https://img.shields.io/badge/Modrinth-The_Block_Keeps_Ticking-00ae5d?logo=modrinth)](https://modrinth.com/mod/the-block-keeps-ticking) [![CurseForge: The Block Keeps Ticking](https://img.shields.io/badge/CurseForge-The_Block_Keeps_Ticking-f16437?logo=curseforge)](https://www.curseforge.com/minecraft/mc-mods/the-block-keeps-ticking)

## Simulate block ticking and entities in unloaded chunks

**The Block Keeps Ticking** is a complete rewrite of [Alive World](https://github.com/What42Pizza/Alive-World-Mod/forks) (which is a fork of Presence Not Required), for Fabric and NeoForge, that allows blocks and entities to continue progressing in unloaded chunks, so your farms, furnaces, and passive mobs keep growing and working even when you're far away.

### Features

* **Simulate When Away:** Simulate blocks and entities in unloaded chunks when you are away from those chunks.

* **Block Support:**
  * **Block Entities:** Furnaces, Campfires, Brewing Stands
  * **Crops & Stems:** Wheat, Carrots, Potatoes, Beetroots, Torchflowers, Pumpkins and Melons
  * **Nether Wart:** Growth progression
  * **Cocoa Beans:** Growth progression
  * **Trees:** Sapling growth
  * **Leaves:** Decay progression
  * **Growing Plants:** Kelp, Bamboo, Sugar Cane, Cactus
  * **Dried Ghast & Sniffer Eggs:** Hydration and hatching progression
  * **Budding Amethyst:** Growth progression
  * **Cauldrons:** Water and lava dripping
  * **Mud & Farmland:** Mud above dripstone converting to clay, farmland hydration
  * **Sweet Berry Bushes:** Growth progression

* **Entity Support:** Ageable mobs (growth toward adulthood), including chicken egg laying in unloaded chunks

<sup>*Note: Due to the way Sniffer Eggs and Dried Ghasts are processed, some precision is lost during simulation.</sup>

* **Time Modes:** Choose between world time (only progresses when playing) or real time (progresses even when offline).

* **Simulate After Sleeping:** Time skips (e.g. from sleeping) will simulate loaded chunks for the duration of the time skip.

* **Lazy Tax setting:** Configure a percentage reduction of simulated ticks to slow down simulation for your prefered balance level.

* **Per-Object Configuration:** Enable or disable simulation for specific blocks and entities individually.

* **Commands:** Owner/op commands to inspect or change config and manually simulate chunks or blocks (see below).
  
* **Serverside:** When installed on a server, players do not need to install the mod. Can also be installed in singleplayer worlds.

### Configuration

You can configure the following values with [YetAnotherConfigLib](https://github.com/isXander/YetAnotherConfigLib), via [ModMenu](https://github.com/TerraformersMC/ModMenu) on Fabric (native mod menu on NeoForge), by editing `config\the-block-keeps-ticking.json`, or with `/tbkt config` (see [Commands](#commands)).

* **Time Source:** Choose between "World Time" (only progresses when playing) or "Real Time" (progresses even when offline). Real Time works well with lazy tax. (Default: World Time)

* **Simulate After Sleeping:** When enabled, time skips (e.g. from sleeping) will simulate loaded chunks for the duration of the time skip. (Default: true)

* **Min Inhabited Time (ticks):** Chunks with less inhabited time than this are not simulated. Keeps exploration lag down. `6000` is 5 minutes. `0` always simulates. Range: 0–24000. (Default: 6000)

* **Lazy Tax (%):** Simulated ticks are reduced by this percentage. Increasing this value slows down simulation in unloaded chunks. Range: 0-99. (Default: 0)

* **Debug Logging:** Enables detailed logging when simulation occurs, including scan vs simulate timings, inhabited-time skips, and staggered catch-up slices. (Default: false)

* **Ticking Objects:** Individual toggles to enable or disable simulation for each supported block type and entity. All are enabled by default.

### Commands

All commands require permission level 4. Also available as `/theblockkeepsticking ...`.

* `/tbkt config`: Lists current config values and set usage
* `/tbkt config reload`: Reloads the config from disk and writes any missing defaults
* `/tbkt config set <option> <value>`: Sets a general option (`timeMode`, `lazyTaxPercent`, `simulateChunksWhenSleeping`, `minInhabitedTicks`, `debugLogging`)
* `/tbkt config set tickingObject <true|false> <name>`: Enables or disables a ticking object
* `/tbkt simulate chunk <ticks> [<chunkX> <chunkZ>]`: Simulates all ticking objects in a loaded chunk. Omit coordinates to use the executing player's chunk
* `/tbkt simulate block <ticks> [<x> <y> <z>]`: Simulates a single supported block or block entity. Omit coordinates to use the executing player's position

The chunk must be loaded for `simulate chunk`.

### ⚠️ Warning: This mod stores per-chunk data as loader attachments (Fabric chunk attachments, NeoForge data attachments). Removing it may cause harmless log spam about unknown attachment types. This is a loader limitation, not a bug in the mod.

---

### API usage

**The Block Keeps Ticking** exposes a small API so other mods can register their own ticking objects to be simulated in unloaded chunks.

#### Registering custom ticking objects

To register custom ticking objects for your mod:

1. **Create a `TickingObject` implementation** for each block, block entity, or entity you want to simulate.  
   Extend `TickingObject` and implement at least:
   * `getType()` – returns the class you want to handle (e.g. a `Block`, `BlockEntity`, or `Entity` subclass)
   * `getName()` – a unique name, only used for configuration and logging
   * `Simulate(...)` – contains the simulation logic

   **Important:** You are responsible for fully implementing your own `Simulate(...)` method. **The Block Keeps Ticking** only tells you **how many** ticks should be simulated and **when**. It does not provide default behavior or automatically advance your blocks or entities for you. To make this easier, there are helper methods available in the provided API and utility classes that you can call from inside your `Simulate(...)` implementation.

   Optionally override `getModId()` to return your mod's ID, so logs and config clearly show which mod registered the object.

2. **Expose a `TickingAccessor` (recommended)**  
   For vanilla or third‑party content, add the `TickingAccessor` interface to a mixin targeting the relevant class, and forward the simulation to your existing tick logic. For custom blocks/entities you can either:
   * implement `TickingAccessor` and delegate, or
   * implement the simulation logic directly inside your `TickingObject` (not recommended, but possible for simple blocks).

3. **Register your ticking objects with the loader-specific hook**

   **Fabric:** implement `InitializeTickingBlocks` and call `registry.register(...)`:

   ```java
   public class YourTickingBlocksInitializer implements InitializeTickingBlocks {
       @Override
       public void registerTickingBlocks(TickingBlockRegistry registry) {
           registry.register(new YourTickingBlock());
           // register more ticking objects here if needed
       }
   }
   ```

   **NeoForge:** listen for `magicjinn.theblockkeepsticking.neoforge.event.RegisterTickingBlocksEvent` on `NeoForge.EVENT_BUS` and call `event.register(...)`. Add the listener from your mod constructor: The Block Keeps Ticking fires the event while it is constructing, so a listener added later (for example in `FMLCommonSetupEvent`) will never be called.

   ```java
   @Mod("your_mod_id")
   public class YourMod {
       public YourMod() {
           NeoForge.EVENT_BUS.addListener(RegisterTickingBlocksEvent.class,
                   event -> event.register(new YourTickingBlock()));
       }
   }
   ```

4. **Add the loader entrypoint or dependency**

   **Fabric:** add the `theblockkeepsticking` entrypoint to your `fabric.mod.json` and depend on `the-block-keeps-ticking`:

   ```json
   "entrypoints": {
     "theblockkeepsticking": [
       "[[YOUR-MODID]].YourTickingBlocksInitializer"
     ]
   },
   "depends": {
     "the-block-keeps-ticking": "*"
   }
   ```

   **NeoForge:** depend on `the_block_keeps_ticking` in your `neoforge.mods.toml`. NeoForge forbids hyphens in mod IDs, so the ID intentionally differs from the Fabric one:

   ```toml
   [[dependencies.your_mod_id]]
   modId = "the_block_keeps_ticking"
   type = "required"
   versionRange = "[1.3.0,)"
   ordering = "NONE"
   side = "BOTH"
   ```

When **The Block Keeps Ticking** initializes, it discovers all `theblockkeepsticking` entrypoints on Fabric and fires `RegisterTickingBlocksEvent` on NeoForge, wiring your `TickingObject`s into the simulation system.

#### API example project

This repository includes an **API example mod** under the `api-example` folder. It demonstrates:

* How to implement a custom `TickingObject` (`TickingChestBlockEntity`) for a vanilla `ChestBlockEntity`
* How to use a mixin plus the `TickingAccessor` interface to bridge into existing tick logic
* How to hook into the `theblockkeepsticking` entrypoint (`APIExampleTickingBlocks`) and register your ticking objects

The example is a Fabric mod. On NeoForge, register your ticking objects with a `RegisterTickingBlocksEvent` listener instead (see step 3).

You can use this example as a starting point for integrating your own mod with **The Block Keeps Ticking**.
