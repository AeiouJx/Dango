package dev.dango.command.commands;

import dev.dango.DangoClient;
import dev.dango.command.Command;
import dev.dango.command.CommandContext;
import dev.dango.gui.HudEditorScreen;
import net.minecraft.client.MinecraftClient;

/** .hud — 打开 HUD 编辑器。 */
public final class HudCommand extends Command {
    public HudCommand() {
        super("hud");
    }

    @Override
    public void run(CommandContext ctx) {
        MinecraftClient mc = DangoClient.mc();
        mc.execute(() -> mc.setScreen(new HudEditorScreen()));
    }
}
