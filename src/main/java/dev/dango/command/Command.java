package dev.dango.command;

import dev.dango.i18n.Lang;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.List;

/**
 * 聊天命令基类。命令以 {@link CommandManager#PREFIX} 开头，在聊天框输入后由客户端拦截执行，不会发往服务器。
 */
public abstract class Command {
    public final String id;
    public final List<String> aliases;

    protected Command(String id, String... aliases) {
        this.id = id;
        this.aliases = Arrays.asList(aliases);
    }

    public Text description() {
        return Text.literal(Lang.getOr("dango.command." + id + ".desc", ""));
    }

    /** 参数提示（不含前缀与命令名），例如 "&lt;模块&gt; [on|off]"。 */
    public String usageArgs() {
        return Lang.getOr("dango.command." + id + ".usage", "");
    }

    public abstract void run(CommandContext ctx);
}
