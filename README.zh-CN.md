# Elytra Once

[English](README.md) · [Action Limits](https://github.com/tozyx/ActionLimits) · [API 指南](https://github.com/tozyx/ActionLimits/wiki/API-zh-CN)

**Minecraft 1.21.1 · Architectury (Fabric / NeoForge) · Java 21**

Elytra Once 添加了一条鞘翅配方，**每位玩家在同一存档中只能用它合成一次**，各维度共享额度。其他配方和末地船中的鞘翅不受影响。这个附属模组也演示了如何通过 Action Limits API 注册合成限制。

## 安装环境

- **多人游戏**：Fabric 和 NeoForge 均支持仅在服务端安装 Elytra Once 和 Action Limits。玩家无需在客户端安装这两个模组，即可使用鞘翅配方。服务器负责执行每人一次的限制。
- **单人游戏**：在本地游戏实例中安装这两个模组。

安装与加载器匹配的 Elytra Once 和 [Action Limits](https://www.curseforge.com/minecraft/mc-mods/action-limits) 0.1.1 或更高版本。Fabric 还需安装 Fabric API。

## 合成一件鞘翅

| 左 | 中 | 右 |
| --- | --- | --- |
| 幻翼膜 | 空 | 幻翼膜 |
| 羽毛 | 不死图腾 | 羽毛 |
| 幻翼膜 | 空 | 幻翼膜 |

使用 `/actionlimits craft query elytraonce:elytra_once` 查询自己的用量。[前置已支持的自动合成设备](https://github.com/tozyx/ActionLimits/wiki/Compatibility-zh-CN)无法合成这条配方。

## 构建与运行

使用 JDK 21 将项目作为 Gradle 项目导入。先构建，再按加载器选择一条客户端启动命令。Linux 和 macOS 下将 `.\gradlew.bat` 换成 `./gradlew`。

```powershell
.\gradlew.bat build
.\gradlew.bat :fabric:runClient
.\gradlew.bat :neoforge:runClient
```

[根构建脚本](build.gradle)默认从 [Tozyx Maven](https://tozyx.github.io/maven/) 下载前置。需要临时改用 Cloudflare 镜像时执行以下命令。

```powershell
.\gradlew.bat "-Ptozyx_maven_url=https://tozyx-maven.pages.dev/" build
```

本地联调时，在 Action Limits 项目中运行 `.\gradlew.bat publishToMavenLocal`，确认版本与 [gradle.properties](gradle.properties) 中的 `actionlimits_version` 一致，再将根脚本中 Tozyx 的 `maven { ... }` 换成 `mavenLocal()`。

## 如何接入 Action Limits API

1. 在 [Common](common/build.gradle) 中用 `modCompileOnly` 引入公共 API，在 [Fabric](fabric/build.gradle) 和 [NeoForge](neoforge/build.gradle) 中用 `modImplementation` 引入对应平台包。将 `actionlimits` 声明为必需依赖，见 [fabric.mod.json](fabric/src/main/resources/fabric.mod.json) 和 [neoforge.mods.toml](neoforge/src/main/resources/META-INF/neoforge.mods.toml)。
2. 添加[有序配方](common/src/main/resources/data/elytraonce/recipe/craft_elytra.json)。命名空间和文件路径决定配方 ID，本例为 `elytraonce:craft_elytra`。
3. 由当前加载器的入口调用一次 [ElytraOnce.init()](common/src/main/java/com/tozyx/elytraonce/ElytraOnce.java)。模组初始化时登记回调，Action Limits 创建服务器规则时执行回调。

```java
CraftLimitsApi.registerRules(PROVIDER, registrar -> registrar.register(
        new CraftLimitRule(RULE, new RecipeMatcher(Set.of(RECIPE)), CountUnit.CRAFTS, 1, AutomationPolicy.DENY)
));
```

| ID | 作用 |
| --- | --- |
| `PROVIDER` · `elytraonce:craft_rules` | 标识注册回调。 |
| `RECIPE` · `elytraonce:craft_elytra` | 只匹配本配方，其他产出鞘翅的配方不计入额度。 |
| `RULE` · `elytraonce:elytra_once` | 用于保存每位玩家的用量。升级时保持此 ID 不变，才能沿用历史记录。 |

[集成测试](common/src/test/java/com/tozyx/elytraonce/ElytraOnceTest.java)覆盖配方匹配、玩家额度隔离和自动化限制。运行 `.\gradlew.bat :common:test` 即可验证。

## 许可证

Elytra Once 采用 [MIT 许可证](LICENSE)。前置模组 [Action Limits](https://github.com/tozyx/ActionLimits/blob/master/LICENSE) 单独采用 GPL-3.0-only，附 Minecraft 链接例外。
