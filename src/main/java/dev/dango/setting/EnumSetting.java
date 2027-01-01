package dev.dango.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.dango.i18n.Lang;

public final class EnumSetting<E extends Enum<E>> extends Setting<E> {
    private final E[] values;

    public EnumSetting(String id, E defaultValue) {
        super(id, defaultValue);
        this.values = defaultValue.getDeclaringClass().getEnumConstants();
    }

    public E[] values() {
        return values;
    }

    public void cycle() {
        int next = (get().ordinal() + 1) % values.length;
        set(values[next]);
    }

    @Override
    protected E sanitize(E newValue) {
        return newValue == null ? defaultValue() : newValue;
    }

    public String valueName(E value) {
        String key = nameKey().replace(".name", "") + ".value." + value.name().toLowerCase(java.util.Locale.ROOT);
        return Lang.getOr(key, value.name());
    }

    @Override
    public String displayValue() {
        return valueName(get());
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get().name());
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json == null || !json.isJsonPrimitive()) return;
        String name = json.getAsString();
        for (E v : values) {
            if (v.name().equalsIgnoreCase(name)) {
                set(v);
                return;
            }
        }
    }
}
