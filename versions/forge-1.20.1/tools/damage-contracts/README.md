# 伤害链维护工具

从 `versions/forge-1.20.1/` 运行以下命令。

```powershell
node tools/damage-contracts/check.mjs
node --test tools/damage-contracts/check.test.mjs
```

`catalog.json` 记录效果阶段、金额、归属、保护、源码与可能后继；`entryOwners` 分类显式伤害、生命写入及死亡入口文件。共享入口用数组列出各项职责，每个效果都须在 `sources` 中引用该文件。调用 `hurtPreservingCooldown`、`tryPlayerKill` 或 `roseHit` 的业务入口也要登记。入口移除后同步清理登记，各效果的来源与后继关系见 [catalog.json](catalog.json) 的 `effects`。

检查器验证目录引用与入口分类，并比较 `baseline.json`：覆盖全部生产 Java、伤害类型/标签和 Mixin 注册文件，统一 CRLF/LF 后计算 SHA-256。任一文件新增、删除或变化均要求复查，所以修改非战斗 Java 也会报告。入口扫描按文本匹配调用，源码指纹还覆盖辅助类和回调的变化。

退出码 0 表示目录和源码基线一致；1 表示目录错误或有变更需要复查。运行时行为与递归约束由对应 Forge 场景检查。

## 更新约定

1. 按新增、删除和修改查看报告中的差异，核对结算阶段、数值、来源身份和后继关系。
2. 有行为变化时同步目录中的后继关系与相关 Forge 回归测试；无伤害影响时确认调用关系未改变。
3. 生成候选：`node tools/damage-contracts/check.mjs --candidate`。目录校验通过后，该命令写入 `build/damage-contracts/candidate.json`，保留原基线。存在指纹差异时返回 1。目录错误也会返回 1，此时不会生成或刷新候选。
4. 完成复查后，用候选内容更新 `tools/damage-contracts/baseline.json`，再次运行检查与工具自身测试。基线与行为变更一起审阅。

目录中的 `successors` 表示带条件的效果资格关系；递归判定同时核对同步作用域与跨刻续接规则，重点包括 `SUN_CHAIN`、`InsightRetaliation.CHAIN`、Replay Frame、特殊来源早退顺序及各队列清理。

吸收回滚测试须在隔离服务端加载测试类后调用 `travail.rollback.AbsorptionRollbackTest.run(server)`。测试在完成回调中主动抛出异常以触发回滚，覆盖吸收减少、清零、回升、增加、无归属和成功保留等情况。Gradle 编译测试类不会自动执行此服务端场景。

运行时添加 JVM 参数 `-Dthelongtravail.damageTrace=true`，通过 `TLT_DAMAGE` 日志查看调用链。
