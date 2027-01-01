# 界面与渲染

## 1. 设计语言（团子主题）

配色集中在 `dev.dango.render.Theme`（ARGB），新界面请直接引用，不要另写魔法数字：

| 常量 | 值 | 用途 |
| --- | --- | --- |
| `WINDOW` | `0xF5161114` | 主窗口暖黑底 |
| `HEADER` | `0xFF1E171A` | 标题栏 |
| `PANEL` | `0xFF1A1417` | 侧栏、设置面板 |
| `ROW_HOVER` | `0xFF2A2024` | 悬停行 |
| `ROW_SELECTED` | `0x33FF8FA8` | 选中行（樱粉 20% 透明） |
| `ACCENT` | `0xFFFF8FA8` | 樱粉强调色：标题、选中条、启用状态、滑块填充 |
| `ACCENT_DIM` | `0xFFB85F72` | 次要强调：数值文字、编辑器描边 |
| `OUTLINE` | `0xFF3A2C31` | 边框、分隔线 |
| `TRACK` | `0xFF33272B` | 滑块轨道、关闭状态的开关、未启用的圆点 |
| `TEXT` / `TEXT_DIM` | `0xFFF7EFEA` / `0xFF9C8D91` | 正文 / 次要文字 |
| `OK` / `ERROR` | `0xFF8FD6A8` / `0xFFFF7B7B` | 开启状态 / 错误 |
| `BACKDROP` | `0x66000000` | 打开界面时的全屏压暗遮罩 |

排版约定（GUI 缩放坐标）：

- 字号用原版字体；标题栏高 30，侧栏行高 24，模块行高 20，行内文字垂直居中；
- 窗口最大 560×360、最小 360×220，居中显示；圆角未启用（纯矩形，避免依赖着色器）；
- 需要强调选中状态时用「行底色 + 左侧 2px 强调条」（`Render2D.accentBar`），不要只改文字颜色。

## 2. Render2D

`dev.dango.render.Render2D` 是界面层唯一的绘制入口（后续换字体、加圆角、加动画只改这里）：

| 方法 | 说明 |
| --- | --- |
| `rect(ctx, x1, y1, x2, y2, argb)` | 实心矩形（空尺寸自动忽略） |
| `outline(ctx, x1, y1, x2, y2, argb)` | 1px 描边 |
| `accentBar(ctx, x, y1, height, argb)` | 左侧 2px 竖条 |
| `text(ctx, tr, String/Text, x, y, argb, shadow)` | 单行文本（左上对齐） |
| `textCentered(ctx, tr, text, centerX, y, argb, shadow)` | 水平居中 |
| `textCenteredInRect(ctx, tr, text, x1, y1, x2, y2, argb, shadow)` | 矩形内居中（按钮用） |
| `textRight(ctx, tr, text, rightX, y, argb, shadow)` | 右对齐 |
| `bar(ctx, x1, y1, x2, y2, progress, track, fill)` | 进度条 / 滑块轨道 |

底层都是 `DrawContext.fill` 与 `DrawContext.drawText(TextRenderer, ...)`。1.21.6+ 引入了 `GuiRenderer` 渲染状态机制，`DrawContext` 的即时绘制仍然可用；若后续要做自定义着色器（圆角、模糊、渐变标题栏），需要研究 `RenderPipelines` / `GuiElementRenderState`，参考 Yachiyo 的 `ui/render/` 与 Meteor 的 `gui/renderer/`。

## 3. ClickGUI（`ClickGuiScreen`）

布局（随窗口宽度自适应）：

```
┌────────────────────────────────────────────────────────────┐
│ ▎Dango v0.1.0                                   [ HUD ]    │ 30
├──────────┬─────────────────┬───────────────────────────────┤
│ 分类列表  │ 模块列表         │ 设置面板                       │
│ 94px     │ 150px           │ 余下宽度                       │
│ 行高 24  │ 行高 20，可滚动  │ 标题+描述 / 按键行 / 设置行     │
└──────────┴─────────────────┴───────────────────────────────┘
```

交互：

| 操作 | 效果 |
| --- | --- |
| 滚轮悬停模块列表 | 上下滚动（每格 20px） |
| 左键模块行 | 选中并切换开关 |
| 右键模块行 | 仅选中查看设置 |
| 布尔设置行 | 点击切换开关 |
| 枚举设置行 | 点击循环切换取值 |
| 数值设置行 | 点击/拖动滑条，按 `step` 吸附 |
| 「按键」行 | 点击进入绑定，按任意键完成；ESC 取消 |
| 窗口外左键 / ESC | 关闭并保存 |
| 右上角 HUD | 切换到 HUD 编辑器 |

实现要点：

- 每帧 `render` 重建 `hits` 命中列表（矩形 + 回调），`mouseClicked` 从后往前检测，避免在点击代码里重复写布局计算；
- 窗口尺寸在 `init()` 计算（屏幕尺寸变化时原版会重新调用 `init`）；
- 数值滑块拖拽状态 `dragSlider`，`mouseDragged` 按鼠标 X 与滑条范围比例换算为取值；
- `removed()` 里 `ConfigManager.save()`（模块设置切换已经即时保存，这里是兜底）。

## 4. HUD 编辑器（`HudEditorScreen`）

- 半透明遮罩（`0x44000000`）保留游戏画面，HUD 元素仍由 `HudManager` 在游戏 HUD 层正常绘制；
- 编辑器只叠加：每个元素的描边（启用为粉色，禁用为灰色）、左上角 9×9 开关方块、悬停/拖动时元素名、顶部提示条；
- 左键拖元素移动（限制在屏幕内），松手保存；点开关方块切换启用；ESC 关闭并保存；
- 元素未启用时 HUD 层不绘制，但编辑器依旧按上次记录的 `width/height` 显示轮廓（禁用元素过小时按 40×10 处理）。

## 5. 新界面的写法（1.21.11 签名）

1.21.11（Yarn）的 `Screen` 输入回调已与旧版本不同，新界面请使用：

```java
public final class MyScreen extends Screen {
    public MyScreen() { super(Text.literal("My Screen")); }

    @Override protected void init() { /* 计算布局 */ }
    @Override public boolean shouldPause() { return false; }               // 默认暂停单人游戏，客户端界面通常不需要

    @Override public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, Theme.BACKDROP);
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        // 用 Render2D 绘制；textRenderer 是 Screen 自带字段
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) { /* click.x() y() button() */ }
    @Override public boolean mouseDragged(Click click, double dx, double dy) { }
    @Override public boolean mouseReleased(Click click) { }
    @Override public boolean mouseScrolled(double mx, double my, double h, double v) { }
    @Override public boolean keyPressed(KeyInput input) { /* input.key() */ }
    @Override public void removed() { ConfigManager.save(); super.removed(); }
}
```

要点：

- `Click`（`net.minecraft.client.gui.Click`）封装了坐标与按键：`x()`、`y()`、`button()`；
- 键盘回调参数是 `KeyInput`：`key()`、`scancode()`、`modifiers()`；
- 关闭界面用 `close()`；`removed()` 在界面被替换或关闭时都会调用，用于保存与清理；
- 文字输入需要额外处理 `charTyped(CharInput)` 或直接让用户用聊天框/命令输入（骨架里没有文本输入框控件，后续需要时再做 `TextBoxWidget` 封装）。

## 6. 3D 世界渲染（规划）

当前只做了屏幕 2D 层。世界空间渲染（ESP、Tracers、方框、光束、轨迹）建议单独建 `dev.dango.render.world`：

- 新增 `WorldRenderEvent`（含 `WorldRenderContext` 风格的矩阵/相机信息）与对应 Mixin（参考 Meteor 的 `WorldRendererMixin` / `GameRendererMixin` 在 1.21.11 的写法）；
- 1.21.11 的渲染管线（`RenderPipelines`、`BufferBuilder`、`VertexConsumerProvider`）与旧版本差异大，直接对照 Meteor 1.21.11 的实现移植成本最低；
- 渲染开关建议做成模块设置，默认全部关闭，避免无谓开销。

## 7. 国际化与布局

- 界面文字全部通过 `Lang` 获取，不要把像素宽度写死给文字；宽度用 `textRenderer.getWidth(...)` 动态计算（例如按钮、描边、开关）；
- 中英文长度差异较大，按钮/提示条按文本宽度自适应（HUD 编辑器提示条就是按宽度计算的）；
- 以后有真正需要输入文字的控件（搜索框、好友名）再引入 `TextFieldWidget`，它同样使用 1.21.11 的 `Click` / `KeyInput` 签名。
