# 项目结构

本文记录仓库的目录布局、各包职责以及哪些目录只属于本地开发、不进入版本库。Minecraft 1.21.11 的完整代码在 `1.21.11` 分支上；`main` 分支只放对外 `README.md`、`docs/` 与通用配置。

## 1. 顶层目录

```
Dango/
├── README.md                    对外展示（功能 / 构建 / 使用）
├── build.gradle                 构建脚本：Loom、依赖、测试、打包、发布到 mavenLocal
├── settings.gradle              插件仓库与项目名
├── gradle.properties            版本唯一来源（MC / Yarn / Loader / Loom / Fabric API / mod_version）
├── gradle/wrapper/              Gradle wrapper（9.9.4）
├── gradlew / gradlew.bat        跨平台构建入口
├── .editorconfig / .gitattributes / .gitignore
├── .github/pull_request_template.md   合并审核勾选模板
├── docs/                        内部开发文档（见第 4 节）
│   ├── wiki/                    主题文档：index.md 入口 + PascalCase 主题页 + _assets/ 资源
│   ├── references/              参考项目索引与逐项目分析
│   ├── DEV_LOCAL.template.md    个人本地开发文档模板
│   └── DEV_LOCAL.md             （忽略提交）本机开发笔记
└── src/
    ├── main/java/dev/dango/     客户端源码
    ├── main/resources/          模组元数据、Mixin 配置、语言、贴图
    └── test/java/dev/dango/     JUnit 5 单元测试
```

以下目录/文件只在本地存在，已被 `.gitignore` 忽略，不要强制加入版本库：

| 路径 | 内容 |
| --- | --- |
| `.gradle/`、`build/` | Gradle 缓存与构建产物（`build/libs/dango-<mcversion>-<version>.jar`（如 `dango-1.21.11-0.1.0.jar`）） |
| `run/` | `gradlew runClient` 的开发客户端目录（日志、存档、`config/dango/config.json`） |
| `.idea/`、`.vscode/` | IDE 配置 |
| `docs/DEV_LOCAL.md` | 个人本地开发笔记（环境路径、参考项目位置等），模板见 `docs/DEV_LOCAL.template.md` |

## 2. Java 包结构（`src/main/java/dev/dango`）

| 包 / 类 | 职责 |
| --- | --- |
| `DangoClient` | 模组入口：初始化事件总线、语言、插件与模块，加载配置；`mc()`、`EVENTS`、`LOG` |
| `event/` | `EventBus` 与事件类型：`TickEvent`、`KeyEvent`、`HudRenderEvent`、`ChatReceiveEvent`、`SendMessageEvent`、`DangoEvent` 基类 |
| `module/` | `Module` 生命周期基类、`Category` 六分类、`Modules` 注册表、`module/modules/` 具体模块 |
| `setting/` | 设置系统：`Setting` 基类与 Bool / Int / Double / Enum / String 设置、`Settings` 容器与 JSON 序列化 |
| `config/` | `ConfigManager`：`config/dango/config.json` 的读写、损坏备份与恢复 |
| `addon/` | 插件 SPI：`DangoAddon`、`AddonContext`、`Addons` 加载器、内置 `CoreAddon`（注册全部内置模块 / 命令 / HUD） |
| `command/` | 聊天命令：`Command`、`CommandContext`、`CommandManager` 与 `command/commands/` 内置命令 |
| `hud/` | `HudElement` 基类、`HudManager` 渲染调度、`hud/elements/` 内置元素（水印 / 已启用模块 / 坐标 / 延迟） |
| `gui/` | `ClickGuiScreen`（分类 → 模块列表 → 设置面板）与 `HudEditorScreen`（HUD 拖拽编辑） |
| `render/` | `Theme` 配色常量、`Render2D` 绘图辅助、`TitleBackdrop` 启动界面忠告文字 |
| `input/` | `Keybinds`：ClickGUI 热键与模块热键调度 |
| `i18n/` | `Lang`：按命名空间加载语言文件、运行期切换、缺失键回退 |
| `util/` | `Chat`：本地聊天栏输出封装 |
| `mixin/` | 6 个 Mixin：`MinecraftClientMixin`（tick）、`KeyboardMixin`（按键）、`InGameHudMixin`（HUD 渲染）、`ChatHudMixin`（聊天接收）、`ClientPlayNetworkHandlerMixin`（命令拦截与发送消息）、`TitleScreenMixin`（启动界面背景） |

## 3. 资源结构（`src/main/resources`）

| 路径 | 内容 |
| --- | --- |
| `fabric.mod.json` | 模组元数据、入口点（`client` / `dango` 插件入口）、依赖声明 |
| `dango.mixins.json` | 客户端 Mixin 列表（新增 Mixin 必须同步登记） |
| `dango.accesswidener` | access widener（访问私有成员的轻量方案） |
| `assets/dango/lang/zh_cn.json`、`en_us.json` | 语言键值表（两份键集合必须一致，测试会校验） |
| `assets/dango/textures/gui/` | 界面贴图（当前保留了 `hongmaoshaoxia.jpg` 备用，启动界面已改为文字绘制、不再依赖截图） |

## 4. 文档与测试

- `docs/wiki/index.md` 是内部文档导航（wiki 结构：`index.md` 入口 + PascalCase 主题页 + `_assets/` 放图片）；对外只暴露根 `README.md`。
- 参考项目资料放 `docs/references/`，逐项目一篇，索引在 `docs/references/README.md`。
- `docs/DEV_LOCAL.md` 只放个人本机信息，已被忽略；项目级说明写入受跟踪的 `docs/**/*.md`。
- `src/test/java/dev/dango/` 按主代码包结构镜像：`event/`（事件总线与事件）、`setting/`（设置序列化）、`render/`（忠告文本）、`resource/`（语言资源一致性）。

## 5. 分支落点

- 功能代码、资源与测试：从 `1.21.11` 切功能分支开发，审核后合并回 `1.21.11`。
- 对外 `README.md` 与 `docs/`：最终同步到 `main`，并 cherry-pick 回 `1.21.11`。
- 流程细节见 [Workflow.md](Workflow.md)，模块放置与新增步骤见 [Development.md](Development.md)。
