# 用数据包调整结构与战利品

苦旅使用原版拼图结构。下表中的路径都相对于 `data/the_long_travail/`。放进更高优先级的数据包时，保留命名空间与相对路径。

| 要调整的内容 | Forge 1.20.1 | NeoForge 1.21.1 |
| --- | --- | --- |
| 允许生成的群系 | `tags/worldgen/biome/has_structure/<结构名>.json` | 同左 |
| 间距、分隔与盐值 | `worldgen/structure_set/<结构名>.json` | 同左 |
| 生成高度和起始池 | `worldgen/structure/<结构名>.json` | 同左 |
| 拼图池 | `worldgen/template_pool/<模板名>.json` | 同左 |
| 建筑方块、实体与容器绑定 | `structures/<模板名>.nbt` | `structure/<模板名>.nbt` |
| 蜃气道场柱础处理器 | `worldgen/processor_list/mirage_dojo/footings.json` | 同左 |
| 柱础可替换的方块 | `tags/blocks/mirage_dojo/footing_replaceable.json` | `tags/block/mirage_dojo/footing_replaceable.json` |
| 战利品 | `loot_tables/<类别>/<表名>.json` | `loot_table/<类别>/<表名>.json` |

## 结构 ID 与生成参数

| 结构 | 结构 ID | `spacing` | `separation` |
| --- | --- | ---: | ---: |
| 仙瑶树 | `the_long_travail:celestial_jade_tree` | 96 | 20 |
| 蜃气道场 | `the_long_travail:mirage_dojo` | 128 | 36 |

## 调整探险家地图的目标

两版都在 `data/the_long_travail/tags/worldgen/structure/explorer_maps/` 下读取结构标签。仙瑶树和蜃气道场分别使用 `celestial_jade_tree.json` 和 `mirage_dojo.json`。向 `values` 添加结构 ID 可以扩大候选范围。若要替换全部候选，请设置 `"replace": true`。

例如，用下面的内容覆盖 `celestial_jade_tree.json`，可让新生成的仙瑶树探险家地图指向蜃气道场。

```json
{
  "replace": true,
  "values": ["the_long_travail:mirage_dojo"]
}
```

执行 `/reload` 后，商人生成新报价时会使用更新后的目标。地图名称、交易价格和已有报价保持原样。用 `{"replace": true, "values": []}` 清空目标后，商人抽中该候选时不会生成这笔交易。

## 从结构找到模板

- 仙瑶树使用与结构同名的单个模板，生成高度跟随地表。狐狸位于该模板的 `entities` 列表中。
- 蜃气道场的 15 份模板与对应的池共用 `mirage_dojo/<列>_<行>`，列号为 0 至 4，行号为 0 至 2。群系标签默认引用 `#minecraft:is_ocean`，结构集采用三角分布。起始池为 `mirage_dojo/2_1`，锚点为 `the_long_travail:mirage_dojo/anchor`，高度为 Y=63。更换模板时保留拼图连接点和柱础处理器使用的标记方块。调整海平面的整合包可一并修改起始高度。

道场的猫位于 `mirage_dojo/1_1` 模板。保留实体 `Tags` 中的 `the_long_travail.mirage_dojo_cat` 可在原版随机花色后指定三花。该标记在猫首次加入世界时移除。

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

## 给原版或其他模组的宝箱与方块追加奖励

在数据包中提供独立的原版战利品表。例如，给 `goety:chests/crypt_loot` 追加一项奖励时，文件放在对应版本的路径中。

- Forge 1.20.1 使用 `data/the_long_travail/loot_tables/additions/goety/chests/crypt_loot.json`
- NeoForge 1.21.1 使用 `data/the_long_travail/loot_table/additions/goety/chests/crypt_loot.json`

以下示例有 10% 概率额外生成一件物品。其中死告天使的概率为 7.5%，剑与灯为 2.5%。

```json
{
  "type": "minecraft:chest",
  "pools": [{
    "rolls": 1,
    "entries": [
      {"type": "minecraft:item", "name": "the_long_travail:azrael", "weight": 750},
      {"type": "minecraft:item", "name": "the_long_travail:sword_and_lantern", "weight": 250},
      {"type": "minecraft:empty", "weight": 9000}
    ]
  }]
}
```

内置随机池的总权重为 10000，每 1 点代表每次抽取的 0.01%。给一件物品增加 100 点，同时从 `minecraft:empty` 减去 100 点，即可让它的概率提高 1 个百分点，其他物品不变。追加池抽到空项时不额外发放物品。必出奖励的池没有空余份额，提高某项概率时需相应减少其他项。

地下丝绒也会抽取废弃矿井和古城的追加奖励。修改这两张表时，保留 `the_long_travail:velvet_relics` 和 `the_long_travail:material_sponge` 池名，将补足 10000 的空项放在末尾。

每次加载数据包时，苦旅按 `additions/<目标命名空间>/<表路径>.json` 找到目标表，保留原池，追加一个指向上述文件的独立奖励池。目标已有名为 `the_long_travail:shared_items` 的池时跳过追加，请为自定义池使用其他名称。目标表不存在时跳过。方块追加表须声明 `"type": "minecraft:block"`，宝箱使用 `minecraft:chest`。若目标未声明类型或类型为 `minecraft:generic`，分别按 `blocks/` 和 `chests/` 路径匹配。考古、钓鱼等单次抽取表不使用此机制。

修改已有追加奖励时，使用同路径的高优先级文件覆盖整个追加表。用 `{"pools":[]}` 关闭该处追加，执行 `/reload` 生效。多个数据包提供同一路径时只使用优先级最高的一份。原先 `general.toml` 中的 `loot.tables` 自定义奖励需按目标表转换为数据包，首次升级清理旧字段时原件保存于配置目录的 `invalid/` 下。

追加表中直接指向苦旅物品的 `minecraft:item` 条目遵守物品注册和获取开关。被关闭的条目保留原权重，抽中时不发放物品。标签和外部引用表遵循各自的数据定义。

### 材料追加表迁移

旧的 `materials/` 文件不再自动注入。下表路径均相对于 `additions/minecraft/`。如有旧数据包，请复制新版对应文件，将原有自定义池的内容合并进去，保留每个池的独立判定。覆盖整份追加表会同时替换其中的饰品和材料池。

| 新文件 | 材料奖励 | 同表另有独立饰品池 |
| --- | --- | --- |
| `chests/pillager_outpost.json` | 12% 三叉戟 ×1 | 无 |
| `chests/woodland_mansion.json` | 18% 三叉戟 ×1 | 有 |
| `chests/desert_pyramid.json` | 15% 鹦鹉螺壳 ×1～2 | 有 |
| `chests/village/village_fisher.json` | 单抽，30% 鹦鹉螺壳 ×1～2、22.5% 海绵 ×1、47.5% 无材料 | 有 |
| `chests/abandoned_mineshaft.json` | 12% 海绵 ×1～2 | 有 |
| `chests/stronghold_library.json` | 1% 无垠精粹 ×1 | 有 |
| `blocks/budding_amethyst.json` | 玩家破坏时 0.5% 幽谷精粹 ×1 | 无 |

## 考古等单次抽取

要修改某一处奖励，复制对应的苦旅子表到高优先级数据包，保留相对路径并执行 `/reload`。同一路径只使用优先级最高的一份。覆盖为 `{"pools":[]}` 可停用该组奖励。以沙漠神殿考古为例，目标是 `minecraft:archaeology/desert_pyramid`。

| 平台 | 数据包内路径 |
| --- | --- |
| Forge 1.20.1 | [data/the_long_travail/loot_tables/single_roll/minecraft/archaeology/desert_pyramid.json](../versions/forge-1.20.1/src/main/resources/data/the_long_travail/loot_tables/single_roll/minecraft/archaeology/desert_pyramid.json) |
| NeoForge 1.21.1 | [data/the_long_travail/loot_table/single_roll/minecraft/archaeology/desert_pyramid.json](../versions/neoforge-1.21.1/src/main/resources/data/the_long_travail/loot_table/single_roll/minecraft/archaeology/desert_pyramid.json) |

`single_roll/<目标命名空间>/<表路径>.json` 在原池内增加一个子表候选。子表固定单池单抽，`rolls` 为 1，`bonus_rolls` 和候选的 `quality` 均为 0。使用正整数权重的 `minecraft:item` 和 `minecraft:empty`，物品须已注册。省略加载条件、候选条件和各级函数。旧数据包仍可使用一个 `minecraft:random_chance` 池条件（0 至 1，最多六位小数），它会再乘以各物品的权重占比。

空项和被关闭物品的份额回到原表，原候选按原有比例分配。以沙漠神殿考古为例，冥府精粹、堂吉诃德、逐日和空项的权重分别为 1000、1500、1500 和 6000。将精粹调至 1200、空项调至 5800 后，精粹占 12%，其余两件仍各占 15%，原表占 58%。钓鱼宝藏的概率以已抽中宝藏表为前提。

目标表必须固定单池单抽，无额外抽取、池条件及表级或池级函数。原有物品与空条目保留相对权重和条目函数。遇到多池、嵌套、条件候选、幸运值修正或权重溢出时跳过该处注入，保留目标表并记录警告。目标不存在时静默跳过。其他模组若在加载后继续修改权重，最终比例可能发生变化。

考古保护沿用 `compatibility.protectArchaeologyLoot`。开启时跳过考古结果的全局战利品修改器，表内数据包改动仍会生效。蜃气道场的沉海遗物继续使用独立考古表。

## 受物品开关控制的奖励

蜃气道场的 `eki`、`tokaido`、`perfect_fluid` 分别通过单物品标签 `the_long_travail:acquisition/<物品名>` 引用。标签文件在 1.20.1 的 `tags/items/acquisition/` 与 1.21.1 的 `tags/item/acquisition/`。标签中使用 `required: false`，战利品条目使用 `expand: false`，避免物品未注册时整张表解析失败。

要让覆盖后的表继续遵守 `item-acquisition.toml`，在原表中保留下列具名池，将单物品标签放在池的 `entries` 数组中。

| 战利品表 | 池名 | 标签末段 |
| --- | --- | --- |
| 沉海供物 | `the_long_travail:tidal_offerings/relics` | `eki`、`tokaido` |
| 沉海遗物 | `the_long_travail:mirage_dojo/relics` | `perfect_fluid` |

关闭相应物品后，原权重留空，其他内置奖励概率不变。在这些结构专属表中直接以 `minecraft:item` 指定物品时，需确保物品已注册。
