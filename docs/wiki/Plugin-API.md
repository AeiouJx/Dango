# 插件（Addon）开发

Dango 的"插件"不是运行时反射加载的 jar，而是**另一个依赖 Dango 的 Fabric 客户端模组**。它和 Dango 一起由 Fabric Loader 启动，通过入口点 `dango` 把模块、命令、HUD 元素注册进 Dango 内核。这么做的好处：

- 不需要自定义类加载器，调试、混淆、依赖打包全部沿用 Fabric 生态；
- 插件可以独立发版、独立开关，玩家不想装就不装；
- 参考了 Meteor 的 Addon 模式（独立工程依赖主客户端 API），但用 Fabric 入口点替代反射扫描，加载更可控。

> 核心实现：`dev.dango.addon.DangoAddon`、`AddonContext`、`Addons`、`CoreAddon`。内置功能走同一套接口，所以"把内置模块迁出成独立插件"几乎零改动。

## 1. 插件与内核的边界

插件可以：

- 注册 `Module` 子类（自动进入分类列表、配置、热键、ClickGUI 设置面板）；
- 注册 `Command` 子类（共享 `.` 前缀与命令分发）；
- 注册 `HudElement` 子类（自动进入 HUD 管理器与编辑器、配置）；
- 通过 `AddonContext.subscribe` 注册常驻事件监听（`TickEvent`、`HudRenderEvent`、`ChatReceiveEvent`、`SendMessageEvent`、`KeyEvent`）；
- 调用 `Category.register("myaddon")` 增加自己的分类；
- 在 `assets/<插件id>/lang/*.json` 提供自己的翻译。

插件不应该：

- 修改内核行为或直接操作其他模块的内部状态（要联动请通过公开 API：`Modules.get().get("xxx")`、事件）；
- 把 Dango 本体再打包进自己的 jar（`jar-in-jar` 会造成类冲突与重复注册）。对 Dango 用 `modCompileOnly` 或 `modImplementation` 但**不要** `include`。

## 2. 最小示例

目录（独立仓库，放在 `Dango` 仓库之外）：

```
DangoAddonTemplate/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradle/wrapper/*（复制 Dango 的 wrapper，或 gradle wrapper 生成）
└── src/main/
    ├── java/com/example/myaddon/
    │   ├── MyAddon.java
    │   └── MyAutoEatModule.java
    └── resources/
        ├── fabric.mod.json
        └── assets/myaddon/lang/{zh_cn,en_us}.json
```

`gradle.properties`：

```properties
org.gradle.jvmargs=-Xmx2G
minecraft_version=1.21.11
yarn_mappings=1.21.11+build.6
loader_version=0.18.4
loom_version=1.15.5
fabric_version=0.141.7+1.21.11
mod_version=0.1.0
maven_group=com.example
archives_base_name=myaddon
```

`build.gradle`：

```groovy
plugins {
    id 'fabric-loom' version "${loom_version}"
}

version = project.mod_version
group = project.maven_group
base { archivesName = project.archives_base_name }

repositories {
    mavenLocal()                 // 依赖本地发布的 dev.dango:dango
    mavenCentral()
    maven { url = 'https://maven.fabricmc.net/' }
}

dependencies {
    minecraft "com.mojang:minecraft:${project.minecraft_version}"
    mappings "net.fabricmc:yarn:${project.yarn_mappings}:v2"
    modImplementation "net.fabricmc:fabric-loader:${project.loader_version}"

    // 方式 A（推荐）：先在 Dango 仓库执行 `gradlew publishToMavenLocal`
    modCompileOnly "dev.dango:dango:0.1.0"
    // 方式 B：把 build/libs/dango-1.21.11-0.1.0.jar 放到 libs/ 下（不要 include）
    // modCompileOnly files("libs/dango-0.1.0.jar")

    // 插件不需要 Fabric API 时可以不加；需要时与 Dango 使用同一版本
    modImplementation "net.fabricmc.fabric-api:fabric-api:${project.fabric_version}"
}

processResources {
    inputs.property 'version', project.version
    filesMatching('fabric.mod.json') { expand 'version': project.version }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
    withSourcesJar()
}

tasks.withType(JavaCompile).configureEach {
    options.release = 21
    options.encoding = 'UTF-8'
}
```

> 依赖 Dango 的 API 只需要 `modCompileOnly` 即可编译（运行期由玩家的 mods 目录里的 Dango 提供）。如果插件自己还要调用 Fabric API 的类，则保留对应 Fabric API 依赖为 `modImplementation` 并让玩家安装同版本 Fabric API。

`fabric.mod.json`：

```json
{
  "schemaVersion": 1,
  "id": "myaddon",
  "version": "${version}",
  "name": "My Addon",
  "description": "An example Dango addon.",
  "environment": "client",
  "entrypoints": {
    "dango": ["com.example.myaddon.MyAddon"]
  },
  "depends": {
    "fabricloader": ">=0.18.0",
    "minecraft": "~1.21.11",
    "java": ">=21",
    "dango": ">=0.1.0"
  }
}
```

`MyAddon.java`：

```java
package com.example.myaddon;

import dev.dango.addon.AddonContext;
import dev.dango.addon.DangoAddon;
import dev.dango.module.Category;

public final class MyAddon extends DangoAddon {
    @Override
    public String id() {
        return "myaddon";        // 同时是语言命名空间 assets/myaddon/lang/
    }

    @Override
    public String version() {
        return "0.1.0";
    }

    @Override
    public void init(AddonContext ctx) {
        // 追加专属分类（可选）：Category.register("myaddon") 返回同一个实例
        ctx.registerModule(new MyAutoEatModule());
        // ctx.registerCommand(new MyCommand());
        // ctx.registerHudElement(new MyHudElement());
        // ctx.subscribe(TickEvent.class, e -> { ... });
    }
}
```

`MyAutoEatModule.java`：

```java
package com.example.myaddon;

import dev.dango.module.Category;
import dev.dango.module.Module;
import dev.dango.setting.BoolSetting;

public final class MyAutoEatModule extends Module {
    private final BoolSetting announce = settings().add(new BoolSetting("announce", false));

    public MyAutoEatModule() {
        super(Category.PLAYER, "myaddon-auto-eat");   // id 建议带插件前缀，避免和内置/其他插件冲突
    }

    @Override
    public void tick() {
        if (mc.player == null || mc.world == null) return;
        // ... 功能实现
    }
}
```

`assets/myaddon/lang/zh_cn.json`：

```json
{
  "dango.module.myaddon-auto-eat.name": "我的自动进食",
  "dango.module.myaddon-auto-eat.desc": "示例插件提供的自动进食模块。",
  "dango.setting.myaddon-auto-eat.announce.name": "提示",
  "dango.setting.myaddon-auto-eat.announce.desc": "进食时在聊天栏提示。"
}
```

`assets/myaddon/lang/en_us.json` 同理提供英文。

## 3. 联调步骤

1. 在 `Dango` 仓库执行 `gradlew publishToMavenLocal`（或复制 `build/libs/dango-1.21.11-0.1.0.jar` 到插件工程的 `libs/`）；
2. 插件工程 `gradlew build`，得到 `build/libs/myaddon-0.1.0.jar`；
3. 把 **Dango 的 jar + 插件的 jar** 一起放进 `mods`（开发环境则是 `run/mods/`），启动游戏；
4. 日志里应出现 `Registered addon 'myaddon' v0.1.0` 以及 `Dango ready — N addons, ...`；
5. 插件模块出现在 ClickGUI 对应分类，配置自动写入 `config/dango/config.json` 的 `modules` 节点（键为模块 id）。

注意事项：

- 插件的模块/命令/HUD 元素 id **全局唯一**，重复注册会抛异常并导致该插件初始化失败（只影响这个插件，Dango 照常运行）；
- 插件 `init` 里的异常会被 `Addons` 捕获并记录，不会让游戏崩溃；
- 插件注册的模块，其 `addonId()` 自动为插件 id，可用于在界面/日志里区分来源；
- 热键、配置保存、语言合并、HUD 编辑器支持都是自动获得的。

## 4. 生命周期与事件

- `DangoAddon.init(AddonContext)` 在 Dango 启动时调用一次（`CoreAddon` 最先，其后是外部插件），此时还没有进入世界；
- 想要"进入世界后"做事，用 `ctx.subscribe(TickEvent.class, ...)` 并自行判断 `mc.player != null`；
- 模块生命周期见 [Architecture.md](Architecture.md) 第 4 节：启用 → `onActivate` + `tick`；关闭 → 监听取消 + `onDeactivate`；
- 插件没有"卸载"概念：Fabric 模组在客户端进程内一直存在，直到游戏退出。

## 5. 与 Meteor Addon 的对比

| 方面 | Meteor | Dango |
| --- | --- | --- |
| 插件形态 | 依赖 `meteordevelopment:meteor-client` 的 Fabric 模组 | 同左，依赖 `dev.dango:dango` |
| 发现方式 | `fabric.mod.json` 自定义入口点 + `AddonManager` 反射读取 `meteor` 入口点 | Fabric Loader `getEntrypointContainers("dango", DangoAddon.class)`，无需反射 |
| 注册内容 | 模块、命令、HUD、GUI 等 | 模块、命令、HUD、分类、常驻事件监听 |
| 版本绑定 | 与 Meteor 版本强绑定 | 与 Dango 版本绑定（`depends.dango >=0.1.0`） |
| 升级适配 | 随 Meteor 分支维护 | 每个游戏版本分支各自发布对应插件版本 |

## 6. 建议拆成插件的功能

当某个功能满足以下条件时，适合独立成插件：

- 依赖额外的第三方库或模组（投影打印依赖 Litematica，寻路依赖 Baritone）；
- 代码量大、更新节奏与内核不同（如地图画工具、自动走私/补货流程）；
- 面向特定服务器或玩法（Slimefun、生电、2b2t 特定流程）。

内核只保留通用模块（移动、玩家、渲染、战斗基础、世界信息）与稳定的事件/插件 API。
