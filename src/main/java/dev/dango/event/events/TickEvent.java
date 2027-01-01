package dev.dango.event.events;

/**
 * 客户端 tick 事件，每 tick 派发两次：tick 逻辑开始前（pre）与结束后（post）。
 * 在事件之间，{@code Modules.tick()} 会驱动所有已启用模块的 {@code tick()}。
 */
public final class TickEvent extends DangoEvent {
    public final boolean pre;

    private TickEvent(boolean pre) {
        this.pre = pre;
    }

    public static TickEvent pre() {
        return new TickEvent(true);
    }

    public static TickEvent post() {
        return new TickEvent(false);
    }
}
