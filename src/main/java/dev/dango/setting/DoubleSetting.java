package dev.dango.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class DoubleSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public DoubleSetting(String id, double defaultValue, double min, double max, double step) {
        super(id, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step > 0 ? step : 0.01;
    }

    public double min() {
        return min;
    }

    public double max() {
        return max;
    }

    public double step() {
        return step;
    }

    @Override
    protected Double sanitize(Double newValue) {
        if (newValue == null || Double.isNaN(newValue)) return defaultValue();
        return Math.max(min, Math.min(max, newValue));
    }

    /** 按步长吸附到最近的取值，供滑块使用。 */
    public void setQuantized(double raw) {
        double clamped = Math.max(min, Math.min(max, raw));
        double snapped = Math.round((clamped - min) / step) * step + min;
        set(Math.max(min, Math.min(max, snapped)));
    }

    @Override
    public String displayValue() {
        double v = get();
        if (step >= 1.0) return String.valueOf(Math.round(v));
        return String.format(java.util.Locale.ROOT, "%.2f", v);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json != null && json.isJsonPrimitive()) {
            try {
                set(json.getAsDouble());
            } catch (NumberFormatException ignored) {
            }
        }
    }
}
