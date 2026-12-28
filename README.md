# The Long Travail / 苦旅

佩戴「苦旅」，背负六种恶意，前往旅程指定的群系与结构，将恶意逐一反转为见证。旅行日记记录你的进度，解密之石能揭开各篇章的反转条件。

可在 `config/the_long_travail/travail_abilities.toml` 中分别启用或关闭六个主题的 49 项恶意与见证能力。所有能力默认启用，旅行日记会按配置显示说明。

整合包作者可在 `config/the_long_travail/item-acquisition.toml` 中逐件关闭 36 件主题物品的内置获取方式，再通过任务或自定义配方发放。保留 `item-registration.toml` 中的物品注册，已有物品仍可正常使用。修改这两份文件后需重启。

在 `config/the_long_travail/` 中，`aspects/` 保存各主题的游戏参数，`pools/` 保存探索目标、见证奖励和增益效果。打开同目录的《配置说明.txt》可按用途查找设置。自定义宝箱、方块和考古奖励见[战利品数据包](docs/structures.md)。

在平原、向日葵平原和森林等群系中寻找「仙瑶树」。狐狸出现在供台旁。供台中央的木桶藏有「古代供物」，其中有纹样陶片，也有机会获得繁茂精粹。

各类海洋中都可能出现「蜃气道场」。露出海面的鸟居环绕着中央的神龛，悬铃旁的石阶上有一只三花猫。沿沉没的参道潜入水下，寻找祭祀室的箱子与奉纳殿的木桶。带上刷子，还能从可疑的沙子和沙砾中刷出沉海遗物。

用「施色」左键挖开普通沙子，遇到可疑的沙子或沙砾时按住右键刷扫。合成时把刷子放在工作台中央，钻石放在刷子正上方，其余七格放入荧石粉。

在创造模式的苦旅物品栏中可以找到弓「第一推动力」、法杖「主之耽延」，以及「自新世界」「海盐假日」「无常」和「帐下秘宝」。拉弓时，青白色的光连接着金色弓臂，满弓时日轮成形。手持法杖时，杖头的紫色晶体中可见星光与晨曦。

## 选择游戏版本

| Minecraft | 加载器 | 必需模组 | 安装与玩法 |
| --- | --- | --- | --- |
| 1.20.1 | Forge | Curios | [Forge 版](versions/forge-1.20.1/README.md) |
| 1.21.1 | NeoForge | Curios | [NeoForge 版](versions/neoforge-1.21.1/README.md) |

[查看各游戏版本的可选模组联动记录](docs/compatibility.md) · [用数据包调整结构与战利品](docs/structures.md)

## 从源码构建

两版各自提供 Gradle Wrapper。在 Windows 上准备好目标版本的开发环境后，可以从仓库根目录运行 `.\build.ps1 forge-1.20.1` 或 `.\build.ps1 neoforge-1.21.1`。运行 `.\build.ps1 all` 会构建两版，产物位于 `dist/` 下对应的版本目录。

[Forge 构建指南](versions/forge-1.20.1/docs/build.md) · [NeoForge 构建指南](versions/neoforge-1.21.1/docs/build.md)

由 **Phoebe_Real** 制作。[MIT 许可证](LICENSE)
