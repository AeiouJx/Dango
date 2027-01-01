package dev.dango.render;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/**
 * 2D 渲染工具：对 {@link DrawContext} 的薄封装，统一界面层的绘制入口。
 * 后续的 3D 世界渲染辅助（ESP、轨迹、信标光束等）放在同包的独立类中。
 */
public final class Render2D {
    private Render2D() {
    }

    public static void rect(DrawContext ctx, int x1, int y1, int x2, int y2, int argb) {
        if (x2 <= x1 || y2 <= y1) return;
        ctx.fill(x1, y1, x2, y2, argb);
    }

    public static void outline(DrawContext ctx, int x1, int y1, int x2, int y2, int argb) {
        if (x2 <= x1 || y2 <= y1) return;
        rect(ctx, x1, y1, x2, y1 + 1, argb);
        rect(ctx, x1, y2 - 1, x2, y2, argb);
        rect(ctx, x1, y1 + 1, x1 + 1, y2 - 1, argb);
        rect(ctx, x2 - 1, y1 + 1, x2, y2 - 1, argb);
    }

    /** 左侧竖条（强调条）。 */
    public static void accentBar(DrawContext ctx, int x, int y1, int height, int argb) {
        rect(ctx, x, y1, x + 2, y1 + height, argb);
    }

    public static void text(DrawContext ctx, TextRenderer tr, String text, int x, int y, int argb, boolean shadow) {
        ctx.drawText(tr, text, x, y, argb, shadow);
    }

    public static void text(DrawContext ctx, TextRenderer tr, Text text, int x, int y, int argb, boolean shadow) {
        ctx.drawText(tr, text, x, y, argb, shadow);
    }

    public static void textCentered(DrawContext ctx, TextRenderer tr, String text, int centerX, int y, int argb, boolean shadow) {
        ctx.drawText(tr, text, centerX - tr.getWidth(text) / 2, y, argb, shadow);
    }

    public static void textCentered(DrawContext ctx, TextRenderer tr, Text text, int centerX, int y, int argb, boolean shadow) {
        ctx.drawText(tr, text, centerX - tr.getWidth(text) / 2, y, argb, shadow);
    }

    /** 在矩形内垂直居中绘制一行文字。 */
    public static void textCenteredInRect(DrawContext ctx, TextRenderer tr, String text, int x1, int y1, int x2, int y2, int argb, boolean shadow) {
        int tx = (x1 + x2 - tr.getWidth(text)) / 2;
        int ty = (y1 + y2 - tr.fontHeight) / 2 + 1;
        ctx.drawText(tr, text, tx, ty, argb, shadow);
    }

    public static void textRight(DrawContext ctx, TextRenderer tr, String text, int rightX, int y, int argb, boolean shadow) {
        ctx.drawText(tr, text, rightX - tr.getWidth(text), y, argb, shadow);
    }

    /** 水平进度条（进度 0..1）。 */
    public static void bar(DrawContext ctx, int x1, int y1, int x2, int y2, float progress, int trackColor, int fillColor) {
        rect(ctx, x1, y1, x2, y2, trackColor);
        int w = Math.round((x2 - x1) * Math.max(0.0F, Math.min(1.0F, progress)));
        if (w > 0) rect(ctx, x1, y1, x1 + w, y2, fillColor);
    }
}
