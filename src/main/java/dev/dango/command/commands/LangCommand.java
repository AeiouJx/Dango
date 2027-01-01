package dev.dango.command.commands;

import dev.dango.command.Command;
import dev.dango.command.CommandContext;
import dev.dango.config.ConfigManager;
import dev.dango.i18n.Lang;

import java.util.Locale;
import java.util.stream.Collectors;

/** .lang [语言代码] — 查看或切换界面语言。 */
public final class LangCommand extends Command {
    public LangCommand() {
        super("lang", "language");
    }

    @Override
    public void run(CommandContext ctx) {
        if (ctx.args.length == 0) {
            String available = Lang.languages().stream()
                    .map(l -> l.code() + " (" + l.name() + ")")
                    .collect(Collectors.joining(", "));
            ctx.reply("dango.command.lang.current", Lang.current().name(), Lang.currentCode(), available);
            return;
        }
        String code = ctx.args[0].toLowerCase(Locale.ROOT);
        if (!Lang.isSupported(code)) {
            ctx.error("dango.command.lang.unsupported", code);
            return;
        }
        Lang.setLanguage(code);
        ConfigManager.save();
        ctx.reply("dango.command.lang.changed", Lang.current().name());
    }
}
