package dev.dango.mixin;

import dev.dango.DangoClient;
import dev.dango.event.events.HudRenderEvent;
import dev.dango.hud.HudManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * HUD 渲染钩子：原版 HUD 渲染结束后派发 HudRenderEvent，并绘制 Dango 的 HUD 元素。
 */
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void dango$onRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        DangoClient.EVENTS.post(new HudRenderEvent(context, tickCounter));
        HudManager.get().render(context);
    }
}
