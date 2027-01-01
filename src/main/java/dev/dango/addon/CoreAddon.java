package dev.dango.addon;

import dev.dango.DangoClient;
import dev.dango.command.commands.HelpCommand;
import dev.dango.command.commands.HudCommand;
import dev.dango.command.commands.LangCommand;
import dev.dango.command.commands.ModulesCommand;
import dev.dango.command.commands.ToggleCommand;
import dev.dango.hud.elements.ActiveModulesElement;
import dev.dango.hud.elements.CoordinatesElement;
import dev.dango.hud.elements.PingElement;
import dev.dango.hud.elements.WatermarkElement;
import dev.dango.module.modules.AutoRespawnModule;
import dev.dango.module.modules.AutoSprintModule;

/**
 * 内置插件：注册 Dango 自带的模块、命令与 HUD 元素。
 * 新功能模块按分类追加到 {@link #init(AddonContext)} 中即可。
 */
public final class CoreAddon extends DangoAddon {
    @Override
    public String id() {
        return DangoClient.MOD_ID;
    }

    @Override
    public String version() {
        return DangoClient.VERSION;
    }

    @Override
    public void init(AddonContext ctx) {
        // 模块
        ctx.registerModule(new AutoSprintModule());
        ctx.registerModule(new AutoRespawnModule());

        // HUD 元素
        ctx.registerHudElement(new WatermarkElement());
        ctx.registerHudElement(new ActiveModulesElement());
        ctx.registerHudElement(new CoordinatesElement());
        ctx.registerHudElement(new PingElement());

        // 命令
        ctx.registerCommand(new HelpCommand());
        ctx.registerCommand(new ToggleCommand());
        ctx.registerCommand(new ModulesCommand());
        ctx.registerCommand(new LangCommand());
        ctx.registerCommand(new HudCommand());
    }
}
