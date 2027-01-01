[简体中文](README.md) | English

# Backpack Inventory Bridge

A Forge 1.20.1 addon mod that makes items inside **carried backpacks** behave more
like items in the player's inventory, while the items stay inside the backpack.

- Mod ID: `backpackinv`
- Loader: Forge 1.20.1 (47.x)
- Required dependencies: none
- Optional compatibility: Curios, Sophisticated Backpacks, Touhou Little Maid +
  Toyohime's Fan addon (`tlm_silent_blade`)

## What it does

### 1. Inventory tick for backpack contents

Every tick, items stored in carried backpacks receive `ItemStack#inventoryTick`,
just like items in the player's inventory.

- Runs on both client and server by default (like vanilla inventory ticking);
  can be switched to server-only.
- Only items whose class overrides `inventoryTick` are processed, so ordinary
  blocks/materials cost almost nothing.
- Durability, count and NBT changes are written back through the backpack's item
  handler. Nothing is moved out of the backpack.
- This covers inventory-tick passives such as Apotheosis potion charms, ProjectE
  Repair Talisman, Reliquary Pyromancer Staff, CrockPot Gnaw's Coin, Enigmatic
  Legacy's Enigmatic Amulet, and similar items.

### 2. Totems work from a backpack

If the player would die and no inventory/Curios totem was used, the mod looks in
carried backpacks for a configured totem.

- One copy is temporarily put in the player's main hand and the game's own
  `checkTotemDeathProtection` is invoked, so mods that modify vanilla totem logic
  (for example Better Totem of Undying) apply their own enhanced effects. The
  previous main-hand item is restored immediately afterwards.
- The totem is then consumed from the backpack (damageable totems lose 1
  durability, other totems are consumed).
- If the game does not recognise the configured item, vanilla totem effects are
  applied as a fallback.
- Default totem list: `minecraft:totem_of_undying`; configurable via
  `items.totemItems`. The `ys` config also lists `avaritia:infinity_totem`.

### 3. Soul charms stay in the backpack and work with Toyohime's Fan

For the Touhou Little Maid fan addon `tlm_silent_blade` (Toyohime's Fan of
Mountains & Seas / 绵月丰姬的山海扇), soul charms (smart slabs) now work while
they remain inside a carried backpack.

- The fan addon normally scans only the player's own inventory for soul charms.
  This mod adds a small compatibility layer (Mixin based) that extends the fan's
  charm search with backpack-backed "charm slots".
- Reads and writes go through the backpack's item handler via a shadow Inventory
  view. When a maid is released, the soul charm's updated state is written back
  into the same backpack slot. When a maid is recalled, the resulting soul charm
  is placed into an empty soul charm slot inside the backpack.
- Soul charms are never moved to the player's inventory.
- Works for both filled (`smart_slab_has_maid` / `smart_slab_init`) and empty
  (`smart_slab_empty`) soul charms.
- The compatibility layer is applied only when the `tlm_silent_blade` mod is
  installed; the mixin config has a plugin that gates it on that mod.
- Toggle: `general.touhouLittleMaidFanCompat` (default `true`, requires restart).
- Built against the method layout of `tlm_silent_blade` 1.2.0. If the addon
  changes its internals, the injections use `require = 0` and degrade without
  crashing; an update to this mod may then be needed.

### 4. Backpacks in Curios slots

Backpacks worn in Curios slots are included when the equipped Curios inventory is
available. Curios is accessed through reflection, so it is not a build dependency.

## Supported backpacks

A carried item is treated as a backpack when:

1. its registry id starts with one of `items.backpackItemFilters` (default
   `sophisticatedbackpacks:`), and
2. its ItemStack exposes a Forge `IItemHandler` capability that is modifiable.

Add other backpack mod prefixes to `items.backpackItemFilters` to include them.
No code changes are needed for any backpack whose ItemStack exposes a Forge
`IItemHandler` capable inventory.

## Configuration

`config/backpackinv-common.toml`

| Key | Default | Description |
| --- | --- | --- |
| `general.enabled` | `true` | Master switch |
| `general.tickBackpackContents` | `true` | Simulate `inventoryTick` for backpack contents |
| `general.tickOnClientSide` | `true` | Also tick on the client, like vanilla |
| `general.totemFromBackpack` | `true` | Use totems from backpacks on death |
| `general.touhouLittleMaidFanCompat` | `true` | In-place soul-charm compatibility for Toyohime's Fan (when `tlm_silent_blade` is installed) |
| `items.backpackItemFilters` | `["sophisticatedbackpacks:"]` | Backpack registry id prefixes |
| `items.totemItems` | `["minecraft:totem_of_undying"]` | Items that act as backpack totems |

No setting moves items out of backpacks.

## Compatibility notes

- Inventory effects implemented through `Item#inventoryTick` and death totems
  work generically from backpacks.
- Mods that scan the player's inventory in their own event handlers need a
  dedicated compatibility hook. The Toyohime's Fan soul-charm support is such a
  hook; it is implemented inside this mod and does not modify or repackage the
  original mod jar.
- Items that only work when equipped in Curios slots are not activated from
  backpacks.
- Active-use items still need to be held in hand. The fan compatibility above
  only makes the fan's soul-charm search see backpack contents.
- The simulated tick uses slot id `0` and `selected = false`; a few items that
  depend on the real slot/selection index may behave slightly differently.
- Built for Forge 1.20.1 (47.x). Some vanilla methods are invoked by their
  runtime (SRG) names via reflection, with official-name fallbacks for dev runs.

## Build

Requires JDK 17.

```
gradlew build
```

The jar is written to `build/libs/backpackinv-2.1.0.jar`.

The Gradle wrapper in this repository uses a Tencent mirror URL. Switch
`gradle/wrapper/gradle-wrapper.properties` back to `services.gradle.org` if
preferred.

## License

MIT
