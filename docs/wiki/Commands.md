# 命令文档

Dango 的命令都在客户端本地解析执行：在聊天栏输入以 `.` 开头的消息后，由 `ClientPlayNetworkHandlerMixin` 拦截处理并取消发送，**不会发往服务器**。命令前缀固定为 `.`（`CommandManager.PREFIX`），这也是与其他客户端/插件共存时需要注意的冲突点。

> 命令的帮助文本、参数提示与报错信息都在 `assets/dango/lang/{zh_cn,en_us}.json` 的 `dango.command.*` 键下，随语言切换同步变化；本页按 `zh_cn` 文案记录。

## 1. 命令一览

| 命令 | 别名 | 用法 | 说明 |
| --- | --- | --- | --- |
| `.help` | — | `.help` | 列出全部已注册命令（含用法与简介） |
| `.toggle` | `.t` | `.toggle <模块> [on\|off]` | 切换模块开关，或直接设为 on/off（也接受 true/false、1/0） |
| `.modules` | `.mods` | `.modules [分类\|模块]` | 不带参数列出全部分类与模块状态；带模块 id 显示详情；带分类 id 列出该分类 |
| `.lang` | `.language` | `.lang [语言代码]` | 查看当前语言与可用语言，或切换到 `zh_cn` / `en_us` |
| `.hud` | — | `.hud` | 打开 HUD 编辑器（拖拽移动、点击左上角方块开关、ESC 保存） |

模块 id 见下表（均为小写短横线）：

| 模块 id | 中文名 | 分类 |
| --- | --- | --- |
| `auto-sprint` | 自动疾跑 | 移动（`movement`） |
| `auto-respawn` | 自动重生 | 玩家（`player`） |

分类 id：`combat`、`movement`、`player`、`render`、`world`、`misc`。

## 2. 命令行为细节

### `.help`

- 输出标题：`Dango 命令（前缀 .，共 N 个）：`
- 随后逐行输出 `.<id> <参数提示> — <简介>`；别名不单独列出。

### `.toggle <模块> [on|off]`

- 只给模块名：切换当前开关（等价于在 ClickGUI 中点击模块或按模块热键）。
- 第二个参数：`on` / `true` / `1` 开启，`off` / `false` / `0` 关闭，大小写不敏感；其他值报参数错误。
- 找不到模块时提示 `未找到模块：<参数>`。

### `.modules [分类|模块]`

- 无参数：按分类列出启用的模块，`●` 表示已开启、`○` 表示已关闭，形如 `● 自动疾跑 (auto-sprint)`。
- 参数是模块 id：输出 `<名称> (<id>) · 分类 <分类> · 已开启/已关闭`。
- 参数是分类 id：只列出该分类下的模块（空分类不输出）。

### `.lang [语言代码]`

- 无参数：输出 `当前语言：<名称> (<代码>)；可用语言：...`。
- `zh_cn` / `en_us`：切换语言并立即保存配置；不支持的语言会报错且不切换。
- 语言文件缺失的键会先回退 `en_us`，再回退默认值，详见 [i18n.md](I18n.md)。

### `.hud`

- 在客户端主线程打开 `HudEditorScreen`；编辑过程中的位置与开关在关闭编辑器时写入配置。

## 3. 快捷键

| 按键 | 作用 |
| --- | --- |
| `右 Shift`（可在 `Keybinds` 中修改） | 打开/关闭 ClickGUI（仅在没有其他界面打开时生效） |
| 模块热键 | 在没有界面打开时切换对应模块；在 ClickGUI 设置面板里点击「按键」后按新键绑定，ESC 取消 |

## 4. 新增命令

1. 在 `src/main/java/dev/dango/command/commands/` 新建类，继承 `Command`，实现 `run(CommandContext ctx)`；构造参数传 id 和别名。
2. 在 `CoreAddon.init()` 里通过 `context.command(new XxxCommand())` 注册（插件在自己的 `DangoAddon.init(ctx)` 中注册，id 不要与内置命令冲突）。
3. 在 `zh_cn.json` 与 `en_us.json` 同时补充：
   - `dango.command.<id>.desc`（`.help` 中显示的简介）
   - `dango.command.<id>.usage`（参数提示，可省略）
   - 命令输出与报错所用到的 `dango.command.*` 键
4. 纯参数解析逻辑抽成无 Minecraft 依赖的方法并补 JUnit 测试；`./gradlew test build` 与 `runClient` 验证后按 [Workflow.md](Workflow.md) 合并。

```java
public final class PingCommand extends Command {
    public PingCommand() {
        super("ping", "p");
    }

    @Override
    public void run(CommandContext ctx) {
        ctx.reply("dango.command.ping.result", /* 数值 */ 0);
    }
}
```

> 不要在命令里直接向服务器发消息或修改世界状态；`CommandContext.reply/error/info` 只向本地聊天栏输出。
