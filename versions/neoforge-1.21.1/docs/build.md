# 源码构建

使用 JDK 21 和 Node.js 18 或更新版本。从 `versions/neoforge-1.21.1/` 目录运行 `./gradlew jar`（Windows 使用 `.\gradlew.bat jar`）。模组 JAR 位于 `build/libs/`。

Gradle 从 Maven 获取 Curios。可选联动的编译依赖与版本见 [compatibility.gradle](../gradle/compatibility.gradle)，这些依赖只参与编译。安装模组时，客户端与服务端均需安装对应 Minecraft 版本的 NeoForge 和 Curios。开发环境可用 `runClient` 和 `runServer` 启动，工作目录分别为 `run/client` 和 `run/server`。

运行 `.\gradlew.bat build` 会同时生成模组 JAR，并执行能力开关、配置布局与恢复、联动预设、可选模组接口及语言检查。单独运行测试可使用 `.\gradlew.bat test`。
