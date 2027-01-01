package dev.dango.command.commands;

import dev.dango.command.Command;
import dev.dango.command.CommandContext;
import dev.dango.command.CommandManager;
import dev.dango.i18n.Lang;
import dev.dango.util.Chat;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** .help — 列出所有命令。 */
public final class HelpCommand extends Command {
    public HelpCommand() {
        super("help");
    }

    @Override
    public void run(CommandContext ctx) {
        CommandManager commands = CommandManager.get();
        Chat.infoKey("dango.command.help.header", CommandManager.PREFIX, commands.all().size());
        for (Command command : commands.all()) {
            Chat.raw(Text.literal(" " + commands.usageLine(command)).formatted(Formatting.LIGHT_PURPLE)
                    .append(Text.literal(" — " + command.description().getString()).formatted(Formatting.GRAY)));
        }
    }
}
