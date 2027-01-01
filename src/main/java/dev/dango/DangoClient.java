package dev.dango;

import dev.dango.addon.Addons;
import dev.dango.config.ConfigManager;
import dev.dango.event.EventBus;
import dev.dango.event.events.TickEvent;
import dev.dango.hud.HudManager;
import dev.dango.i18n.Lang;
import dev.dango.module.Modules;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dango 客户端入口。
 *
 * <p>初始化顺序：插件（含核心插件，注册模块/命令/HUD）→ 语言命名空间 → 读取配置 → 注册关闭时保存。</p>
 *
 * <p>运行期流程：{@code MinecraftClient.tick} → {@link #onTickStart()}（TickEvent.Pre + 模块 tick）
 * → 原版 tick → {@link #onTickEnd()}（TickEvent.Post）。
 * 界面渲染、聊天等事件由 mixin 转发到 {@link #EVENTS}。</p>
 */
public final class DangoClient implements ClientModInitializer {
    public static final String MOD_ID = "dango";
    public static final String NAME = "Dango";
    public static final String VERSION = FabricLoader.getInstance()
            .getModContainer(MOD_ID)
            .map(container -> container.getMetadata().getVersion().getFriendlyString())
            .orElse("dev");

    public static final Logger LOG = LoggerFactory.getLogger(NAME);
    public static final EventBus EVENTS = new EventBus();

    public static MinecraftClient mc() {
        return MinecraftClient.getInstance();
    }

    @Override
    public void onInitializeClient() {
        LOG.info("Initializing {} {}", NAME, VERSION);

        Addons.get().init();
        Lang.setNamespaces(Addons.get().ids());
        ConfigManager.load();

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());

        LOG.info("{} ready — {} addons, {} modules, {} commands, {} HUD elements",
                NAME, Addons.get().all().size(), Modules.get().count(),
                dev.dango.command.CommandManager.get().all().size(), HudManager.get().all().size());
    }

    /** 由 MinecraftClientMixin 在每次客户端 tick 开头调用。 */
    public static void onTickStart() {
        EVENTS.post(TickEvent.pre());
        Modules.get().tick();
    }

    /** 由 MinecraftClientMixin 在每次客户端 tick 结尾调用。 */
    public static void onTickEnd() {
        EVENTS.post(TickEvent.post());
    }
}
