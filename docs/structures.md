# 用数据包调整结构与战利品

苦旅使用原版拼图结构。下表中的路径都相对于 `data/the_long_travail/`。放进更高优先级的数据包时，保留命名空间与相对路径。

| 要调整的内容 | Forge 1.20.1 | NeoForge 1.21.1 |
| --- | --- | --- |
| 允许生成的群系 | `tags/worldgen/biome/has_structure/<结构名>.json` | 同左 |
| 间距、分隔与盐值 | `worldgen/structure_set/<结构名>.json` | 同左 |
| 生成高度和起始池 | `worldgen/structure/<结构名>.json` | 同左 |
| 拼图池 | `worldgen/template_pool/<模板名>.json` | 同左 |
| 建筑方块与容器绑定 | `structures/<模板名>.nbt` | `structure/<模板名>.nbt` |
| 蜃气道场柱础处理器 | `worldgen/processor_list/mirage_dojo/footings.json` | 同左 |
| 柱础可替换的方块 | `tags/blocks/mirage_dojo/footing_replaceable.json` | `tags/block/mirage_dojo/footing_replaceable.json` |
| 战利品 | `loot_tables/<类别>/<表名>.json` | `loot_table/<类别>/<表名>.json` |

## 结构 ID 与生成参数

| 结构 | 结构 ID | `spacing` | `separation` |
| --- | --- | ---: | ---: |
| 仙瑶树 | `the_long_travail:celestial_jade_tree` | 48 | 20 |
| 蜃气道场 | `the_long_travail:mirage_dojo` | 64 | 36 |

## 从结构找到模板

- 仙瑶树使用与结构同名的单个模板，生成高度跟随地表。
- 蜃气道场的 15 份模板与对应的池共用 `mirage_dojo/<列>_<行>`，列号为 0 至 4，行号为 0 至 2。起始池为 `mirage_dojo/2_1`，锚点为 `the_long_travail:mirage_dojo/anchor`，高度为 Y=63。更换模板时保留拼图连接点和柱础处理器使用的标记方块。调整海平面的整合包可一并修改起始高度。

只想增加生成群系时，向群系标签的 `values` 追加群系 ID，省略 `replace` 或设为 `false`。调整频率时复制完整结构集，保持 `spacing` 大于 `separation`，两者单位都是区块。重启世界后在新区域检查生成结果。

## 从奖励位置找到战利品表

| 位置 | 战利品表 ID |
| --- | --- |
| 仙瑶树供台木桶 · 古代供物 | `the_long_travail:chests/ancient_offerings` |
| 蜃气道场祭祀室箱子（模板 `1_1`） · 沉海供物 | `the_long_travail:chests/tidal_offerings` |
| 蜃气道场奉纳殿木桶（模板 `0_1`） | `minecraft:chests/buried_treasure` |
| 蜃气道场的可疑沙子和可疑沙砾（模板 `3_0`、`3_1`、`3_2` 各两处） · 沉海遗物 | `the_long_travail:archaeology/mirage_dojo` |

修改沉海供物时，在对应版本的战利品目录中覆盖 `chests/tidal_offerings.json`。执行 `/reload` 后，尚未生成物品的箱子会使用新的表。覆盖埋藏的宝藏会影响所有引用原版表的位置。若只想改奉纳殿木桶，需在对应模板中改绑独立战利品表。

两版战利品表 ID 相同。`minecraft:enchant_randomly` 的候选附魔列表字段在 1.20.1 为 `enchantments`，在 1.21.1 为 `options`。

## 受物品开关控制的奖励

蜃气道场的 `eki`、`tokaido`、`perfect_fluid` 分别通过单物品标签 `the_long_travail:acquisition/<物品名>` 引用。标签文件在 1.20.1 的 `tags/items/acquisition/` 与 1.21.1 的 `tags/item/acquisition/`。标签中使用 `required: false`，战利品条目使用 `expand: false`，避免物品未注册时整张表解析失败。

要让覆盖后的表继续遵守 `item-acquisition.toml`，在原表中保留下列具名池，将单物品标签放在池的 `entries` 数组中。

| 战利品表 | 池名 | 标签末段 |
| --- | --- | --- |
| 沉海供物 | `the_long_travail:tidal_offerings/relics` | `eki`、`tokaido` |
| 沉海遗物 | `the_long_travail:mirage_dojo/relics` | `perfect_fluid` |

关闭相应物品后，原权重留空，其他内置奖励概率不变。直接以 `minecraft:item` 指定的物品由数据包作者控制，需确保该物品已注册。
