# 源码构建

使用 JDK 21 和 Node.js 18 或更新版本。从 `versions/neoforge-1.21.1/` 目录运行 `./gradlew build`（Windows 使用 `.\gradlew.bat build`）。模组 JAR 位于 `build/libs/`。

Gradle 从 Maven 获取 Curios。可选联动的编译依赖与版本见 [compatibility.gradle](../gradle/compatibility.gradle)。安装模组时，客户端与服务端均需安装对应 Minecraft 版本的 NeoForge 和 Curios。开发环境可用 `runClient` 和 `runServer` 启动，工作目录分别为 `run/client` 和 `run/server`。

仅打包使用 `jar`，单独运行 Gradle 已注册的测试使用 `test`。
