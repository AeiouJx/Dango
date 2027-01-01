package dev.dango.util;

import dev.dango.DangoClient;
import dev.dango.i18n.Lang;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * 客户端聊天栏输出工具。所有面向玩家的提示都走这里，保证前缀与配色统一。
 */
public final class Chat {
    private Chat() {
    }

    private static Text prefix() {
        return Text.literal("[Dango] ").formatted(Formatting.LIGHT_PURPLE);
    }

    /** 带前缀的普通信息。 */
    public static void info(String message) {
        raw(prefix().copy().append(Text.literal(message).formatted(Formatting.GRAY)));
    }

    /** 带前缀的翻译信息：先按当前语言取文本，再做格式化。 */
    public static void infoKey(String key, Object... args) {
        info(Lang.get(key, args));
    }

    /** 带前缀的错误信息。 */
    public static void error(String message) {
        raw(prefix().copy().append(Text.literal(message).formatted(Formatting.RED)));
    }

    public static void errorKey(String key, Object... args) {
        error(Lang.get(key, args));
    }

    /** 不带前缀的原始消息（用于列表、调试输出）。 */
    public static void raw(Text message) {
        MinecraftClient mc = DangoClient.mc();
        if (mc.player != null) {
            mc.player.sendMessage(message, false);
        } else {
            DangoClient.LOG.info("[chat] {}", message.getString());
        }
    }
}
