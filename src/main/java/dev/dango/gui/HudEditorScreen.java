package dev.dango.gui;

import dev.dango.config.ConfigManager;
import dev.dango.hud.HudElement;
import dev.dango.hud.HudManager;
import dev.dango.i18n.Lang;
import dev.dango.render.Render2D;
import dev.dango.render.Theme;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * HUD 编辑器：半透明遮罩下直接拖拽 HUD 元素，点元素左上角的小方块切换开关，ESC 保存退出。
 * 元素本身由游戏 HUD 正常绘制，本界面只叠加描边与提示。
 */
public final class HudEditorScreen extends Screen {
    private HudElement dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudEditorScreen() {
        super(Text.literal("Dango HUD"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x44000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);

        List<HudElement> elements = HudManager.get().all();
        for (HudElement element : elements) {
            int x1 = element.x() - 3;
            int y1 = element.y() - 3;
            int x2 = element.x() + Math.max(element.width(), 40) + 3;
            int y2 = element.y() + Math.max(element.height(), 10) + 3;

            boolean hover = mouseX >= x1 && mouseX < x2 && mouseY >= y1 && mouseY < y2;
            int outlineColor = element.isEnabled()
                    ? (hover || element == dragging ? Theme.ACCENT : Theme.ACCENT_DIM)
                    : Theme.OUTLINE;
            Render2D.outline(ctx, x1, y1, x2, y2, outlineColor);

            // 左上角开关方块
            int boxX1 = x1 - 12;
            int boxY1 = y1;
            Render2D.rect(ctx, boxX1, boxY1, boxX1 + 9, boxY1 + 9,
                    element.isEnabled() ? Theme.ACCENT : Theme.TRACK);
            Render2D.outline(ctx, boxX1, boxY1, boxX1 + 9, boxY1 + 9, Theme.OUTLINE);

            // 拖动/关闭时在元素下方显示名称
            if (hover || element == dragging) {
                Render2D.text(ctx, textRenderer, element.name(), x1, y2 + 3, Theme.TEXT_DIM, true);
            }
        }

        // 顶部提示条
        String hint = Lang.get("dango.hud.editor.hint");
        int hintWidth = textRenderer.getWidth(hint);
        Render2D.rect(ctx, 8, 8, 8 + hintWidth + 16, 8 + textRenderer.fontHeight + 12, Theme.WINDOW);
        Render2D.outline(ctx, 8, 8, 8 + hintWidth + 16, 8 + textRenderer.fontHeight + 12, Theme.OUTLINE);
        Render2D.text(ctx, textRenderer, hint, 16, 14, Theme.TEXT, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return true;
        int mx = (int) click.x();
        int my = (int) click.y();

        List<HudElement> elements = HudManager.get().all();
        for (int i = elements.size() - 1; i >= 0; i--) {
            HudElement element = elements.get(i);
            int x1 = element.x() - 3;
            int y1 = element.y() - 3;
            int x2 = element.x() + Math.max(element.width(), 40) + 3;
            int y2 = element.y() + Math.max(element.height(), 10) + 3;

            // 开关方块
            int boxX1 = x1 - 12;
            if (mx >= boxX1 && mx < boxX1 + 9 && my >= y1 && my < y1 + 9) {
                element.setEnabled(!element.isEnabled());
                return true;
            }
            if (mx >= x1 && mx < x2 && my >= y1 && my < y2) {
                dragging = element;
                dragOffsetX = mx - element.x();
                dragOffsetY = my - element.y();
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (dragging != null) {
            int nx = (int) click.x() - dragOffsetX;
            int ny = (int) click.y() - dragOffsetY;
            nx = Math.max(0, Math.min(Math.max(0, width - dragging.width()), nx));
            ny = Math.max(0, Math.min(Math.max(0, height - dragging.height()), ny));
            dragging.setX(nx);
            dragging.setY(ny);
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging != null) {
            dragging = null;
            ConfigManager.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() {
        ConfigManager.save();
        super.removed();
    }
}
