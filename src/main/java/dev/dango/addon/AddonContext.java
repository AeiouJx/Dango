package dev.dango.addon;

import dev.dango.command.Command;
import dev.dango.command.CommandManager;
import dev.dango.event.EventBus;
import dev.dango.hud.HudElement;
import dev.dango.hud.HudManager;
import dev.dango.module.Module;
import dev.dango.module.Modules;

import java.util.function.Consumer;

/**
 * 插件在初始化阶段拿到的注册入口。插件只能通过这里向 Dango 注册内容，
 * 归属（addonId）会自动标记，用于配置分组与问题定位。
 */
public final class AddonContext {
    private final String addonId;

    AddonContext(String addonId) {
        this.addonId = addonId;
    }

    public String addonId() {
        return addonId;
    }

    public void registerModule(Module module) {
        module.bindAddon(addonId);
        Modules.get().register(module);
    }

    public void registerCommand(Command command) {
        CommandManager.get().register(command);
    }

    public void registerHudElement(HudElement element) {
        element.bindAddon(addonId);
        HudManager.get().register(element);
    }

    /** 注册一个常驻事件监听（不需要随模块开关）。 */
    public <E> EventBus.Subscription subscribe(Class<E> type, Consumer<? super E> listener) {
        return dev.dango.DangoClient.EVENTS.subscribe(type, listener);
    }
}
