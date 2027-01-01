# Meteor Client

- 来源：Meteor Client（公开开源项目）
- 游戏版本：当前检出 `1.21.11` 分支（另有 `master` 与多个版本分支）
- 规模：约 958 个 Java 文件，其中 `systems/modules` 下 197 个模块相关文件
- 构建：Gradle 9.2.0 wrapper、Loom `1.14-SNAPSHOT`（`gradle/libs.versions.toml`）、Java 21、Kotlin DSL（`build.gradle.kts`）
- 依赖亮点：Fabric API 拆模块（`fabric-api-base`、`fabric-resource-loader-v1` 等按需 include）；Baritone（meteordevelopment maven）；Sodium/Lithium/Iris 仅 compileOnly 做兼容；ModMenu、ViaFabricPlus、Orbit（自研事件总线）、Starscript、MinecraftAuth 账号体系、discord-ipc

## 定位

Fabric 生态里最完整的实用客户端（utility mod）与"客户端框架"，很多后续客户端（如 `litematica-printer`、`catppuccin-addon`、`meteor-rejects` 等）都是它的插件。

## 结构速览

```
src/main/java/meteordevelopment/meteorclient/
├── MeteorClient.java        入口：EventBus、模块/系统初始化、addon 加载
├── addons/                  MeteorAddon 基类、AddonManager、GithubRepo（插件注册与更新检查）
├── commands/                基于 Brigadier 的客户端命令（.bind/.toggle/.say ...）
├── events/                  事件定义（world/render/entity/game/meteor）
├── systems/                 modules（分类 + 模块）、config、hud、macros、friends、accounts、profiles、proxies、waypoints
├── gui/                     自研 GUI 框架（Widget/Window/Theme），ClickGUI、ModulesScreen、HudEditor
├── renderer/                2D/3D 渲染封装与着色器
├── pathing/                 Baritone 集成（IPathManager / BaritonePathManager / NopPathManager）
├── modintegration/          第三方模组联动（Indigo、Sodium、ViaFabricPlus、ReplayMod…）
├── mixin/ + mixininterface/ 约 200 个 Mixin 与访问接口
└── utils/                   player、render、misc、network…
```

模块基类 `Module`：`category / name / title / description / aliases / color / addon / settings / keybind / toggleOnBindRelease / chatFeedback / favorite`，支持 `onActivate/onDeactivate`、`toTag`、NBT 序列化。`Settings` 由 `SettingGroup` 分组，设置类型带 Builder（`DoubleSetting.Builder` 等），支持 `visible()` 条件显示与 `onChanged` 回调。分类：Combat、Player、Movement、Render、World、Misc。

## 值得借鉴

1. **分层与扩展点**：`events → systems → modules → gui/renderer` 边界清晰；第三方联动统一放 `modintegration`，用 `modCompileOnly` + 运行时判断（`BaritoneUtils.IS_AVAILABLE` 模式）。
2. **Addon 模式**：插件工程直接依赖 `meteordevelopment:meteor-client:<version>`，入口点 `meteor` 注册 `MeteorAddon`；`AddonManager` 通过入口点容器发现。Dango 的 `dango` 入口点 + `DangoAddon` 即借鉴于此（改为直接 API，不靠反射）。
3. **模块写法**：构造函数里用 builder 链式声明设置；设置放在模块类的 `private final` 字段，tick 里直接用；`onActivate/onDeactivate` 管理状态；对我们的简化版 Builder-less 设置是很好的对照。
4. **同版本 Mixin 参考**：`InGameHudMixin`（`render(DrawContext, RenderTickCounter, CallbackInfo)` TAIL）、`ChatHudMixin`（`addMessage(Text, MessageSignatureData, MessageIndicator)`）、`ClientPlayNetworkHandlerMixin`（`sendChatMessage` 拦截命令）、`KeyboardMixin`（`onKey(long, int, KeyInput, CallbackInfo)`）——Dango 现有 5 个 Mixin 的签名都对照它确认过。
5. **事件设计**：`TickEvent`、`Render2DEvent`、`ReceiveMessageEvent`、`SendMessageEvent`、`PacketEvent`、`KeyEvent` 覆盖面全，Dango 的事件命名与分类可继续沿用。
6. **HUD 系统**：`HudElement` + `HudGroup` + 编辑器，元素可在界面里增删/对齐到锚点；Dango 目前简化为固定列表 + 拖动，后续可加锚点与对齐线。

## 不建议照搬

- **体量**：958 个类、自研 GUI/渲染框架，直接搬会拖慢 Dango 起步；先把骨架做对，再按需参考具体实现。
- **Brigadier 命令**：Meteor 用 Brigadier 做完整参数解析与补全；Dango 目前是空白切分的极简命令框架，够用即可，等命令多了再升级。
- **强绑定 Orbit/Starscript** 等自研库：Dango 用 JDK 自带接口写了自己的 50 行 `EventBus`，减少外部依赖。
- **账号体系（MinecraftAuth）**：涉及登录安全，不在早期范围。

## 对 Dango 的启示

- 插件 API 保持"独立工程 `modCompileOnly` 依赖 + Fabric 入口点发现"（已在 `docs/wiki/Plugin-API.md` 落地）；
- 后续做 `PacketEvent`、3D 渲染、`RotationUtils`、`Baritone 集成` 时，直接参考对应 Mixin 与工具类的 1.21.11 写法，节省踩签名的时间；
- 插件发现/加载异常要隔离（Meteor 的 `AddonManager` 对坏插件也是记录日志继续启动），Dango 已在 `Addons` 中实现。
