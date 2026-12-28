# 源码索引

| 接入任务 | 源码入口 | 调用约定 |
|---|---|---|
| 最终属性加算与保底 | [FinalAttributes](../src/main/java/com/thelongtravail/runtime/attributes/FinalAttributes.java) | 用稳定的来源 ID 绑定属性值，同一来源重复绑定会替换旧值。属性读取返回后先加算，再取最高下限。 |
| 主题物品的内置获取方式 | [ItemAcquisitionConfig](../src/main/java/com/thelongtravail/config/ItemAcquisitionConfig.java) · [AcquisitionCondition](../src/main/java/com/thelongtravail/registry/AcquisitionCondition.java) | `enabled("immortal_bud")` 在注册和获取均开启时返回 `true`。配方可通过 `the_long_travail:acquisition` 条件的 `item` 字段传入物品路径。将条件放入配方顶层的 `neoforge:conditions` 数组。独立发放的配方可省略此条件。 |
| 苦旅状态、旅程进度 | [TravailStateApi](../src/main/java/com/thelongtravail/api/TravailStateApi.java) · [TravailJourneyApi](../src/main/java/com/thelongtravail/api/TravailJourneyApi.java) | 玩家快照读取已装备的苦旅。检查单个物品栈用 `inspectDiary`。旅程写入在服务端线程执行。返回值的 `changed()` 表示已提交变更，`accepted()` 也包含无需变更的 `NO_CHANGE`。 |
| 携带判定、外部库存 | [CarryingApi](../src/main/java/com/thelongtravail/api/CarryingApi.java) | 服务端查询返回 `PRESENT`、`ABSENT` 或 `UNKNOWN`。外部来源检测失败且没有来源确认携带时返回 `UNKNOWN`，此时保留已有保护。 |
| 饰品佩戴、前置失效 | [AccessoryEquipRules](../src/main/java/com/thelongtravail/equipment/AccessoryEquipRules.java) · [DependentAccessories](../src/main/java/com/thelongtravail/equipment/DependentAccessories.java) | `canEquipUnique` 带声明槽位时接受该槽位和通用饰品槽，省略槽位时接受任意功能槽。自定义条件先于唯一性检查。 |
| 伤害确认、诊断 | [DamageHealthLossEvent](../src/main/java/com/thelongtravail/combat/DamageHealthLossEvent.java) · [DamageTrace](../src/main/java/com/thelongtravail/diagnostics/DamageTrace.java) | 服务端伤害结算结束时，若实际扣除了普通生命值，事件的 `amount()` 返回损失量。仅消耗伤害吸收时不触发。 |
| 结构选址与分布 | [群系标签](../src/main/resources/data/the_long_travail/tags/worldgen/biome/has_structure/) · [结构集](../src/main/resources/data/the_long_travail/worldgen/structure_set/) · [结构定义](../src/main/resources/data/the_long_travail/worldgen/structure/) | 按结构 ID 找到同名文件。群系标签指定可选群系，结构集控制间距，结构定义指定起始池和高度。 |
| 拼图与地形衔接 | [模板池](../src/main/resources/data/the_long_travail/worldgen/template_pool/) · [结构模板](../src/main/resources/data/the_long_travail/structure/) · [处理器](../src/main/resources/data/the_long_travail/worldgen/processor_list/) · [柱础替换标签](../src/main/resources/data/the_long_travail/tags/block/mirage_dojo/footing_replaceable.json) | 模板池中 `location` 指向 NBT 模板，`processors` 引用放置时使用的处理器列表。 |
| 容器与考古奖励 | [箱子和木桶](../src/main/resources/data/the_long_travail/loot_table/chests/) · [考古](../src/main/resources/data/the_long_travail/loot_table/archaeology/) · [数据包覆盖与物品开关](../../../docs/structures.md) | 在模板的方块实体中用 `LootTable` 绑定战利品表 ID。 |
| 宝箱与方块追加奖励 | [数据包目录](../src/main/resources/data/the_long_travail/loot_table/additions/) · [映射规则](../src/main/java/com/thelongtravail/loot/LootAdditions.java) | 按命名空间和战利品表路径添加宝箱或方块奖励表，执行 `/reload` 生效。 |
| 考古等单次抽取 | [数据包目录](../src/main/resources/data/the_long_travail/loot_table/single_roll/) · [权重换算](../src/main/java/com/thelongtravail/loot/SingleRollLootInjector.java) | 在目标池内分配总概率，保留原候选的相对权重。详见[数据包说明](../../../docs/structures.md)。 |

## 可复用运行工具

| 接入任务 | 入口 | 调用约定 |
|---|---|---|
| 清除原版受伤冷却 | [HurtCooldown](../src/main/java/com/thelongtravail/combat/HurtCooldown.java) | 服务端调用 `clear` 立即清除受伤冷却。伤害结算中调用 `clearAfterDamage` 会延至当前伤害链结束；在链外调用则立即生效。两者均保留独立无敌状态与 `lastHurt`。 |
| 获取及清理玩家增益 | [BeneficialEffects](../src/main/java/com/thelongtravail/runtime/effects/BeneficialEffects.java) | `current` 返回当前增益效果类型的快照。`removeRandom` 随机移除一种，`removeAll` 逐项移除全部；`malice` 参数控制移除策略。 |
| 查询天气及当地降水类型 | [WeatherChecks](../src/main/java/com/thelongtravail/runtime/environment/WeatherChecks.java) | 查询当前降水天气用 `hasPrecipitationWeather`。查询已加载位置的降水类型用 `precipitationAt`，返回 `NONE`、`RAIN` 或 `SNOW`，并计入苦旅唤雨效果。 |
| 判断追加与反击的触发条件 | [DerivedDamage](../src/main/java/com/thelongtravail/combat/DerivedDamage.java) | 服务端在派生伤害前调用 `allowsTriggers(source, replay)`；通过 `matches` 按来源识别已产生的追加或反击。 |

## 1.21.1 数据接口

- 配方和配方解锁进度在顶层 `neoforge:conditions` 数组中使用 `{"type":"neoforge:item_exists","item":"example:gem"}` 检查物品注册。进度触发器的 `conditions` 仍用于判定解锁条件。
- [ItemCustomData](../src/main/java/com/thelongtravail/common/ItemCustomData.java) 读取物品自定义数据的副本，通过 `update` 将修改写回物品栈。
- [TradeCosts](../src/main/java/com/thelongtravail/common/TradeCosts.java) 使用当前注册表序列化交易，替换两项成本并还原交易对象。
