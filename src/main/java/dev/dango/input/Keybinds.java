package dev.dango.input;

import dev.dango.DangoClient;
import dev.dango.config.ConfigManager;
import dev.dango.event.events.KeyEvent;
import dev.dango.gui.ClickGuiScreen;
import dev.dango.module.Module;
import dev.dango.module.Modules;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

/**
 * 全局按键调度：ClickGUI 热键与各模块的开关热键。在没有任何界面打开时生效。
 */
public final class Keybinds {
    public static final int NONE = 0;

    private static final Keybinds INSTANCE = new Keybinds();

    private int clickGuiKey = GLFW.GLFW_KEY_RIGHT_SHIFT;

    private Keybinds() {
    }

    public static Keybinds get() {
        return INSTANCE;
    }

    public int clickGuiKey() {
        return clickGuiKey;
    }

    public void setClickGuiKey(int key) {
        this.clickGuiKey = Math.max(0, key);
        ConfigManager.save();
    }

    /** 由 KeyboardMixin 在每次原始按键事件时调用。 */
    public void onKey(int key, int action) {
        DangoClient.EVENTS.post(new KeyEvent(key, action));
        if (action != GLFW.GLFW_PRESS) return;

        MinecraftClient mc = DangoClient.mc();
        if (mc.currentScreen != null) return;

        if (clickGuiKey != NONE && key == clickGuiKey) {
            mc.setScreen(new ClickGuiScreen());
            return;
        }
        if (mc.player == null) return;

        for (Module module : Modules.get().all()) {
            if (module.getKeybind() != NONE && module.getKeybind() == key) {
                module.toggle();
                return;
            }
        }
    }

    /** 将 GLFW 键码转换为可读名称（用于界面显示）。 */
    public static String keyName(int key) {
        if (key <= 0) return "-";
        try {
            int scancode = GLFW.glfwGetKeyScancode(key);
            String name = GLFW.glfwGetKeyName(key, scancode);
            if (name != null && !name.isBlank()) return name.toUpperCase(Locale.ROOT);
        } catch (Throwable ignored) {
            // GLFW 尚未初始化或平台不支持时退回键码
        }
        return "KEY " + key;
    }
}
