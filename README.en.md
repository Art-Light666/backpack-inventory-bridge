[简体中文](README.md) | English

# 精妙背包连接物品栏

> **Testing-stage notice: this mod is still under testing, and some features may not work yet. This mod was developed with AI assistance. Back up your world before use.**

A Forge 1.20.1 addon mod: items inside **Sophisticated Backpacks** work as if they
were in your inventory, while they stay inside the backpack.

- Official name: 精妙背包连接物品栏
- Mod ID: `backpackinv`
- Version: 2.2.4
- Author: Art-Light666
- Game version: Minecraft 1.20.1 / Forge 47.x
- Required dependencies: none
- Default supported backpack: Sophisticated Backpacks
- Optional: Curios (only to recognize a Sophisticated Backpack worn in the Curios back slot)
- License: MIT

## How to use

1. Put the mod jar in your `mods` folder.
2. Put a Sophisticated Backpack in your inventory or offhand. Items inside it now work like items in your inventory.
3. With Curios installed, you can also wear the backpack in Curios' back slot; the effect is the same.
4. For the Toyohime's Fan soul-charm feature, also install Touhou Little Maid and the fan addon (`tlm_silent_blade`).

What works:

- Passive items: potion charms, repair talismans, Pyromancer's Staff, etc. keep working from inside the backpack.
- Totems: save you from death from inside the backpack; the totem is consumed from the backpack.
- Soul charms: can be used by Toyohime's Fan while they stay inside the backpack.

Items stay in the backpack. This mod does not take them out.

## Add custom backpacks in game (keybind)

Only Sophisticated Backpacks is supported by default. Other **container/backpack items that can store items** (they have their own inventory, like a backpack or chest) can be added in game:

1. Open your inventory or any container screen.
2. Hover the mouse over that backpack/container item.
3. Press the key (default **F8**).
   - On success you'll see "Added custom backpack support: ...".
   - Press the same key again on that item to remove it.
4. To change the key: Options → Controls → Key Binds → category "Sophisticated Backpacks Inventory Link" → "Toggle Custom Backpack Support (hover an item)".

Notes:

- Only container items that can store things are accepted. Tools, weapons, food, and items that only work while held or equipped in a Curios slot will not be added.
- Items that need to be held or equipped do not become backpack effects by being added.
- The list is saved in the current world and synced between server and client.
- Different tiers may be different items; add each one separately.

## What is Curios and how is it related?

Three separate things:

- **Sophisticated Backpacks**: the backpack items added by another mod.
- **Curios**: another mod that adds extra accessory slots (rings, necklaces, charms, a back slot, etc.).
- **This mod**: adds no backpack items and no Curios slots; it only makes items inside Sophisticated Backpacks count as if they were in your inventory.

The only connection to Curios:

- A Sophisticated Backpack can be worn in Curios' `back` slot.
- With Curios installed, this mod also recognizes a Sophisticated Backpack in that back slot, and its contents work the same way.
- Curios is optional. Backpacks in the normal inventory or offhand work without it.
- Curios accessories (rings, charms, etc.) inside a backpack still do not work. They must be equipped in their Curios slots.

Diagram:

```text
Normal inventory / offhand
└─ Sophisticated Backpack
   ├─ potion charm  -> works
   ├─ totem         -> can save you
   └─ soul charm    -> works with Toyohime's Fan

Curios accessory slots
└─ back slot
   └─ Sophisticated Backpack
      └─ potion charm / totem / soul charm inside -> also works (with Curios installed)
```

| Where the item is | Normal inventory | Inside a Sophisticated Backpack (backpack in inventory/offhand) | Inside a Sophisticated Backpack (backpack in Curios back slot) |
| --- | --- | --- | --- |
| Passive items such as potion charms and repair talismans | Works | Works | Works (with Curios) |
| Totem of Undying | Works | Can save you | Can save you (with Curios) |
| Soul charm (with Toyohime's Fan) | Works | Works | Works (with Curios) |
| Curios rings, charms, etc. | Does nothing unless equipped | Does not work | Does not work |
| Items used by right-clicking | Works while held | Does not work inside the backpack | Does not work |

## Supported backpacks and mods

### Backpacks

| Backpack | Status |
| --- | --- |
| Sophisticated Backpacks | Supported by default, all tiers |
| Sophisticated Backpack in the Curios back slot | Supported with Curios installed |
| Other backpack/container mods | Not recognized by default. You can add container items with the in-game keybind, or add their item ID prefix to `items.backpackItemFilters` to add many at once. Only Sophisticated Backpacks is guaranteed for now |

Example configuration (edit on both client and server):

```toml
[items]
# A prefix is "namespace:". If another backpack mod has item id othermod:backpack, add othermod:
backpackItemFilters = ["sophisticatedbackpacks:", "othermod:"]
```

Press F3+H to show advanced tooltips with item IDs.

### Mods

| Mod / item | Status |
| --- | --- |
| Apotheosis | Potion charms (`apotheosis:potion_charm`) work from a backpack (the `ys` modpack allows this; if another modpack restricts them to Curios, they will not work from a backpack) |
| ProjectE | Repair Talisman (`projecte:repair_talisman`) works from a backpack |
| Reliquary | Pyromancer's Staff (`reliquary:pyromancer_staff`) works from a backpack |
| CrockPot | `crockpot:gnaws_coin` (Gnaw's Favor) works from a backpack |
| Enigmatic Legacy | `enigmaticlegacy:enigmatic_amulet` works from a backpack |
| Vanilla | Totem of Undying (`minecraft:totem_of_undying`) can save you from a backpack |
| Avaritia | Infinity Totem (`avaritia:infinity_totem`) is added only by the `ys` configuration; not a default |
| Better Totem of Undying | Mods that enhance totem behavior work too |
| Touhou Little Maid + Toyohime's Fan (`tlm_silent_blade`) | Soul charms (`smart_slab_has_maid`, `smart_slab_init`, `smart_slab_empty`) can be used by the fan while staying in the backpack; only active when the fan addon is installed |
| Curios | Optional: recognizes a Sophisticated Backpack worn in the Curios back slot; does not activate accessories inside backpacks |
| Other mods | If an item normally works automatically while in your inventory (a passive item), it also works inside a Sophisticated Backpack; items that need manual use still have to be held |

Only Sophisticated Backpacks is supported by default. Other container items can be added with the in-game keybind or in batches through ID prefixes in the config; Toyohime's Fan soul charms and the Curios back slot have separate compatibility. Mods that only check your inventory in their own logic are not built in.

## Configuration

File: `config/backpackinv-common.toml`

| Key | Default | Purpose |
| --- | --- | --- |
| `general.enabled` | `true` | Master switch |
| `general.tickBackpackContents` | `true` | Make passive items work from backpacks |
| `general.tickOnClientSide` | `true` | Also process on the client; if you still have stutter, set it to `false` to skip one client-side simulation pass (client-only item tick visuals may differ) |
| `general.totemFromBackpack` | `true` | Use totems from backpacks on death |
| `general.touhouLittleMaidFanCompat` | `true` | Let Toyohime's Fan use soul charms from backpacks (requires the fan addon) |
| `items.backpackItemFilters` | `["sophisticatedbackpacks:"]` | Which items count as backpacks; add other backpack mod ID prefixes |
| `items.totemItems` | `["minecraft:totem_of_undying"]` | Which items work as totems from backpacks |

No setting moves items out of backpacks.

## Notes

- For Forge 1.20.1 (47.x) only.
- Items remain in the backpack; this mod only makes them work as if they were in your inventory.
- Items used manually (by right-clicking) still need to be held.
- Accessories that only work when equipped in Curios slots still do not work from a backpack.
- Custom backpacks added with the keybind work only for container items that can store things; held-only or equip-only items do not become backpack effects by being added.
- The Toyohime's Fan soul-charm compatibility is built for version 1.2.0; later versions of the fan addon may need an update.
- Other backpack mods are not recognized by default, and adding a prefix does not guarantee they will work.

## Build (developers)

Requires JDK 17.

```
gradlew build
```

The jar is written to `build/libs/backpackinv-2.2.4.jar`.

The Gradle wrapper in this repository uses a Tencent mirror URL. Switch
`gradle/wrapper/gradle-wrapper.properties` back to `services.gradle.org` if
preferred.

## License

MIT
