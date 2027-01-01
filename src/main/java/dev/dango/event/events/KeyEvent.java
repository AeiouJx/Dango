package dev.dango.event.events;

/**
 * 键盘原始按键事件（在 {@code Keyboard.onKey} 处派发，先于界面的按键处理）。
 * {@code action} 取 GLFW 常量：GLFW_PRESS / GLFW_RELEASE / GLFW_REPEAT。
 */
public final class KeyEvent extends DangoEvent {
    public final int key;
    public final int action;

    public KeyEvent(int key, int action) {
        this.key = key;
        this.action = action;
    }
}
