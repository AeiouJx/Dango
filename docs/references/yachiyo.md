# YachiyoC

- 来源：YachiyoC（公开开源项目）
- 游戏版本：Minecraft `1.21.11`（`main` / `制作与测试` 分支，日常开发在 `制作与测试`）
- 规模：约 410 个 Java 文件，107 个 Mixin；另有原生 C 代码（`src/main/native/menu_video.c`，菜单视频背景）
- 构建：Gradle 9.2.0 wrapper、Loom `1.15.5`、Yarn `1.21.11+build.6`、Loader `0.18.2`、Fabric API `0.141.6+1.21.11`、Java 21、GPL-3.0-only
- 可选依赖：`libs/baritone-meteor-1.21.11.jar`（附 LICENSE/NOTICE，compileOnly）
- 文档：`README.md`、`docs/map-art.md`、`docs/schematic-printer.md`、`docs/elytra-control.md`、`开发指南_精简.md`、`开发日志_精简.md`、`AGENTS.md`（分支使用规范）

## 定位

面向生存/无政府服务器的 1.21.11 客户端：地图画工具、投影打印（Litematica 联动）、自动填充、鞘翅寻找与控制、自动进食、HUD 编辑器，以及一些渲染玩具（激光眼、手部气球、名称标签、神龟徽章、HIM 彩蛋）。

## 结构速览

```
dev/yachiyoc/
├── YachiyoC.java        入口
├── combat/              战斗相关
├── command/             命令（--him、--clickgui 等）
├── config/              配置
├── easteregg/           彩蛋
├── hud/ + hud/element/  HUD 系统与元素、HudEditorScreen
├── item/                物品工具
├── mixin/               107 个 Mixin
├── module/ + impl/ + setting/  模块与设置
├── net/                 网络/数据包相关
├── platform/            对 MC 内部（字体管理等）的访问层
├── render/              3D 渲染（balloon、esp、v1_21_11 具体版本实现）
├── rotation/            旋转（静默旋转等）
└── ui/                  Theme、Render2D、Text2D、动画、控件（颜色选择、枚举下拉、字体下拉）、主页/加载/菜单视频/月亮等界面
```

`gradle.properties` 把 Loom 版本也写在属性里（`loom_version=1.15.5`），与 Dango 当前配置一致。

## 值得借鉴

1. **1.21.11 界面实测写法**：`HudEditorScreen` 展示 1.21.11 的 `Screen` 新签名与交互方式：`mouseClicked(Click click, boolean doubled)`、`mouseDragged(Click click, double, double)`、`mouseReleased(Click click)`、`keyPressed(KeyInput input)`、`renderBackground(DrawContext, int, int, float)`、`close()`、`removed()`、`shouldPause()`。Dango 的界面骨架按此核对过接口。
2. **渲染与 UI 层分离**：`ui/render/Render2D`、`Text2D`、`Theme` 与控件类独立成层，业务界面只组合控件；Dango 的 `render/Render2D` + `Theme` 是这一思路的极简版，后续做圆角、动画、自定义字体可直接参考其实现（`ui/anim`、`ui/widget`）。
3. **HUD 编辑体验**：可拖动的编辑器条、右键增删元素、设置面板悬浮窗、元素与锚点；适合作为 Dango HUD 编辑器第二阶段的功能清单。
4. **版本适配代码分目录**：`render/v1_21_11` 明确隔离版本相关实现；Dango 跨游戏版本时也应按版本隔离 Mixin/渲染细节。
5. **可选依赖的礼貌做法**：`libs/` 下附 `Baritone-LICENSE`/`Baritone-NOTICE.txt`，`fabric.mod.json` 用 `suggests` 声明联动模组。
6. **工程纪律**：`AGENTS.md` 规定分支使用（日常在 `制作与测试`，测试通过且用户确认后才合 `main`），README 和 docs 用表格列功能，每项功能有独立文档。

## 不建议照搬

- 原生 C 视频背景、自定义外部字体加载：依赖平台细节，维护成本高，Dango 当前不需要；
- 107 个 Mixin 的大量局部注入（结构、末地、容器等）：很多是针对具体功能的补丁，移植到新版本代价大，用到哪个再搬哪个；
- 把大量功能塞进单一客户端：Yachiyo 已经出现"一个仓库什么都做"的膨胀，Dango 计划把大型功能拆成插件。

## 对 Dango 的启示

- 同为 1.21.11 + Loom 1.15.5，遇到 `DrawContext`/`Screen`/Mixin 报错，先来这里找现成写法；
- 自动进食、自动找鞘翅、HUD 编辑器等功能的交互设计可直接参考它的功能文档；
- 配置与语言它主要走原版 `Text.translatable` + 资源文件，Dango 选择了自带 `Lang` 以获得运行期切换能力，两者取舍不同但可共存（原版物品名仍走原版翻译）。
