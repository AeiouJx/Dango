package dev.dango.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 模块注册表。所有模块（核心与插件）在初始化阶段注册到这里。
 */
public final class Modules {
    private static final Modules INSTANCE = new Modules();

    private final Map<String, Module> modules = new LinkedHashMap<>();

    private Modules() {
    }

    public static Modules get() {
        return INSTANCE;
    }

    public synchronized void register(Module module) {
        String id = module.id().toLowerCase(Locale.ROOT);
        if (!id.equals(module.id())) {
            throw new IllegalArgumentException("Module id must be lowercase: " + module.id());
        }
        if (modules.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate module id: " + id);
        }
        modules.put(id, module);
    }

    public Module get(String id) {
        return modules.get(id.toLowerCase(Locale.ROOT));
    }

    public List<Module> all() {
        return Collections.unmodifiableList(new ArrayList<>(modules.values()));
    }

    public List<Module> byCategory(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module m : modules.values()) {
            if (m.category() == category) result.add(m);
        }
        return result;
    }

    public int count() {
        return modules.size();
    }

    /** 驱动所有已启用模块的 tick 逻辑。 */
    public void tick() {
        for (Module m : modules.values()) {
            if (m.isEnabled()) {
                try {
                    m.tick();
                } catch (Exception e) {
                    // 单个模块异常不应拖垮整个客户端；关闭该模块并记录堆栈
                    dev.dango.DangoClient.LOG.error("Module '{}' threw in tick(), disabling it", m.id(), e);
                    m.setEnabled(false);
                }
            }
        }
    }

    public void clear() {
        modules.clear();
    }
}
