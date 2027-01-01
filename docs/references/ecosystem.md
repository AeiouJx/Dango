# 客户端插件、附加模组与依赖项目

本文件登记除五个主要参考客户端之外的"客户端插件系列"、附加模组与可联动依赖。后续新增项目时在这里追加表格行，必要时单独建 `<项目>.md` 并在 [README.md](README.md) 里立链接。

> 只记录公开的项目名、版本与借鉴点，**不记录本机绝对路径、账号信息或私有仓库位置**。

## 1. 其他客户端 / 客户端核心

| 项目 | 版本 / 工具链 | 说明与可借鉴点 |
| --- | --- | --- |
| RustClientCore | 1.21.11（Yarn build.6、Fabric API `0.140.0+1.21.11`、Loom `1.17-SNAPSHOT`、Gradle 9.6.1） | 小型自研客户端，包结构 `listener/messenger/mixin/renderer/screen/task/utils` 简洁，适合看"最小客户端"如何分层；同版本可参考其 Yarn 用法 |
| RustElytraClient | 1.21.11（Loom `1.17-SNAPSHOT`） | 专注鞘翅飞行的客户端，可作为"单一功能做到极致"的样本；鞘翅相关模块的参考 |
| LPCTools | `minecraft_version=26.3`（Loom `1.18-SNAPSHOT`、Gradle 9.7.1、插件 id `net.fabricmc.fabric-loom`） | 面向最新版本的工具模组；提前展示 26.x 工具链（新插件 id、更新 Loom），`docs/wiki/Version-Upgrade.md` 的对照样本 |

## 2. 客户端插件（附加模组）样本

| 项目 / 文件 | 说明 |
| --- | --- |
| StashMoverPlugin | 1.21.4 的物资搬运/整理客户端工具（Gradle 工程 + `libs/`），看一个垂直功能如何独立成模组 |
| JD 物资搬运助手 | 成品 jar + 中文讲解，适合反推交互流程，不引源码 |
| Meteor 附加模组（成品 jar） | `meteor-rejects-addon`、`trouser-streak`、`villager-roller`、`litematic-printer`、`StashMover`、`Meteor-I18n-Support`、`fuyi-addon`、`catppuccin-addon`、`misaka` 等；用 `unzip -p <jar> fabric.mod.json` 可看插件入口点（`meteor`）与依赖声明，是 Dango 插件 `fabric.mod.json` 写法的现实参照 |
| 其他成品插件 | 同一生态下的单功能插件 jar，同上 |

> 这些 jar 只用于查阅入口点、依赖写法与功能交互，不复制其代码。

## 3. 可联动依赖 / 库

| 项目 | 形态 | 作用 | 参考写法 |
| --- | --- | --- | --- |
| Baritone（meteor 分支） | `baritone-meteor-1.21.11.jar` | 寻路：自动行走、挖矿、鞘翅飞行路径 | `yachiyo` 用 `libs/` + compileOnly；`Meteor` 用 maven `meteordevelopment:baritone`；`SlimefunHelper` 同时放桩类 |
| ViaFabricPlus | gradle 依赖（Meteor `4.4.0` 等） | 跨版本协议（2b2t 及老版本服务器） | Meteor `modCompileOnly` + 运行时判断 |
| Litematica / MaLiLib | 运行期可选模组 | 投影显示、打印（Yachiyo 的投影打印依赖） | Yachiyo `fabric.mod.json` 的 `suggests` 与运行期反射/桩类 |
| Xaero 系列（WorldMap / MiniMap / XaeroPlus） | 运行期可选模组 | 路径点、地图数据 | SlimefunHelper `stubs/xaero` 与 README 推荐列表 |
| JsMacros | 运行期可选模组 | 脚本扩展 | SlimefunHelper `stubs` + README 注入说明 |
| Fabric API | maven | 生命周期事件等 | 各客户端 gradle |
| Meteor Addon 模板 | 参考 Meteor Client 的 `addons/` 与 `build.gradle.kts` 中 `maven-publish` | 独立插件工程模板 | Dango 的 `docs/wiki/Plugin-API.md` 已给出对应模板 |

## 4. 登记模板（新增项目时复制）

```markdown
| 项目名 | 游戏版本 / 分支；构建工具链 | 一句话定位；对 Dango 的用途（移植来源 / 联动对象 / 插件模板 / 仅参考功能） |
```

如果该项目需要详细分析，在 `docs/references/<项目名>.md` 建独立文档，并在 [README.md](README.md) 的对应表格中加链接。
