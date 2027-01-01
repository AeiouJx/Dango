package dev.dango.mixin;

import dev.dango.render.TitleBackdrop;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 启动界面背景：在原版全景背景（{@code renderPanoramaBackground}）绘制之后覆盖上
 * 纯黑底 + 居中《健康游戏忠告》文字；标题 Logo、版本号、按钮等仍按原版顺序绘制在最上层。
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Inject(
            method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/TitleScreen;renderPanoramaBackground(Lnet/minecraft/client/gui/DrawContext;F)V",
                    shift = At.Shift.AFTER
            )
    )
    private void dango$drawTitleBackdrop(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TitleBackdrop.render(context);
    }
}
