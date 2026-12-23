# Elytra Once

[简体中文](README.zh-CN.md) · [Action Limits](https://github.com/tozyx/ActionLimits) · [API guide](https://github.com/tozyx/ActionLimits/wiki/API)

**Minecraft 1.21.1 · Architectury (Fabric / NeoForge) · Java 21**

Elytra Once adds a recipe that each player can use **once per world save**. All dimensions share that allowance. Other recipes and elytra found in End ships are unaffected. This add-on also demonstrates how to register a crafting limit with Action Limits.

## Installation

- **Multiplayer:** On Fabric and NeoForge, you can install Elytra Once and Action Limits on the server only. Players can craft the Elytra without installing either mod on their clients. The server enforces the one-craft limit per player.
- **Singleplayer:** Install both mods in your local game instance.

Install Elytra Once and [Action Limits](https://www.curseforge.com/minecraft/mc-mods/action-limits) 0.1.1 or later for the same loader. Fabric also requires Fabric API.

## Crafting one elytra

| Left | Center | Right |
| --- | --- | --- |
| Phantom membrane | Empty | Phantom membrane |
| Feather | Totem of Undying | Feather |
| Phantom membrane | Empty | Phantom membrane |

Check your usage with `/actionlimits craft query elytraonce:elytra_once`. Automation is blocked on [supported crafting paths](https://github.com/tozyx/ActionLimits/wiki/Compatibility).

## Build and run

Import the project as a Gradle project with JDK 21. Run the build, then choose one development client. On Linux or macOS, replace `.\gradlew.bat` with `./gradlew`.

```powershell
.\gradlew.bat build
.\gradlew.bat :fabric:runClient
.\gradlew.bat :neoforge:runClient
```

The [build](build.gradle) resolves Action Limits from [Tozyx Maven](https://tozyx.github.io/maven/) by default. To use the Cloudflare mirror for one build, run

```powershell
.\gradlew.bat "-Ptozyx_maven_url=https://tozyx-maven.pages.dev/" build
```

For local development, run `.\gradlew.bat publishToMavenLocal` in Action Limits, match `actionlimits_version` in [gradle.properties](gradle.properties), and replace the Tozyx `maven { ... }` block with `mavenLocal()`.

## How the add-on uses Action Limits

1. Use `modCompileOnly` in [Common](common/build.gradle) and `modImplementation` in [Fabric](fabric/build.gradle) and [NeoForge](neoforge/build.gradle). Declare `actionlimits` as required in both [fabric.mod.json](fabric/src/main/resources/fabric.mod.json) and [neoforge.mods.toml](neoforge/src/main/resources/META-INF/neoforge.mods.toml).
2. Add the [shaped recipe](common/src/main/resources/data/elytraonce/recipe/craft_elytra.json). Its namespace and file path give it the ID `elytraonce:craft_elytra`.
3. Call [ElytraOnce.init()](common/src/main/java/com/tozyx/elytraonce/ElytraOnce.java) once from the active loader’s entry point. It registers a callback during mod initialization. Action Limits invokes it when building the server’s rules.

```java
CraftLimitsApi.registerRules(PROVIDER, registrar -> registrar.register(
        new CraftLimitRule(RULE, new RecipeMatcher(Set.of(RECIPE)), CountUnit.CRAFTS, 1, AutomationPolicy.DENY)
));
```

| ID | Purpose |
| --- | --- |
| `PROVIDER` · `elytraonce:craft_rules` | Identifies the registration callback. |
| `RECIPE` · `elytraonce:craft_elytra` | Selects only this recipe, even if another recipe produces elytra. |
| `RULE` · `elytraonce:elytra_once` | Keys each player’s saved usage. Keep it stable across updates. |

The [integration test](common/src/test/java/com/tozyx/elytraonce/ElytraOnceTest.java) checks the recipe, independent player quotas and automation. Run it with `.\gradlew.bat :common:test`.

## License

Elytra Once is available under the [MIT License](LICENSE). [Action Limits](https://github.com/tozyx/ActionLimits/blob/master/LICENSE) is a separate dependency licensed under GPL-3.0-only with a Minecraft linking exception.
