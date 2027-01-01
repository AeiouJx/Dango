package dev.dango.command;

import dev.dango.util.Chat;
import net.minecraft.text.Text;

/**
 * 命令执行上下文：已按空白切分好的参数，以及统一的回复入口。
 */
public final class CommandContext {
    public final String[] args;

    CommandContext(String[] args) {
        this.args = args;
    }

    public void reply(Text text) {
        Chat.info(text.getString());
    }

    public void reply(String translationKey, Object... args) {
        Chat.infoKey(translationKey, args);
    }

    public void error(String translationKey, Object... args) {
        Chat.errorKey(translationKey, args);
    }
}
