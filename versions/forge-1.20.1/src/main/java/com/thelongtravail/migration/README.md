# TLT 版本兼容

本目录用于 TLT 新版本读取或迁移旧版本数据。跨模组联动位于同级的 `compat/`。

## 配置迁移

入口为 `config/ConfigUpgrade.java`，按配置生命周期调用。

| 入口 | 调用时机 | 已有规则 |
| --- | --- | --- |
| `witnessRewards` | 主题配置加载前 | 在主题文件之间迁移钓鱼奖励和通用饰品栏配置 |
| `beforeRegistration` | 各配置注册前 | 先执行 `witnessRewards`，再由 `PoolMigration` 将名单和对应预设记录分入 `pools/`。备份涉及的主题文件，先写目标再清理来源。最后将逐日抢夺增伤迁往无常。目标已有值优先，记录逐项补缺，可重复执行。 |
| `beforeValidation` | 按现行配置规范校验前 | 迁移旧预设分组，换算环境峰值，迁移伊卡洛斯、逐日、第六天魔王与火把花配置 |

`config/storage/` 负责读写、校验与异常配置归档。`PoolMigration` 在写入前将涉及的主题文件原样保存到 `before-pool-split-*` 目录。战利品表的旧自定义条目由整合包作者按[数据包格式](../../../../../../../../docs/structures.md)迁移。

拆分时，繁茂、归墟的旧结构名单仅在与旧默认值逐项同序相同时采用现行默认值，分别加入仙瑶树、蜃气道场。自定义名单、已拆分的名单和已有旅程保持不变。

## 其他已有兼容读取

旧旅程 NBT 格式由 `journey/JourneyState.java` 识别，旧群系名称由 `journey/RequirementNames.java` 解析，旧见证账本由 `underworld/UnderworldLedger.java` 读取。这些逻辑在读取对应数据时执行。

火焰相关配置由 `migrateFireSettings` 在校验前处理。伊卡洛斯的创造与旁观开关、逐日和第六天魔王的增伤使用 `renameKey` 继承，新旧键并存时优先读取新键。火把花原有点燃秒数向下取整。旧伊卡洛斯点燃时长与火把花减伤不参与换算，缺少新值时由规范填入 4 秒和 6 秒。
