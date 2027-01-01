package dev.dango.module;

import dev.dango.i18n.Lang;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * 模块分类。分类顺序即界面显示顺序；插件可以通过 {@link #register(Category)} 追加自己的分类。
 */
public final class Category {
    public static final List<Category> ALL = new ArrayList<>();

    public static final Category COMBAT = new Category("combat");
    public static final Category MOVEMENT = new Category("movement");
    public static final Category PLAYER = new Category("player");
    public static final Category RENDER = new Category("render");
    public static final Category WORLD = new Category("world");
    public static final Category MISC = new Category("misc");

    public final String id;

    private Category(String id) {
        this.id = id;
        ALL.add(this);
    }

    /** 供插件注册自定义分类。 */
    public static Category register(String id) {
        for (Category c : ALL) {
            if (c.id.equals(id)) return c;
        }
        return new Category(id);
    }

    public Text name() {
        return Text.literal(Lang.getOr("dango.category." + id, id));
    }

    @Override
    public String toString() {
        return id;
    }
}
