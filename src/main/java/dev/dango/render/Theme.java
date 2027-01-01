package dev.dango.render;

/**
 * Dango 界面配色（团子主题：暖黑底 + 樱粉强调色）。颜色均为 ARGB。
 */
public final class Theme {
    private Theme() {
    }

    /** 全屏半透明遮罩（打开界面时压暗游戏画面）。 */
    public static final int BACKDROP = 0x66000000;

    /** 主窗口背景。 */
    public static final int WINDOW = 0xF5161114;
    /** 标题栏。 */
    public static final int HEADER = 0xFF1E171A;
    /** 侧栏/面板背景。 */
    public static final int PANEL = 0xFF1A1417;
    /** 普通行悬停。 */
    public static final int ROW_HOVER = 0xFF2A2024;
    /** 选中行。 */
    public static final int ROW_SELECTED = 0x33FF8FA8;
    /** 滑块轨道 / 关闭状态的开关。 */
    public static final int TRACK = 0xFF33272B;
    /** 边框与分隔线。 */
    public static final int OUTLINE = 0xFF3A2C31;
    /** 主强调色（樱粉）。 */
    public static final int ACCENT = 0xFFFF8FA8;
    /** 次级强调色。 */
    public static final int ACCENT_DIM = 0xFFB85F72;
    /** 正文。 */
    public static final int TEXT = 0xFFF7EFEA;
    /** 次要文字。 */
    public static final int TEXT_DIM = 0xFF9C8D91;
    /** 成功 / 启用提示。 */
    public static final int OK = 0xFF8FD6A8;
    /** 错误提示。 */
    public static final int ERROR = 0xFFFF7B7B;

    public static int withAlpha(int argb, float alpha) {
        float a = Math.max(0.0F, Math.min(1.0F, alpha));
        int na = (int) (((argb >>> 24) & 0xFF) * a);
        return (na << 24) | (argb & 0xFFFFFF);
    }
}
