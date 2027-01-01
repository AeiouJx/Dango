package dev.dango.mixin;

import dev.dango.DangoClient;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 客户端 tick 钩子：tick 开头派发 TickEvent.Pre 并驱动模块 tick，结尾派发 TickEvent.Post。
 */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void dango$onTickStart(CallbackInfo ci) {
        DangoClient.onTickStart();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void dango$onTickEnd(CallbackInfo ci) {
        DangoClient.onTickEnd();
    }
}
