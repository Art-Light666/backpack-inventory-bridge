[简体中文](README.md) | English

# 精妙背包连接物品栏

A Forge 1.20.1 addon mod that makes items inside **carried backpacks** behave more
like items in the player's inventory, while the items stay inside the backpack.

- Official name: 精妙背包连接物品栏
- Mod ID: `backpackinv`
- Author: Art-Light666
- Version: 2.1.0
- Loader: Forge 1.20.1 (47.x)
- Java: 17
- Required dependencies: none
- Default supported backpack: Sophisticated Backpacks
- Dedicated compatibility: Touhou Little Maid + Toyohime's Fan addon (`tlm_silent_blade`)
- Optional integration: Curios (only to recognize a Sophisticated Backpack worn in the Curios back slot)
- License: MIT

One-line summary: **Only Sophisticated Backpacks is recognized out of the box (including one worn in the Curios back slot). The only dedicated per-mod compatibility is Touhou Little Maid soul charms for Toyohime's Fan. Other backpacks, passive items and totems rely on configured ID prefixes, the generic `inventoryTick` mechanism, and the totem list.**

## Coverage

### Supported backpacks

| Backpack / position | Status | Details |
| --- | --- | --- |
| Sophisticated Backpacks | **Supported by default** | All tiers; recognized directly in the main inventory or offhand. In the `ys` modpack, Sophisticated Backpacks is the installed backpack mod. |
| Sophisticated Backpacks in the Curios `back` slot | Supported when Curios is installed | Sophisticated Backpacks itself provides the Curios `back` slot tag; this mod reads equipped Curios items through reflection. Curios 5.14.1 is installed in the `ys` modpack. |
| Other backpack mods | Manual configuration, not built in | Add the mod's item ID prefix to `items.backpackItemFilters`; the backpack item must also expose a usable, modifiable Forge `IItemHandler` capability. This version has no dedicated adapter for other backpack mods; a backpack mod without that capability needs extra compatibility code. |

The only built-in default prefix is `sophisticatedbackpacks:`. Example:

```toml
[items]
# A prefix is "namespace:". If another backpack mod has item id othermod:backpack, add othermod:
backpackItemFilters = ["sophisticatedbackpacks:", "othermod:"]
```

Enable advanced tooltips with F3+H to see item IDs.

### What is Curios?

Curios is **not a backpack mod and not an item**. It is a separate accessory-slot mod/API that adds extra equipment slots (rings, necklaces, charms, back, etc.) for the player. Many mods' accessories rely on it; such accessories only count as equipped when placed in the matching Curios slot, not when they are in a backpack or the normal inventory.

The only thing this mod does with Curios is:

- Sophisticated Backpacks can be worn in Curios' `back` slot.
- With Curios installed, this mod also treats a Sophisticated Backpack worn in that back slot as a carried backpack, so its contents keep working.
- Curios is optional. Without Curios, backpacks in the main inventory or offhand still work.
- This mod does not turn Curios accessories inside a backpack into equipped items; those still have to be equipped in their Curios slots.

### Mods and items covered

| Type | Mod (mod ID) | Item / configuration | Details |
| --- | --- | --- | --- |
| `inventoryTick` passive items (generic) | Apotheosis (`apotheosis`) | `apotheosis:potion_charm` (potion charm) | Any item that overrides `inventoryTick` works automatically inside a backpack. In `ys`, Apotheosis is configured with `Restrict Charms to Curios=false`, so potion charms work from the inventory/backpack. |
| Same | ProjectE (`projecte`) | `projecte:repair_talisman` (Repair Talisman) | Uses `inventoryTick`. |
| Same | Reliquary (`reliquary`) | `reliquary:pyromancer_staff` (Pyromancer's Staff) | Uses `inventoryTick`. |
| Same | CrockPot (`crockpot`) | `crockpot:gnaws_coin` (Gnaw's Favor) | Uses `inventoryTick`. |
| Same | Enigmatic Legacy (`enigmaticlegacy`) | `enigmaticlegacy:enigmatic_amulet` | Uses `inventoryTick`. |
| Same | Any mod | Any item that overrides `inventoryTick` | Not limited to the examples above and needs no per-item configuration; items that do not override the method are not in this category. |
| Backpack totems (configured) | Vanilla | `minecraft:totem_of_undying` (default) | Configured via `items.totemItems`; the totem stays in the backpack and is consumed from it after reviving the player. |
| Same | Avaritia (`avaritia`) | `avaritia:infinity_totem` (added by the `ys` config) | Not a generic default; added in the `ys` configuration. |
| Totem logic enhancement | Better Totem of Undying | No item; enhances the vanilla totem check | This mod first invokes the game's own `checkTotemDeathProtection`, so such enhancements apply as well. |
| Soul charms / Toyohime's Fan (dedicated code compatibility) | Touhou Little Maid (`touhou_little_maid`) | `touhou_little_maid:smart_slab_has_maid`, `smart_slab_init`, `smart_slab_empty` | See "Soul charms stay in the backpack and work with Toyohime's Fan" below. |
| Same | Toyohime's Fan addon (`tlm_silent_blade`) | Built against the method layout of `tlm_silent_blade` 1.2.0 | Only active when this addon is installed; otherwise the Mixin plugin skips it. |
| Optional slot integration | Curios (`curios`) + Sophisticated Backpacks | A Sophisticated Backpack worn in the Curios `back` slot | Reads equipped Curios items through reflection; used only for backpack recognition, not to activate Curios accessories themselves. |

Notes:

- The only dedicated adaptation of another mod's internal logic is the `tlm_silent_blade` soul-charm search/update logic (using `touhou_little_maid` soul-charm items). Other passives and totems use the generic mechanisms or configuration lists.
- In `ys`, Apotheosis potion charms work inside a backpack (`Restrict Charms to Curios=false`). If another modpack restricts potion charms to Curios, this mod does not treat them as equipped Curios items.
- Not covered by built-in compatibility:
  - Backpack mods other than Sophisticated Backpacks (manual prefix plus the Forge `IItemHandler` requirement);
  - Other mods that scan the player's inventory in their own event handlers (these need a dedicated compatibility hook);
  - Curios-only accessory effects being activated from inside a backpack.

## Features

### 1. Inventory tick for backpack contents

Every tick, items stored in carried backpacks receive `ItemStack#inventoryTick`,
just like items in the player's inventory.

- Runs on both client and server by default (like vanilla inventory ticking);
  can be switched to server-only.
- Only items whose class overrides `inventoryTick` are processed, so ordinary
  blocks/materials cost almost nothing.
- Durability, count and NBT changes are written back through the backpack's item
  handler. Nothing is moved out of the backpack.
- This covers items such as Apotheosis potion charms, ProjectE Repair Talisman,
  Reliquary's Pyromancer Staff, CrockPot's Gnaw's Favor, and Enigmatic Legacy's
  Enigmatic Amulet.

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

See "What is Curios?" above. In short: with Curios installed, a Sophisticated
Backpack worn in the Curios `back` slot is also recognized; Curios is not a
required dependency.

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
