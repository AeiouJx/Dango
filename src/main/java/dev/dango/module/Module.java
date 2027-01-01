package dev.dango.module;

import dev.dango.DangoClient;
import dev.dango.config.ConfigManager;
import dev.dango.event.EventBus;
import dev.dango.i18n.Lang;
import dev.dango.setting.Settings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 所有功能模块的基类。
 *
 * <p>生命周期：构造（注册设置）→ 配置加载（恢复启用状态/设置/按键）→ {@link #onActivate()}；
 * 关闭时依次取消通过 {@link #listen} 注册的事件监听并调用 {@link #onDeactivate()}。
 * 启用期间每 tick 会调用 {@link #tick()}。</p>
 */
public abstract class Module {
    protected final MinecraftClient mc = MinecraftClient.getInstance();

    public final String id;
    public final Category category;
    private final Settings settings;
    private final List<EventBus.Subscription> subscriptions = new ArrayList<>();

    private boolean enabled;
    private int keybind = 0; // GLFW 键码，0 表示未绑定
    private String addonId = "dango";

    protected Module(Category category, String id) {
        this.id = Objects.requireNonNull(id, "id");
        this.category = Objects.requireNonNull(category, "category");
        this.settings = new Settings(id, ConfigManager::save);
    }

    // ---------------------------------------------------------------- 元信息

    public String id() {
        return id;
    }

    public Category category() {
        return category;
    }

    public Settings settings() {
        return settings;
    }

    public String addonId() {
        return addonId;
    }

    /** 由插件管理器在注册时调用，用于标记模块归属。 */
    public final void bindAddon(String addonId) {
        this.addonId = Objects.requireNonNull(addonId, "addonId");
    }

    public Text name() {
        return Text.literal(Lang.getOr("dango.module." + id + ".name", id));
    }

    public Text description() {
        return Text.literal(Lang.getOr("dango.module." + id + ".desc", ""));
    }

    // ---------------------------------------------------------------- 状态

    public final boolean isEnabled() {
        return enabled;
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    /**
     * 设置启用状态并触发生命周期回调。配置加载期间调用不会写盘（由 ConfigManager 统一处理）。
     */
    public final void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (enabled) {
            onActivate();
        } else {
            cancelSubscriptions();
            onDeactivate();
        }
        ConfigManager.save();
    }

    public final int getKeybind() {
        return keybind;
    }

    public final void setKeybind(int key) {
        this.keybind = key;
        ConfigManager.save();
    }

    // ---------------------------------------------------------------- 事件

    /**
     * 在模块启用期间监听事件；模块关闭时自动取消。
     */
    protected final <E> void listen(Class<E> type, Consumer<? super E> listener) {
        subscriptions.add(DangoClient.EVENTS.subscribe(type, listener));
    }

    private void cancelSubscriptions() {
        for (EventBus.Subscription s : subscriptions) s.cancel();
        subscriptions.clear();
    }

    // ---------------------------------------------------------------- 子类扩展点

    /** 模块被启用时调用，此时可以注册 {@link #listen} 监听。 */
    protected void onActivate() {
    }

    /** 模块被关闭时调用（事件监听已全部取消）。 */
    protected void onDeactivate() {
    }

    /** 每个客户端 tick 调用一次，仅在模块启用时执行。 */
    public void tick() {
    }

    @Override
    public String toString() {
        return "Module[" + id + "]";
    }
}
