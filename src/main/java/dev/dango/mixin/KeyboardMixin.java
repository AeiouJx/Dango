package dev.dango.mixin;

import dev.dango.input.Keybinds;
import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 原始键盘事件转发给 {@link Keybinds}（模块热键、ClickGUI 热键、KeyEvent）。
 */
@Mixin(Keyboard.class)
public abstract class KeyboardMixin {
    @Inject(method = "onKey", at = @At("HEAD"))
    private void dango$onKey(long window, int action, KeyInput input, CallbackInfo ci) {
        Keybinds.get().onKey(input.key(), action);
    }
}
