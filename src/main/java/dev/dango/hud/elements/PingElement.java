package dev.dango.hud.elements;

import dev.dango.DangoClient;
import dev.dango.hud.HudElement;
import dev.dango.i18n.Lang;
import dev.dango.render.Render2D;
import dev.dango.render.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

/** 当前服务器延迟。 */
public final class PingElement extends HudElement {
    public PingElement() {
        super("ping");
    }

    @Override
    public void render(DrawContext ctx, TextRenderer tr) {
        MinecraftClient mc = DangoClient.mc();
        if (mc.player == null || mc.getNetworkHandler() == null) {
            setSize(0, 0);
            return;
        }
        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        int ping = entry != null ? entry.getLatency() : 0;
        String text = Lang.get("dango.hud.ping.format", ping);

        int width = tr.getWidth(text);
        setSize(width + 6, tr.fontHeight + 2);
        Render2D.rect(ctx, x(), y(), x() + width + 6, y() + tr.fontHeight + 2, 0x55000000);
        Render2D.text(ctx, tr, text, x() + 3, y() + 1, Theme.TEXT, false);
    }
}
