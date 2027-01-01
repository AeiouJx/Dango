package dev.dango.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class IntSetting extends Setting<Integer> {
    private final int min;
    private final int max;
    private final int step;

    public IntSetting(String id, int defaultValue, int min, int max, int step) {
        super(id, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step > 0 ? step : 1;
    }

    public int min() {
        return min;
    }

    public int max() {
        return max;
    }

    public int step() {
        return step;
    }

    @Override
    protected Integer sanitize(Integer newValue) {
        if (newValue == null) return defaultValue();
        return Math.max(min, Math.min(max, newValue));
    }

    public void setQuantized(double raw) {
        double clamped = Math.max(min, Math.min(max, raw));
        long snapped = Math.round((clamped - min) / (double) step) * step + min;
        set((int) Math.max(min, Math.min(max, snapped)));
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json != null && json.isJsonPrimitive()) {
            try {
                set(json.getAsInt());
            } catch (NumberFormatException ignored) {
            }
        }
    }
}
