package dev.dango.mixin;

import dev.dango.DangoClient;
import dev.dango.command.CommandManager;
import dev.dango.event.events.SendMessageEvent;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 拦截聊天发送：以 {@link CommandManager#PREFIX} 开头的消息作为客户端命令执行，不发给服务器；
 * 其他消息派发 SendMessageEvent，可被取消。
 */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    private void dango$onSendChatMessage(String message, CallbackInfo ci) {
        if (CommandManager.get().dispatch(message)) {
            ci.cancel();
            return;
        }
        SendMessageEvent event = DangoClient.EVENTS.post(new SendMessageEvent(message));
        if (event.isCancelled()) ci.cancel();
    }
}
