package dev.dango.command.commands;

import dev.dango.command.Command;
import dev.dango.command.CommandContext;
import dev.dango.module.Module;
import dev.dango.module.Modules;

import java.util.Locale;

/** .toggle &lt;模块&gt; [on|off] — 切换或设置模块开关。 */
public final class ToggleCommand extends Command {
    public ToggleCommand() {
        super("toggle", "t");
    }

    @Override
    public void run(CommandContext ctx) {
        if (ctx.args.length == 0) {
            ctx.error("dango.command.toggle.args");
            return;
        }
        Module module = Modules.get().get(ctx.args[0]);
        if (module == null) {
            ctx.error("dango.command.module-not-found", ctx.args[0]);
            return;
        }
        if (ctx.args.length >= 2) {
            String state = ctx.args[1].toLowerCase(Locale.ROOT);
            if (state.equals("on") || state.equals("true") || state.equals("1")) {
                module.setEnabled(true);
            } else if (state.equals("off") || state.equals("false") || state.equals("0")) {
                module.setEnabled(false);
            } else {
                ctx.error("dango.command.toggle.invalid-state", ctx.args[1]);
                return;
            }
        } else {
            module.toggle();
        }
        ctx.reply(module.isEnabled() ? "dango.command.toggle.on" : "dango.command.toggle.off", module.name().getString());
    }
}
