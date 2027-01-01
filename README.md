# Dango

面向 [2b2t.org](https://2b2t.org) 这类无政府服务器的 Minecraft Java 版客户端模组，基于 Fabric 开发，当前支持 **Minecraft 1.21.11**。

## 功能

### 界面

- **ClickGUI**：默认按 `右 Shift` 打开。按分类浏览模块，可开关模块、调整设置（开关、滑块、枚举、文本、按键绑定）。
- **HUD 编辑器**：聊天栏输入 `.hud` 打开。拖拽移动 HUD 元素，点击元素左上角方块切换显示，`ESC` 保存退出。
- **启动界面背景**：标题界面为纯黑底并居中显示「健康游戏忠告」标准文字。

### 模块

| 模块 | 分类 | 说明 |
| --- | --- | --- |
| 自动疾跑（Auto Sprint） | 移动 | 向前移动时保持疾跑，可选择潜行或使用物品时暂停 |
| 自动重生（Auto Respawn） | 玩家 | 死亡后自动点击重生按钮 |

### HUD 元素

- 水印（名称与版本）
- 已启用模块列表
- 坐标与朝向
- 服务器延迟

### 命令

在聊天栏输入以下命令（以 `.` 开头，不会发送到服务器）：

| 命令 | 说明 |
| --- | --- |
| `.help` | 列出所有命令 |
| `.toggle <模块> [on\|off]` | 切换或设置模块开关 |
| `.modules [分类\|模块]` | 列出模块及其开关状态 |
| `.lang [语言代码]` | 查看或切换界面语言（`zh_cn`、`en_us`） |
| `.hud` | 打开 HUD 编辑器 |

### 其他

- 多语言：简体中文 / English，可在游戏内用 `.lang` 即时切换
- 配置自动保存：模块开关、按键、设置与语言保存在 `config/dango/config.json`
- 支持以独立 Fabric 模组的形式编写客户端插件（入口点 `dango`）

## 构建

环境要求：**JDK 21**、Git。Gradle 由仓库内的 wrapper 提供，无需单独安装。

```powershell
# Windows PowerShell（把 JAVA_HOME 指向你的 JDK 21 安装目录）
$env:JAVA_HOME = "<JDK21_HOME>"
.\gradlew.bat build
```

```bash
# Git Bash / Linux / macOS（把 JAVA_HOME 指向你的 JDK 21 安装目录，如 /usr/lib/jvm/java-21-openjdk）
export JAVA_HOME="<JDK21_HOME>"
./gradlew build
```

构建产物位于 `build/libs/dango-1.21.11-<version>.jar`（例如 `dango-1.21.11-0.1.0.jar`），文件名里的 `1.21.11` 是适配的 Minecraft 版本。

## 使用

1. 准备 Minecraft 1.21.11 与 Java 21，安装 Fabric Loader（`>=0.18.0`）。
2. 将 [Fabric API](https://modrinth.com/mod/fabric-api) 和构建出的 `dango-1.21.11-<version>.jar` 放入 `.minecraft/mods/`。
3. 启动游戏，进入标题画面即可看到背景与客户端生效；按 `右 Shift` 打开 ClickGUI。
4. 在聊天栏输入 `.help` 查看命令与用法。

配置文件位于 `.minecraft/config/dango/config.json`，删除后重启即可恢复默认设置。

## 免责声明

本项目仅用于学习 Minecraft 客户端开发与无政府服务器玩法研究。在多人服务器使用前请自行确认服务器规则与所在地法律法规；因使用本软件产生的一切后果由使用者自行承担。
