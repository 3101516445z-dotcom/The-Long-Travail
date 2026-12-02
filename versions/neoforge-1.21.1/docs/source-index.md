# 源码索引

| 查找内容 | 源码入口 | 调用约定 |
|---|---|---|
| 模组初始化、物品注册 | [TheLongTravail](../src/main/java/com/thelongtravail/TheLongTravail.java) · [ModRegistry](../src/main/java/com/thelongtravail/registry/ModRegistry.java) | 主题物品按注册配置启用。 |
| 苦旅状态、旅程进度 | [TravailStateApi](../src/main/java/com/thelongtravail/api/TravailStateApi.java) · [TravailJourneyApi](../src/main/java/com/thelongtravail/api/TravailJourneyApi.java) | 玩家快照读取已装备的苦旅。检查单个物品栈用 `inspectDiary`。旅程写入在服务端线程执行。 |
| 携带判定、外部库存 | [CarryingApi](../src/main/java/com/thelongtravail/api/CarryingApi.java) | 服务端查询返回 `PRESENT`、`ABSENT` 或 `UNKNOWN`。外部来源检测失败且没有来源确认携带时返回 `UNKNOWN`，此时保留已有保护。 |
| 饰品佩戴、前置失效 | [AccessoryEquipRules](../src/main/java/com/thelongtravail/equipment/AccessoryEquipRules.java) · [DependentAccessories](../src/main/java/com/thelongtravail/equipment/DependentAccessories.java) | `canEquipUnique` 带声明槽位时接受该槽位和通用饰品槽，省略槽位时接受任意功能槽。自定义条件先于唯一性检查。 |
| 伤害确认、诊断 | [DamageHealthLossEvent](../src/main/java/com/thelongtravail/combat/DamageHealthLossEvent.java) · [DamageTrace](../src/main/java/com/thelongtravail/diagnostics/DamageTrace.java) | 服务端实际扣除普通生命值时触发事件。仅消耗伤害吸收时不触发。 |
| 网络消息注册、旧配置键迁移 | [TravailNetwork](../src/main/java/com/thelongtravail/network/TravailNetwork.java) · [ConfigUpgrade](../src/main/java/com/thelongtravail/migration/config/ConfigUpgrade.java) | |
| 战利品表配置 | [UnifiedLootConfig](../src/main/java/com/thelongtravail/loot/UnifiedLootConfig.java) | |
| 条件提示、拾遗与翻译 | [CarryingConditions](../src/main/java/com/thelongtravail/client/CarryingConditions.java) · [CatalogEntries](../src/main/java/com/thelongtravail/client/catalog/CatalogEntries.java) · [语言源](../src/main/lang/README.md) | 物品悬浮通过 `ItemSummary.append` 生成简述；拾遗由 `CatalogEntries` 登记正文构建器。五种语言按分组生成。 |

## 可复用运行工具

| 接入任务 | 入口 | 调用约定 |
|---|---|---|
| 清除原版受伤冷却 | [HurtCooldown](../src/main/java/com/thelongtravail/combat/HurtCooldown.java) | 服务端调用clear立即清零；clearAfterDamage在当前TLT伤害链退出时清零，链外立即执行。独立无敌状态与lastHurt保持原值。 |
| 获取及清理玩家增益 | [BeneficialEffects](../src/main/java/com/thelongtravail/runtime/effects/BeneficialEffects.java) | current返回当前BENEFICIAL效果类型快照；removeRandom/removeAll接受ServerPlayer和malice参数，分别随机移除一个或逐项移除全部。malice选择普通或强制移除策略。 |
| 查询天气及当地降水类型 | [WeatherChecks](../src/main/java/com/thelongtravail/runtime/environment/WeatherChecks.java) | isClear/isRaining/isThundering读取世界天气标记；hasPrecipitationWeather判断降雨或雷暴。precipitationAt按已加载位置查询NONE/RAIN/SNOW，包含TLT唤雨覆盖；该类型与当前是否正在降水分别查询。 |

## 1.21.1 数据接口

- [ItemCustomData](../src/main/java/com/thelongtravail/common/ItemCustomData.java) 读取物品自定义数据的副本，通过 `update` 将修改写回物品栈。
- [TradeCosts](../src/main/java/com/thelongtravail/common/TradeCosts.java) 使用当前注册表序列化交易，替换两项成本并还原交易对象。
