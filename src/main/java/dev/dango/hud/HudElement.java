package dev.dango.hud;

import dev.dango.i18n.Lang;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.Objects;

/**
 * HUD 元素基类。元素在屏幕左上角坐标系中以 (x, y) 定位，宽高由
 * {@link #render} 时通过 {@link #setSize(int, int)} 报告，供 HUD 编辑器描边与拖拽。
 */
public abstract class HudElement {
    public final String id;
    private boolean enabled = true;
    private int x = 4;
    private int y = 4;
    private int width = 60;
    private int height = 10;
    private String addonId = "dango";

    protected HudElement(String id) {
        this.id = Objects.requireNonNull(id, "id");
    }

    public String id() {
        return id;
    }

    public String addonId() {
        return addonId;
    }

    public final void bindAddon(String addonId) {
        this.addonId = Objects.requireNonNull(addonId, "addonId");
    }

    public Text name() {
        return Text.literal(Lang.getOr("dango.hud." + id + ".name", id));
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        dev.dango.config.ConfigManager.save();
    }

    public final int x() {
        return x;
    }

    public final int y() {
        return y;
    }

    public final void setX(int x) {
        this.x = x;
    }

    public final void setY(int y) {
        this.y = y;
    }

    public final int width() {
        return width;
    }

    public final int height() {
        return height;
    }

    protected final void setSize(int width, int height) {
        this.width = Math.max(0, width);
        this.height = Math.max(0, height);
    }

    /** 在 (x(), y()) 处绘制元素，并调用 setSize 报告实际占用尺寸。 */
    public abstract void render(DrawContext ctx, TextRenderer tr);
}
