package dev.dango.event.events;

import net.minecraft.text.Text;

/**
 * 收到聊天栏消息（包括系统消息与玩家消息）时派发，可取消（取消后该消息不会显示）。
 * 对应 {@code ChatHud.addMessage(Text, MessageSignatureData, MessageIndicator)}。
 */
public final class ChatReceiveEvent extends DangoEvent {
    public final Text message;
    private boolean cancelled;

    public ChatReceiveEvent(Text message) {
        this.message = message;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }
}
