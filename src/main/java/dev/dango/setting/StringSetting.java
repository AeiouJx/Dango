package dev.dango.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class StringSetting extends Setting<String> {
    public StringSetting(String id, String defaultValue) {
        super(id, defaultValue);
    }

    @Override
    protected String sanitize(String newValue) {
        return newValue == null ? defaultValue() : newValue;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json != null && json.isJsonPrimitive()) {
            set(json.getAsString());
        }
    }
}
