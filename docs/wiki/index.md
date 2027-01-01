# Dango 开发文档（wiki）

> 根目录 [README.md](../../README.md) 是对外展示页，只写功能 / 构建 / 使用。`docs/wiki/` 是内部开发文档，结构与 [ZenithProxy](https://github.com/ZenithProxyDev/ZenithProxy) 的 `docs/wiki/` 对齐：`index.md` 作入口、主题页用 PascalCase 命名、图片放 `_assets/`。

## 主题页

| 文档 | 内容 |
| --- | --- |
| [Architecture.md](Architecture.md) | 框架架构：启动流程、事件总线、模块/设置/配置、按键、命令、HUD、Mixin 一览、源码地图 |
| [Project-Structure.md](Project-Structure.md) | 项目结构：顶层目录、Java 包职责、资源目录、文档与测试位置、忽略目录 |
| [Commands.md](Commands.md) | 命令文档：`.` 前缀命令的语法、行为细节、快捷键、新增命令步骤 |
| [Development.md](Development.md) | 环境与构建、分支与提交、新增模块/命令/HUD/设置/事件的步骤（含 AutoEat 示例）、可选依赖联动 |
| [Workflow.md](Workflow.md) | 开发流程：每个新功能模块开分支、测试通过、审核后 `--no-ff` 合并到 `1.21.11`；发布与文档同步 |
| [Testing.md](Testing.md) | 测试集说明：JUnit 单元测试怎么跑、覆盖什么、如何给新模块补测试、`runClient` 人工验证清单 |
| [UI-And-Render.md](UI-And-Render.md) | 主题配色、`Render2D`、ClickGUI 与 HUD 编辑器布局约定、渲染扩展方向 |
| [I18n.md](I18n.md) | 多语言键规则、内置/插件语言文件、运行期切换 |
| [Plugin-API.md](Plugin-API.md) | 把功能做成独立插件模组：入口点、`AddonContext`、依赖 Dango、发布约定 |
| [Version-Upgrade.md](Version-Upgrade.md) | 版本矩阵、1.21.11 适配要点、从 `main` 拉新游戏版本分支与移植清单 |
| [Roadmap.md](Roadmap.md) | 后续功能模块规划（自动进食、自动工具、鞘翅、Baritone 集成等）与优先级建议 |

### 目录约定

| 路径 | 内容 |
| --- | --- |
| `docs/wiki/index.md` | 本导航页 |
| `docs/wiki/_assets/` | wiki 用到的图片等静态资源 |
| `docs/references/` | 参考项目索引与逐个项目的借鉴点（[references/README.md](../references/README.md)） |
| `docs/DEV_LOCAL.template.md`（随仓库提交） | 个人本地开发文档模板 |
| `docs/DEV_LOCAL.md`（被 `.gitignore` 忽略） | 本机 JDK/仓库路径、参考项目本地位置、临时待办等只适合留在本机的信息 |

需要记录本机环境时，复制模板：`cp docs/DEV_LOCAL.template.md docs/DEV_LOCAL.md`。**不要**把本机路径、账号密码、令牌、服务器地址或真实坐标写进受跟踪的 `docs/**/*.md`。

## 阅读顺序建议

1. 先看 [Architecture.md](Architecture.md) 了解全局；
2. 要动手写功能：先看 [Workflow.md](Workflow.md) 的分支/测试/合并流程，再看 [Development.md](Development.md) 的「新增模块」；
3. 写完跑测试与验证：见 [Testing.md](Testing.md)；
4. 想做界面或视觉 → [UI-And-Render.md](UI-And-Render.md)；
5. 想拆成独立插件 → [Plugin-API.md](Plugin-API.md)；
6. 想升级到新 Minecraft 版本 → [Version-Upgrade.md](Version-Upgrade.md)。
