[简体中文](README.md) | [English](README.en.md)

# 精妙背包连接物品栏

> **测试阶段提醒：本模组仍在测试中，部分功能可能未生效；本模组由 AI 辅助完成。使用前建议先备份存档。**

一个 Forge 1.20.1 附属模组：让**精妙背包里的物品**像放在物品栏里一样生效，同时物品始终留在背包里。

- 模组 ID：`backpackinv`
- 版本：2.2.4
- 作者：Art-Light666
- 游戏版本：Minecraft 1.20.1 / Forge 47.x
- 必需前置：无
- 默认支持的背包：精妙背包（Sophisticated Backpacks）
- 可选：Curios（只用于识别戴在 Curios 背饰槽里的精妙背包）
- 许可证：MIT

## 怎么用

1. 把模组 jar 放进 `mods` 文件夹。
2. 把精妙背包放在物品栏或副手，背包里的东西就会像放在物品栏里一样生效。
3. 安装 Curios 时，也可以把精妙背包放进 Curios 的背饰槽（`back`），效果一样。
4. 使用山海扇魂符时，还需要安装车万女仆和绵月丰姬的山海扇附属（`tlm_silent_blade`）。

会生效的东西：

- 被动道具：药水护符、修复护符、火法师杖等，放在背包里也会继续起作用。
- 图腾：放在背包里也能在死亡时救你，用过之后从背包里扣除。
- 魂符：留在背包里也能被山海扇使用。

物品全程留在背包里，本模组不会把它们取出来。

## 游戏内添加自定义背包（快捷键）

默认只支持精妙背包。其它模组里**本身能装东西的背包/容器物品**（像背包或箱子一样有自己的储物空间），可以在游戏里加入支持列表：

1. 打开物品栏或容器界面。
2. 把鼠标移到那个背包/容器物品上。
3. 按快捷键（默认 **F8**）。
   - 成功时会提示“已添加自定义背包支持：xxx”。
   - 再按一次同一个物品可以移除。
4. 想改键：设置 → 控制 → 按键绑定 → 找到“精妙背包连接物品栏”，修改“添加/移除自定义背包支持（鼠标悬停物品时）”。

说明：

- 只接受能装东西的容器类物品。工具、武器、食物，以及需要拿在手上或装备到 Curios 饰品栏才有效果的物品不会被加入。
- 需要手持或佩戴才生效的物品，不会因为加入列表而变成背包效果。
- 列表保存在当前世界里，服务器和客户端会自动同步。
- 不同等级的背包如果是不同物品，需要分别按一次添加。

## Curios 是什么？和本模组有什么关系？

先分清三个东西：

- **精妙背包**：另一个模组（Sophisticated Backpacks）的背包物品。
- **Curios**：另一个模组，增加戒指、项链、护符、背饰等额外装备格（饰品栏）。
- **本模组**：不加背包物品，也不加 Curios 格子；只让精妙背包里的东西按“在物品栏里”来算。

本模组只在这一种情况会用到 Curios：

- 精妙背包可以放进 Curios 的 `back`（背饰）槽，把背包背在身上。
- 安装了 Curios 时，本模组也认这个背饰槽里的精妙背包，里面东西照样生效。
- 不装 Curios 不影响使用；背包放在普通物品栏或副手就行。
- 背包里的 Curios 戒指、护符等饰品仍然不生效，必须装备到 Curios 槽位。

图示：

```text
普通物品栏 / 副手
└─ 精妙背包
   ├─ 药水护符 → 生效
   ├─ 图腾     → 能救命
   └─ 魂符     → 山海扇能用

Curios 饰品栏
└─ back（背饰）槽
   └─ 精妙背包
      └─ 里面的药水护符 / 图腾 / 魂符 → 同样生效（需要安装 Curios）
```

| 东西放在哪里 | 普通物品栏 | 精妙背包里（背包在物品栏/副手） | 精妙背包里（背包在 Curios 背饰槽） |
| --- | --- | --- | --- |
| 药水护符、修复护符等被动道具 | 生效 | 生效 | 生效（装了 Curios 时） |
| 不死图腾 | 生效 | 能救命 | 能救命（装了 Curios 时） |
| 魂符（配山海扇） | 生效 | 能用 | 能用（装了 Curios 时） |
| Curios 戒指、护符等饰品 | 没戴就不生效 | 不生效 | 不生效 |
| 需要拿在手里右键使用的物品 | 拿在手上生效 | 在背包里不生效 | 不生效 |

## 支持的背包和模组

### 背包

| 背包 | 支持情况 |
| --- | --- |
| 精妙背包（Sophisticated Backpacks） | 默认支持，所有等级 |
| 精妙背包放进 Curios 背饰槽 | 安装 Curios 后支持 |
| 其它背包/容器模组 | 默认不识别。可以在游戏内用快捷键把能装东西的容器物品加入支持列表；也可以在配置里把物品 ID 前缀加入 `items.backpackItemFilters` 批量添加。当前只保证精妙背包可用 |

配置写法示例（客户端和服务端都改）：

```toml
[items]
# 前缀是“命名空间:”。如果另一个背包模组的物品 ID 是 othermod:backpack，就写 othermod:
backpackItemFilters = ["sophisticatedbackpacks:", "othermod:"]
```

开 F3+H 显示高级提示可以看到物品 ID。

### 模组

| 模组/物品 | 支持情况 |
| --- | --- |
| Apotheosis | 药水护符（`apotheosis:potion_charm`）可在背包里生效（`ys` 整合包设置允许；别的整合包若把护符设为只在 Curios 生效，放背包就不会生效） |
| ProjectE | 修复护符（`projecte:repair_talisman`）可在背包里生效 |
| Reliquary | 火法师杖（`reliquary:pyromancer_staff`）可在背包里生效 |
| CrockPot | `crockpot:gnaws_coin`（Gnaw's Favor）可在背包里生效 |
| 谜之遗产（Enigmatic Legacy） | `enigmaticlegacy:enigmatic_amulet` 可在背包里生效 |
| 原版 | 不死图腾（`minecraft:totem_of_undying`）可从背包里救命 |
| Avaritia | 无尽图腾（`avaritia:infinity_totem`）仅在 `ys` 整合包配置里额外加入；默认不包含 |
| Better Totem of Undying | 这类增强图腾效果的模组会一起生效 |
| 车万女仆 + 绵月丰姬的山海扇（`tlm_silent_blade`） | 魂符（`smart_slab_has_maid`、`smart_slab_init`、`smart_slab_empty`）可在背包里被山海扇使用；只在安装山海扇附属后生效 |
| Curios | 可选：识别戴在 Curios 背饰槽里的精妙背包；不会让背包里的饰品生效 |
| 其它模组 | 只要物品本身属于“放在物品栏里就会自动生效的被动道具”，放到精妙背包里也会生效；需要手动触发的物品仍需拿在手里 |

本模组默认只支持精妙背包。其它能装东西的容器物品可以用游戏内快捷键加入支持列表，或在配置里按 ID 前缀批量添加；山海扇魂符和 Curios 背饰槽另有专门兼容。其它只会在自己逻辑里翻物品栏的模组，默认都没有适配。

## 配置

配置文件：`config/backpackinv-common.toml`

| 配置项 | 默认值 | 作用 |
| --- | --- | --- |
| `general.enabled` | `true` | 总开关 |
| `general.tickBackpackContents` | `true` | 让背包里的被动道具生效 |
| `general.tickOnClientSide` | `true` | 客户端也一起处理；如果还遇到卡顿，可设为 `false`，少做一份客户端模拟（依赖客户端物品 tick 的视觉效果可能不同） |
| `general.totemFromBackpack` | `true` | 死亡时使用背包里的图腾 |
| `general.touhouLittleMaidFanCompat` | `true` | 让山海扇能使用背包里的魂符（需要安装山海扇附属） |
| `items.backpackItemFilters` | `["sophisticatedbackpacks:"]` | 哪些物品算背包；添加其它背包模组的 ID 前缀 |
| `items.totemItems` | `["minecraft:totem_of_undying"]` | 哪些物品能在背包里当图腾用 |

没有会把物品从背包里取出来的设置。

## 注意

- 只适用于 Forge 1.20.1（47.x）。
- 物品仍然留在背包里；本模组只是让它们像在物品栏里一样生效。
- 主动使用的物品（需要拿在手上右键的）仍需拿在手上。
- 需要装备到 Curios 槽位才生效的饰品，放进背包仍然不生效。
- 游戏内添加的自定义背包只对能装东西的容器物品有效；需要手持或佩戴才生效的物品不会因此变得可用。
- 山海扇魂符兼容按 1.2.0 版本适配；山海扇附属后续版本改动后可能失效。
- 其它背包模组默认不识别，配置前缀后也不保证一定可用。

## 构建（开发者）

需要 JDK 17。

```
gradlew build
```

生成的 jar 在 `build/libs/backpackinv-2.2.4.jar`。

本仓库的 Gradle wrapper 使用腾讯镜像地址；如有需要，可在 `gradle/wrapper/gradle-wrapper.properties` 中改回 `services.gradle.org`。

## 许可证

MIT
