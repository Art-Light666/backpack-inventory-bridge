[简体中文](README.md) | [English](README.en.md)

# Backpack Inventory Bridge（背包物品栏桥接）

一个 Forge 1.20.1 附属模组：让**随身背包里的物品**像放在玩家物品栏里一样生效，同时物品始终留在背包里。

- 模组 ID：`backpackinv`
- 版本：2.1.0
- 加载器：Forge 1.20.1（47.x）
- 所需前置：无
- 可选兼容：Curios、Sophisticated Backpacks（精妙背包）、Touhou Little Maid（车万女仆）+ 绵月丰姬的山海扇附属（`tlm_silent_blade`）
- 许可证：MIT

## 功能

### 1. 背包内物品模拟物品栏 tick

每个 tick，随身背包里的物品都会收到 `ItemStack#inventoryTick` 调用，和放在玩家物品栏时一样。

- 默认客户端和服务端都会执行（与原版物品栏的行为一致），可在配置中改为仅服务端执行。
- 只处理真正重写了 `inventoryTick` 的物品，普通方块和材料几乎没有开销。
- 耐久、数量和 NBT 的变化会通过背包的物品处理器写回，物品不会被取出背包。
- 覆盖 Apotheosis 药水护符、ProjectE 修复护符、Reliquary 火法师杖、CrockPot 的 Gnaw's Coin、谜之遗产的 Enigmatic Amulet 等物品。

### 2. 背包里的图腾

当玩家即将死亡，且物品栏/Curios 里的图腾都没有触发时，模组会去随身背包里寻找配置好的图腾。

- 先把一个图腾副本临时放到主手，调用游戏自身的 `checkTotemDeathProtection`，这样修改了原版图腾逻辑的模组（例如 Better Totem of Undying）可以照常应用增强效果；调用后立刻还原之前的主手物品。
- 然后从背包里扣除这枚图腾（可损耗图腾失去 1 点耐久，其它图腾消耗一个）。
- 如果游戏没有识别配置的这个物品，则按原版图腾效果保底。
- 默认图腾列表：`minecraft:totem_of_undying`，可通过 `items.totemItems` 配置；`ys` 整合包配置另外包含 `avaritia:infinity_totem`。

### 3. 魂符留在背包里，配合山海扇使用

对于 Touhou Little Maid 的山海扇附属 `tlm_silent_blade`（绵月丰姬的山海扇），魂符（smart slab）现在留在随身背包里也能生效。

- 山海扇附属原本只扫描玩家自己的物品栏。本模组加入了一个小型兼容层（基于 Mixin），为山海扇的魂符搜索扩展了“背包版魂符槽位”。
- 读写通过阴影 Inventory 视图交给背包的物品处理器：放出女仆后，魂符更新后的状态写回背包的同一个槽位；收回女仆时，生成的魂符会放入背包里的空魂符槽位。
- 魂符不会被移动到玩家物品栏。
- 同时支持填有女仆的魂符（`smart_slab_has_maid` / `smart_slab_init`）和空魂符（`smart_slab_empty`）。
- 只有在安装 `tlm_silent_blade` 时才会启用兼容层；Mixin 配置带有一个插件，根据该模组是否加载来生效。
- 开关：`general.touhouLittleMaidFanCompat`（默认 `true`，需要重启）。
- 按 `tlm_silent_blade` 1.2.0 的方法结构编写。如果附属以后改动内部实现，注入使用 `require = 0`，会安静降级，不会导致崩溃；届时可能需要更新本模组。

### 4. Curios 槽位里的背包

通过反射读取 Curios 已装备物品栏，把戴在 Curios 槽位里的背包也纳入；Curios 不是构建时的必需依赖。

## 支持的背包

满足以下两个条件时，携带的物品会被视为背包：

1. 物品的注册 ID 以 `items.backpackItemFilters` 中的某个前缀开头（默认 `sophisticatedbackpacks:`）；
2. 它的 ItemStack 暴露可修改的 Forge `IItemHandler` 能力。

把其它背包模组的 ID 前缀加入 `items.backpackItemFilters` 就能支持它们；只要该背包的 ItemStack 提供可用的 Forge `IItemHandler` 物品栏，就不需要改代码。

## 配置

配置文件：`config/backpackinv-common.toml`

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `general.enabled` | `true` | 总开关 |
| `general.tickBackpackContents` | `true` | 模拟背包内物品的 `inventoryTick` |
| `general.tickOnClientSide` | `true` | 客户端也执行 tick，与原版一致 |
| `general.totemFromBackpack` | `true` | 死亡时从背包使用图腾 |
| `general.touhouLittleMaidFanCompat` | `true` | 山海扇魂符原地兼容（安装 `tlm_silent_blade` 时生效） |
| `items.backpackItemFilters` | `["sophisticatedbackpacks:"]` | 背包注册 ID 前缀 |
| `items.totemItems` | `["minecraft:totem_of_undying"]` | 可作为背包图腾的物品 |

没有会让物品离开背包的配置项。

## 兼容性说明

- 通过 `Item#inventoryTick` 和死亡图腾实现的效果，可以通用地在背包里生效。
- 在自身事件处理器里直接扫描玩家物品栏的模组，需要专门的兼容钩子。山海扇的魂符支持就是这样一个钩子，它实现在本模组内部，不修改也不重打包原模组的 jar。
- 只有佩戴在 Curios 槽位才生效的物品，不会从背包里被激活。
- 主动使用的物品仍然需要拿在手里；上面的山海扇兼容只是让山海扇查找魂符时能看到背包里的内容。
- 模拟 tick 使用的槽位 ID 是 `0`，`selected = false`；少数依赖真实槽位或选中索引的物品可能表现略有差异。
- 适用于 Forge 1.20.1（47.x）。部分原版方法通过运行时（SRG）名称反射调用，并带有用于开发环境的官方名回退。

## 构建

需要 JDK 17。

```
gradlew build
```

构建出的 jar 位于 `build/libs/backpackinv-2.1.0.jar`。

本仓库的 Gradle wrapper 使用腾讯镜像地址；如有需要，可在 `gradle/wrapper/gradle-wrapper.properties` 中改回 `services.gradle.org`。

## 许可证

MIT
