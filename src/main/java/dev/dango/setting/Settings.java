package dev.dango.setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 一个模块的设置容器，按添加顺序保存设置。
 */
public final class Settings {
    private final String moduleId;
    private final Map<String, Setting<?>> byId = new LinkedHashMap<>();
    private final Runnable onChanged;

    public Settings(String moduleId, Runnable onChanged) {
        this.moduleId = moduleId;
        this.onChanged = onChanged;
    }

    public String moduleId() {
        return moduleId;
    }

    public <S extends Setting<?>> S add(S setting) {
        if (byId.containsKey(setting.id())) {
            throw new IllegalArgumentException("Duplicate setting id '" + setting.id() + "' in module " + moduleId);
        }
        setting.attach(this);
        byId.put(setting.id(), setting);
        return setting;
    }

    public List<Setting<?>> all() {
        return Collections.unmodifiableList(new ArrayList<>(byId.values()));
    }

    public Setting<?> byId(String id) {
        return byId.get(id);
    }

    public boolean isEmpty() {
        return byId.isEmpty();
    }

    public void resetAll() {
        for (Setting<?> setting : byId.values()) setting.reset();
    }

    void notifyChanged(Setting<?> setting) {
        if (onChanged != null) onChanged.run();
    }
}
