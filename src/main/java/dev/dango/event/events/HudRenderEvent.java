package dev.dango.event.events;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

/**
 * 每帧 HUD 渲染结束时派发（对应 {@code InGameHud.render} 的 TAIL）。
 * HUD 元素与需要在屏幕上叠加绘制的模块可以监听此事件。
 */
public final class HudRenderEvent extends DangoEvent {
    public final DrawContext context;
    public final RenderTickCounter tickCounter;

    public HudRenderEvent(DrawContext context, RenderTickCounter tickCounter) {
        this.context = context;
        this.tickCounter = tickCounter;
    }
}
