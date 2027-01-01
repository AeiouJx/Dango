package dev.dango.hud;

import dev.dango.DangoClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * HUD 元素注册表与渲染调度。
 */
public final class HudManager {
    private static final HudManager INSTANCE = new HudManager();

    private final Map<String, HudElement> elements = new LinkedHashMap<>();

    private HudManager() {
    }

    public static HudManager get() {
        return INSTANCE;
    }

    public synchronized void register(HudElement element) {
        String id = element.id().toLowerCase(Locale.ROOT);
        if (!id.equals(element.id())) {
            throw new IllegalArgumentException("HUD element id must be lowercase: " + element.id());
        }
        if (elements.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate HUD element id: " + id);
        }
        elements.put(id, element);
    }

    public HudElement get(String id) {
        return elements.get(id.toLowerCase(Locale.ROOT));
    }

    public List<HudElement> all() {
        return Collections.unmodifiableList(new ArrayList<>(elements.values()));
    }

    public List<HudElement> enabled() {
        List<HudElement> result = new ArrayList<>();
        for (HudElement e : elements.values()) {
            if (e.isEnabled()) result.add(e);
        }
        return result;
    }

    /** 由 HudRenderEvent 调用：绘制所有已启用的元素。 */
    public void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer tr = mc.textRenderer;
        for (HudElement element : elements.values()) {
            if (!element.isEnabled()) continue;
            try {
                element.render(ctx, tr);
            } catch (Exception e) {
                DangoClient.LOG.error("HUD element '{}' threw while rendering, disabling it", element.id(), e);
                element.setEnabled(false);
            }
        }
    }

    public void clear() {
        elements.clear();
    }
}
