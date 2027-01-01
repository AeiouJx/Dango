package dev.dango.hud.elements;

import dev.dango.DangoClient;
import dev.dango.hud.HudElement;
import dev.dango.render.Render2D;
import dev.dango.render.Theme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** 左上角水印：Dango v版本号。 */
public final class WatermarkElement extends HudElement {
    public WatermarkElement() {
        super("watermark");
    }

    @Override
    public void render(DrawContext ctx, TextRenderer tr) {
        String name = DangoClient.NAME;
        String version = "v" + DangoClient.VERSION;
        int nameWidth = tr.getWidth(name);
        int width = nameWidth + 3 + tr.getWidth(version);
        setSize(width, tr.fontHeight);
        Render2D.text(ctx, tr, name, x(), y(), Theme.ACCENT, true);
        Render2D.text(ctx, tr, version, x() + nameWidth + 3, y(), Theme.TEXT_DIM, true);
    }
}
