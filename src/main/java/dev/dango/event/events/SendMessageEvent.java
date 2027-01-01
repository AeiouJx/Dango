package dev.dango.event.events;

/**
 * 即将通过聊天栏发送一条非命令消息时派发，可取消（取消后不会发往服务器）。
 * 对应 {@code ClientPlayNetworkHandler.sendChatMessage(String)}。
 */
public final class SendMessageEvent extends DangoEvent {
    public final String message;
    private boolean cancelled;

    public SendMessageEvent(String message) {
        this.message = message;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }
}
