[简体中文](README.md) | [English](README.en.md)

# 精妙背包连接物品栏

一个 Forge 1.20.1 附属模组：让**随身背包里的物品**像放在玩家物品栏里一样生效，同时物品始终留在背包里。

- 模组名称：精妙背包连接物品栏
- 模组 ID：`backpackinv`
- 作者：Art-Light666
- 版本：2.1.0
- 加载器：Forge 1.20.1（47.x）
- Java：17
- 必需前置：无
- 默认支持的背包：Sophisticated Backpacks（精妙背包）
- 专用兼容：Touhou Little Maid（车万女仆）+ 绵月丰姬的山海扇附属（`tlm_silent_blade`）
- 可选集成：Curios（只用于识别戴在 Curios 背饰槽里的精妙背包）
- 许可证：MIT

一句话版：**默认只识别精妙背包（包括 Curios 背饰槽里的）；专用适配只有车万女仆山海扇的魂符；其它背包、被动道具和图腾分别靠配置前缀、`inventoryTick` 通用机制和图腾列表处理。**

## 支持范围

### 支持哪些背包

| 背包/位置 | 状态 | 说明 |
| --- | --- | --- |
| Sophisticated Backpacks（精妙背包） | **默认支持** | 所有等级；放在主物品栏或副手时直接识别。在 `ys` 整合包中实际安装的背包模组是精妙背包。 |
| 精妙背包放在 Curios `back` 槽 | 安装 Curios 后支持 | 精妙背包本身提供 Curios 的 `back` 槽标签；本模组通过反射读取 Curios 已装备的物品。`ys` 整合包已安装 Curios 5.14.1。 |
| 其它背包模组 | 需手动配置，非默认支持 | 把其物品 ID 前缀加入 `items.backpackItemFilters`，且它的背包物品必须暴露可用、可修改的 Forge `IItemHandler`。当前版本没有内置其它背包模组的专用适配；不提供该能力的背包模组需要另写兼容代码。 |

当前内置默认前缀只有 `sophisticatedbackpacks:`。配置示例：

```toml
[items]
# 前缀是“命名空间:”。若另一个背包模组的物品 ID 是 othermod:backpack，就写 othermod:
backpackItemFilters = ["sophisticatedbackpacks:", "othermod:"]
```

开 F3+H 显示高级提示可以看到物品 ID。

### Curios 是什么？

Curios **不是背包模组，也不是物品**。它是一个独立的“饰品栏”模组/API，为玩家增加戒指、项链、护符、背饰等额外装备槽。很多模组的饰品靠它生效；这些饰品**只有放进对应的 Curios 槽位才算佩戴**，放在背包里不算。

本模组与 Curios 有关的只有这一件事：

- 精妙背包可以放进 Curios 的 `back`（背饰）槽。
- 安装 Curios 后，本模组也会把这种**戴在背饰槽里的精妙背包**当作随身背包来处理，让里面的物品继续生效。
- Curios 是可选依赖。没有 Curios 时，放在主物品栏或副手的背包照常生效。
- 本模组不会把背包里的 Curios 饰品变成“已佩戴”；这类饰品仍需装备到 Curios 槽位。

### 已适配 / 已覆盖的模组与物品

| 类型 | 模组（模组 ID） | 物品/配置 | 说明 |
| --- | --- | --- | --- |
| `inventoryTick` 被动道具（通用） | Apotheosis（`apotheosis`） | `apotheosis:potion_charm`（药水护符） | 任意重写了 `inventoryTick` 的物品都会在背包内自动生效。`ys` 里 Apotheosis 配置为 `Restrict Charms to Curios=false`，所以药水护符可在背包内生效。 |
| 同上 | ProjectE（`projecte`） | `projecte:repair_talisman`（修复护符） | 走 `inventoryTick`。 |
| 同上 | Reliquary（`reliquary`） | `reliquary:pyromancer_staff`（火法师杖） | 走 `inventoryTick`。 |
| 同上 | CrockPot（`crockpot`） | `crockpot:gnaws_coin`（Gnaw's Favor） | 走 `inventoryTick`。 |
| 同上 | 谜之遗产（`enigmaticlegacy`） | `enigmaticlegacy:enigmatic_amulet` | 走 `inventoryTick`。 |
| 同上 | 任意模组 | 任意重写 `inventoryTick` 的物品 | 不限于上面的例子，无需逐个配置；没有重写该方法的物品不在这一类。 |
| 背包图腾（配置机制） | 原版 | `minecraft:totem_of_undying`（默认） | 通过 `items.totemItems` 配置；图腾仍留在背包，复活后从背包扣除。 |
| 同上 | Avaritia（`avaritia`） | `avaritia:infinity_totem`（`ys` 配置额外加入） | 不是通用默认值；`ys` 配置里已加入。 |
| 图腾逻辑增强 | Better Totem of Undying | 不提供物品，只增强原版图腾检测 | 本模组会先调用游戏自身的 `checkTotemDeathProtection`，所以这类增强会一起生效。 |
| 魂符 / 山海扇（专用代码适配） | 车万女仆（`touhou_little_maid`） | `touhou_little_maid:smart_slab_has_maid`、`smart_slab_init`、`smart_slab_empty` | 见下面“魂符留在背包里，配合山海扇使用”。 |
| 同上 | 绵月丰姬的山海扇附属（`tlm_silent_blade`） | 按 `tlm_silent_blade` 1.2.0 的方法结构适配 | 只有安装这个附属时才启用，没装时 Mixin 插件自动跳过。 |
| 可选槽位集成 | Curios（`curios`）+ 精妙背包 | 戴在 Curios `back` 槽里的精妙背包 | 通过反射读取 Curios 已装备物品；只用于背包识别，不激活 Curios 饰品本身。 |

补充：

- 针对单个模组内部逻辑写的专用适配只有 `tlm_silent_blade` 的山海扇魂符查找/更新逻辑（配合 `touhou_little_maid` 的魂符物品）。其它被动道具和图腾走通用机制或配置列表。
- Apotheosis 药水护符在 `ys` 中可放背包生效；如果别的整合包把药水护符设为“仅 Curios 生效”，本模组不会把它当成已佩戴的 Curios 饰品。
- 明确未内置覆盖：
  - 除精妙背包以外的背包模组（需手动前缀并满足 Forge `IItemHandler` 条件）；
  - 其它在自身事件处理器里直接扫描玩家物品栏的模组（需要专门的兼容钩子）；
  - 只有佩戴在 Curios 槽位才生效的饰品从背包内生效。

## 功能

### 1. 背包内物品模拟物品栏 tick

每个 tick，随身背包里的物品都会收到 `ItemStack#inventoryTick` 调用，和放在玩家物品栏时一样。

- 默认客户端和服务端都会执行（与原版物品栏的行为一致），可在配置中改为仅服务端执行。
- 只处理真正重写了 `inventoryTick` 的物品，普通方块和材料几乎没有开销。
- 耐久、数量和 NBT 的变化会通过背包的物品处理器写回，物品不会被取出背包。
- 覆盖 Apotheosis 药水护符、ProjectE 修复护符、Reliquary 火法师杖、CrockPot 的 Gnaw's Favor（`crockpot:gnaws_coin`）、谜之遗产的 Enigmatic Amulet 等物品。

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

见上面“Curios 是什么？”。简单说：安装 Curios 后，戴在 Curios `back` 槽里的精妙背包也会被识别；Curios 不是必需前置。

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
