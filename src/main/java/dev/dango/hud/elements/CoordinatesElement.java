package dev.dango.hud.elements;

import dev.dango.DangoClient;
import dev.dango.hud.HudElement;
import dev.dango.i18n.Lang;
import dev.dango.render.Render2D;
import dev.dango.render.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.Locale;

/** 坐标与朝向。 */
public final class CoordinatesElement extends HudElement {
    public CoordinatesElement() {
        super("coordinates");
    }

    @Override
    public void render(DrawContext ctx, TextRenderer tr) {
        MinecraftClient mc = DangoClient.mc();
        if (mc.player == null) {
            setSize(0, 0);
            return;
        }
        String facingName = switch (mc.player.getHorizontalFacing()) {
            case SOUTH -> "south";
            case EAST -> "east";
            case WEST -> "west";
            default -> "north";
        };
        String facing = Lang.getOr("dango.direction." + facingName, facingName);
        String text = String.format(Locale.ROOT, "%s %.1f / %.1f / %.1f · %s",
                Lang.getOr("dango.hud.coordinates.prefix", "XYZ"),
                mc.player.getX(), mc.player.getY(), mc.player.getZ(), facing);

        int width = tr.getWidth(text);
        setSize(width + 6, tr.fontHeight + 2);
        Render2D.rect(ctx, x(), y(), x() + width + 6, y() + tr.fontHeight + 2, 0x55000000);
        Render2D.text(ctx, tr, text, x() + 3, y() + 1, Theme.TEXT, false);
    }
}
