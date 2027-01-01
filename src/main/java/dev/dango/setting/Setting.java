package dev.dango.setting;

import com.google.gson.JsonElement;
import dev.dango.i18n.Lang;
import net.minecraft.text.Text;

import java.util.Objects;

/**
 * 模块设置基类。每个设置属于一个 {@link Settings} 容器（即一个模块），
 * 其翻译键由模块 id 与设置 id 自动推导：
 * <pre>
 * dango.setting.&lt;moduleId&gt;.&lt;id&gt;.name
 * dango.setting.&lt;moduleId&gt;.&lt;id&gt;.desc
 * </pre>
 */
public abstract class Setting<T> {
    private final String id;
    private final T defaultValue;
    private T value;
    private Settings owner;

    protected Setting(String id, T defaultValue) {
        this.id = Objects.requireNonNull(id, "id");
        this.defaultValue = Objects.requireNonNull(defaultValue, "defaultValue");
        this.value = defaultValue;
    }

    void attach(Settings owner) {
        this.owner = owner;
    }

    public String id() {
        return id;
    }

    public T get() {
        return value;
    }

    public void set(T newValue) {
        T next = sanitize(newValue);
        if (!Objects.equals(value, next)) {
            value = next;
            if (owner != null) owner.notifyChanged(this);
        }
    }

    /** 子类可覆盖，用于空值处理或范围钳制。 */
    protected T sanitize(T newValue) {
        return newValue;
    }

    public T defaultValue() {
        return defaultValue;
    }

    public void reset() {
        set(defaultValue);
    }

    public String nameKey() {
        return owner == null ? "dango.setting." + id + ".name" : "dango.setting." + owner.moduleId() + "." + id + ".name";
    }

    public String descriptionKey() {
        return owner == null ? "dango.setting." + id + ".desc" : "dango.setting." + owner.moduleId() + "." + id + ".desc";
    }

    public Text name() {
        return Text.literal(Lang.getOr(nameKey(), id));
    }

    /** 缺失翻译时返回空文本。 */
    public Text description() {
        return Text.literal(Lang.getOr(descriptionKey(), ""));
    }

    public abstract JsonElement toJson();

    public abstract void fromJson(JsonElement json);

    /** 仅用于界面展示的简短值文本。 */
    public String displayValue() {
        return String.valueOf(value);
    }
}
