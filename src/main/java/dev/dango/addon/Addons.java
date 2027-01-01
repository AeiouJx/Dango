package dev.dango.addon;

import dev.dango.DangoClient;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 插件发现与初始化：内置 {@link CoreAddon} 排在最前，其后按 Fabric Loader 的 {@code dango} 入口点顺序加载外部插件。
 * 单个插件初始化失败不会影响其他插件与客户端启动。
 */
public final class Addons {
    public static final String ENTRYPOINT_KEY = "dango";

    private static final Addons INSTANCE = new Addons();

    private final List<DangoAddon> addons = new ArrayList<>();

    private Addons() {
    }

    public static Addons get() {
        return INSTANCE;
    }

    public void init() {
        List<DangoAddon> discovered = new ArrayList<>();
        discovered.add(new CoreAddon());
        try {
            for (EntrypointContainer<DangoAddon> container : FabricLoader.getInstance().getEntrypointContainers(ENTRYPOINT_KEY, DangoAddon.class)) {
                DangoAddon addon = container.getEntrypoint();
                if (addon != null) discovered.add(addon);
            }
        } catch (Throwable t) {
            DangoClient.LOG.error("Failed to discover external addons", t);
        }

        for (DangoAddon addon : discovered) {
            try {
                String id = addon.id();
                if (id == null || id.isBlank()) {
                    throw new IllegalArgumentException("Addon id must not be blank: " + addon.getClass().getName());
                }
                if (get(id) != null) {
                    throw new IllegalArgumentException("Duplicate addon id: " + id);
                }
                addons.add(addon);
                addon.init(new AddonContext(id));
                DangoClient.LOG.info("Registered addon '{}' v{}", id, addon.version());
            } catch (Throwable t) {
                DangoClient.LOG.error("Addon '{}' failed to initialize", addon.getClass().getName(), t);
            }
        }
    }

    public List<DangoAddon> all() {
        return Collections.unmodifiableList(addons);
    }

    public DangoAddon get(String id) {
        for (DangoAddon addon : addons) {
            if (addon.id().equals(id)) return addon;
        }
        return null;
    }

    /** 所有已注册插件的 id（含内置 dango），用作语言命名空间。 */
    public List<String> ids() {
        List<String> ids = new ArrayList<>();
        ids.add(DangoClient.MOD_ID);
        for (DangoAddon addon : addons) {
            if (!ids.contains(addon.id())) ids.add(addon.id());
        }
        return ids;
    }
}
