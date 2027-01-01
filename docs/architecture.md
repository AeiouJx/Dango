# 架构

Dango 是一个纯客户端 Fabric 模组（`"environment": "client"`），所有逻辑运行在客户端进程内，不注册任何服务端内容。

设计目标：

- **内核小、边界清晰**：事件、模块、设置、配置、界面、语言、插件各自独立成包，新功能只依赖内核接口；
- **可拆插件**：内置功能和外部插件走同一套 `DangoAddon` 注册流程，将来可以把大型功能（投影打印、地图画、鞘翅寻路等）做成独立模组；
- **多版本分支**：与 Minecraft 版本强相关的代码集中在 `mixin/`、`module/modules/`、`hud/elements/` 与后续的渲染层，`event/`、`setting/`、`config/`、`i18n/`、`gui/` 基本与版本无关，便于移植。

## 1. 启动与运行流程

```
Fabric Loader
 └─ ClientModInitializer: DangoClient.onInitializeClient()
      ├─ Addons.get().init()            # CoreAddon 先注册，再发现入口点 "dango" 的外部插件
      │    └─ AddonContext: registerModule / registerCommand / registerHudElement / subscribe
      ├─ Lang.setNamespaces(addon ids)  # 语言命名空间 = dango + 各插件 id，并加载当前语言
      ├─ ConfigManager.load()           # 读取 config/dango/config.json，恢复语言、热键、模块状态、设置、HUD 位置
      └─ ClientLifecycleEvents.CLIENT_STOPPING → ConfigManager.save()
```

运行期：

```
MinecraftClient.tick()
 ├─ HEAD  MinecraftClientMixin → DangoClient.onTickStart()
 │         ├─ EventBus.post(TickEvent.pre())
 │         └─ Modules.tick()  → 已启用模块的 tick()
 ├─ …原版 tick…
 └─ TAIL  MinecraftClientMixin → EventBus.post(TickEvent.post())

Keyboard.onKey(...)   → KeyboardMixin → Keybinds.onKey(key, action)
                           ├─ EventBus.post(KeyEvent)
                           ├─ ClickGUI 热键 → 打开 ClickGuiScreen
                           └─ 模块热键 → Module.toggle()

InGameHud.render(...) → InGameHudMixin(TAIL) → EventBus.post(HudRenderEvent) → HudManager.render(ctx)

ChatHud.addMessage(Text, MessageSignatureData, MessageIndicator)
                      → ChatHudMixin(HEAD) → ChatReceiveEvent（可取消）

ClientPlayNetworkHandler.sendChatMessage(String)
                      → ClientPlayNetworkHandlerMixin(HEAD)
                           ├─ 以 "." 开头 → CommandManager.dispatch（取消发送）
                           └─ 其他 → SendMessageEvent（可取消）
```

## 2. 包结构与职责

| 包 | 关键类 | 职责 |
| --- | --- | --- |
| `dev.dango` | `DangoClient` | 入口、全局事件总线 `EVENTS`、`VERSION`、tick 驱动 |
| `dev.dango.event` | `EventBus`、`events/*` | 同步事件总线；`TickEvent` `KeyEvent` `HudRenderEvent` `ChatReceiveEvent` `SendMessageEvent`，基类 `DangoEvent` |
| `dev.dango.module` | `Category` `Module` `Modules` | 分类（战斗/移动/玩家/渲染/世界/杂项，可追加）、模块基类与注册表 |
| `dev.dango.module.modules` | `AutoSprintModule` `AutoRespawnModule` | 起步模块，作为写法参照 |
| `dev.dango.setting` | `Setting<T>` `BoolSetting` `IntSetting` `DoubleSetting` `EnumSetting` `StringSetting` `Settings` | 设置模型、JSON 序列化、显示文本 |
| `dev.dango.config` | `ConfigManager` | `config/dango/config.json` 读写，损坏备份为 `config.json.broken` |
| `dev.dango.i18n` | `Lang` | 运行时多语言、回退链、格式化 |
| `dev.dango.input` | `Keybinds` | GLFW 键码 → 名称、ClickGUI 热键、模块热键分发 |
| `dev.dango.command` | `Command` `CommandContext` `CommandManager`、`commands/*` | `.` 前缀命令的注册与分发 |
| `dev.dango.gui` | `ClickGuiScreen` `HudEditorScreen` | 两个核心界面 |
| `dev.dango.hud` | `HudElement` `HudManager`、`elements/*` | HUD 元素模型与渲染调度 |
| `dev.dango.render` | `Theme` `Render2D` | 配色与 2D 绘制封装 |
| `dev.dango.addon` | `DangoAddon` `AddonContext` `Addons` `CoreAddon` | 插件 SPI 与内置插件 |
| `dev.dango.mixin` | 5 个 Mixin | 仅做「转发到内核」，不写业务逻辑 |
| `dev.dango.util` | `Chat` | 统一聊天前缀与输出 |

## 3. 事件总线

`EventBus` 是同步、非反射的：注册时给出事件类与 `Consumer`，派发时沿**事件类的父类链**查找监听者，所以可以监听 `DangoEvent` 接收全部事件。`subscribe` 返回 `Subscription`，`cancel()` 后不再接收（可重复调用）。

- 模块内用 `Module.listen(Class, Consumer)`：只在模块启用期间有效，关闭时自动取消；
- 插件用 `AddonContext.subscribe(...)`：常驻监听，直到客户端退出。

新增事件三步：在 `event/events/` 建类继承 `DangoEvent` → 在合适 Mixin 里 `DangoClient.EVENTS.post(...)` → 需要时在文档和模块中监听。

## 4. 模块生命周期

```
构造 → settings().add(...) 注册设置
  ↓ 注册进 Modules（构造期，CoreAddon 或插件）
配置加载 setEnabled(true) / 用户点击触发
  ↓
onActivate() ──► tick() 每 tick ──► onDeactivate()
  └─ 期间 listen() 的事件监听；关闭时统一取消
```

- `id` 必须小写且全局唯一（建议 `auto-sprint` 这种短横线命名）；
- `setEnabled` 与 `setKeybind` 会自动触发 `ConfigManager.save()`（加载期间自动跳过）；
- `Modules.tick()` 对单个模块的异常做了兜底：记录堆栈并自动关闭该模块，不影响其他模块；
- 模块内**不要**用静态状态保存需要随开关重置的数据，放进实例字段并在 `onDeactivate` 里清理。

## 5. 设置系统

- 每个设置属于一个模块，翻译键由 `(moduleId, settingId)` 自动推导：`dango.setting.<module>.<setting>.<name|desc>`；枚举值键为 `dango.setting.<module>.<setting>.value.<enum小写>`；
- 设置变更自动触发 `ConfigManager.save()`；
- `DoubleSetting` / `IntSetting` 带 `min/max/step`，`setQuantized` 供滑块使用；
- 插件模块同样适用上述规则。

## 6. 配置

`config/dango/config.json`（Fabric 配置目录下 `dango/`），结构：

```json
{
  "language": "zh_cn",
  "clickGuiKey": 344,
  "modules": {
    "auto-sprint": {
      "enabled": false,
      "keybind": 0,
      "settings": { "pause-while-sneaking": true, "pause-while-using-item": true }
    }
  },
  "hud": {
    "watermark": { "enabled": true, "x": 4, "y": 4 }
  }
}
```

- `keybind` 为 GLFW 键码，`0` 表示未绑定；`clickGuiKey` 默认 `344`（右 Shift）；
- 配置读取失败时会把旧文件重命名为 `config.json.broken` 并回到默认值；
- 加载中（`ConfigManager.isLoading()`）所有 `save()` 都是空操作，加载结束 `initialized=true` 后才写盘。

## 7. 命令

- 前缀固定为 `.`（`CommandManager.PREFIX`），在聊天框发送时被 `ClientPlayNetworkHandlerMixin` 拦截，**不会**发往服务器；因此不要在 2b2t 上以 `.` 开头发正常聊天；
- 命令参数按空白切分，`CommandContext.args` 拿到剩余参数；回复统一走 `ctx.reply(...)` / `ctx.error(...)`；
- 命名冲突在注册时抛异常；执行异常被捕获并回复错误信息。

## 8. HUD

- `HudElement` 自带 `id / enabled / x / y / width / height`，坐标以屏幕左上角为原点（GUI 缩放后坐标）；
- `render(ctx, tr)` 内必须调用 `setSize(w, h)`，编辑器依赖它画描边与判断命中；
- `HudManager.render` 由 `InGameHudMixin` 在 HUD 渲染 TAIL 调用；单个元素异常会被记录并自动禁用；
- HUD 位置/开关保存在配置 `hud` 段；编辑器内拖动后松手保存。

## 9. 插件

- 插件是**独立的 Fabric 模组**，在 `fabric.mod.json` 的 `entrypoints.dango` 里声明 `DangoAddon` 子类；`Addons.init()` 用 `FabricLoader.getEntrypointContainers("dango", DangoAddon.class)` 发现；
- `AddonContext` 只暴露注册方法，插件无法直接改注册表；注册时自动写入 `addonId`；
- 加载顺序：`CoreAddon` → 外部插件（Loader 顺序）；单个插件 `init` 抛异常只记录错误；
- 语言命名空间自动包含所有插件 id（`assets/<插件id>/lang/*.json`）。

详见 [plugin-api.md](plugin-api.md)。

## 10. Mixin 一览

| Mixin | 目标 | 注入点 | 作用 |
| --- | --- | --- | --- |
| `MinecraftClientMixin` | `MinecraftClient` | `tick` HEAD / TAIL | 驱动 `TickEvent` 与模块 tick |
| `KeyboardMixin` | `Keyboard` | `onKey` HEAD | 转发按键到 `Keybinds` |
| `InGameHudMixin` | `InGameHud` | `render` TAIL | 派发 `HudRenderEvent`、渲染 HUD 元素 |
| `ChatHudMixin` | `ChatHud` | `addMessage(Text, MessageSignatureData, MessageIndicator)` HEAD | 派发 `ChatReceiveEvent`（可取消） |
| `ClientPlayNetworkHandlerMixin` | `ClientPlayNetworkHandler` | `sendChatMessage` HEAD | 命令拦截、`SendMessageEvent` |

约定：Mixin 只做转发，业务写在 `module/`、`hud/` 等包里；@Inject 方法用 `dango$` 前缀；需要访问私有成员优先加 access widener（`dango.accesswidener`）。

## 11. 后续扩展点（当前留空但已预留方向）

- `render/` 下的 3D 世界渲染（ESP、轨迹、信标光束）：新开 `render/world/`，入口为世界渲染事件（需要新增 Mixin）；
- 网络包事件（收/发包监听与篡改）：参考 Meteor 的 `PacketEvent`，新增 Mixin 到 `ClientConnection`；
- 好友/名单、宏/按键脚本、代理支持；
- 与 Baritone、Litematica、Xaero 等可选模组的联动层（建议独立 `compat/` 包 + `modCompileOnly`）。
