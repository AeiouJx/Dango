package dev.dango.hud.elements;

import dev.dango.hud.HudElement;
import dev.dango.module.Module;
import dev.dango.module.Modules;
import dev.dango.render.Render2D;
import dev.dango.render.Theme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** 已启用模块列表（ArrayList 风格）。没有启用模块时不显示。 */
public final class ActiveModulesElement extends HudElement {
    public ActiveModulesElement() {
        super("active-modules");
    }

    @Override
    public void render(DrawContext ctx, TextRenderer tr) {
        List<Module> active = new ArrayList<>();
        for (Module m : Modules.get().all()) {
            if (m.isEnabled()) active.add(m);
        }
        if (active.isEmpty()) {
            setSize(0, 0);
            return;
        }

        int lineHeight = tr.fontHeight + 3;
        int width = 0;
        for (Module m : active) {
            width = Math.max(width, 8 + tr.getWidth(m.name()));
        }
        int height = active.size() * lineHeight;
        setSize(width + 4, height);

        int rowY = y();
        for (Module m : active) {
            Text name = m.name();
            int textWidth = tr.getWidth(name);
            Render2D.rect(ctx, x(), rowY, x() + textWidth + 8, rowY + lineHeight, 0x55000000);
            Render2D.accentBar(ctx, x(), rowY, lineHeight, Theme.ACCENT);
            Render2D.text(ctx, tr, name, x() + 6, rowY + 1, Theme.TEXT, false);
            rowY += lineHeight;
        }
    }
}
