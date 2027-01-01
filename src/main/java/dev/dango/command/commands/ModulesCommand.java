package dev.dango.command.commands;

import dev.dango.command.Command;
import dev.dango.command.CommandContext;
import dev.dango.module.Category;
import dev.dango.module.Module;
import dev.dango.module.Modules;
import dev.dango.util.Chat;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** .modules [分类|模块] — 列出模块与开关状态。 */
public final class ModulesCommand extends Command {
    public ModulesCommand() {
        super("modules", "mods");
    }

    @Override
    public void run(CommandContext ctx) {
        if (ctx.args.length >= 1) {
            String query = ctx.args[0];
            Module module = Modules.get().get(query);
            if (module != null) {
                Chat.infoKey("dango.command.modules.info",
                        module.name().getString(),
                        module.id,
                        module.category().name().getString(),
                        dev.dango.i18n.Lang.get(module.isEnabled() ? "dango.command.state.on" : "dango.command.state.off"));
                return;
            }
            for (Category category : Category.ALL) {
                if (category.id.equalsIgnoreCase(query)) {
                    listCategory(category);
                    return;
                }
            }
            ctx.error("dango.command.module-not-found", query);
            return;
        }
        for (Category category : Category.ALL) {
            listCategory(category);
        }
    }

    private void listCategory(Category category) {
        List<Module> modules = Modules.get().byCategory(category);
        if (modules.isEmpty()) return;
        Chat.infoKey("dango.command.modules.category", category.name().getString(), modules.size());
        for (Module module : modules) {
            Chat.raw(Text.literal("  " + (module.isEnabled() ? "● " : "○ ") + module.name().getString() + " (" + module.id + ")")
                    .formatted(module.isEnabled() ? Formatting.LIGHT_PURPLE : Formatting.GRAY));
        }
    }
}
