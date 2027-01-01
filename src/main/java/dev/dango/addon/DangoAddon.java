package dev.dango.addon;

import dev.dango.module.Category;

/**
 * Dango 插件基类。
 *
 * <p>插件是一个独立的 Fabric 模组：在 {@code fabric.mod.json} 中声明</p>
 * <pre>
 * "entrypoints": { "dango": ["com.example.myaddon.MyAddon"] },
 * "depends": { "dango": ">=0.1.0" }
 * </pre>
 * <p>Dango 启动时会通过 Fabric Loader 的 {@code dango} 入口点发现并调用 {@link #init(AddonContext)}。</p>
 *
 * <p>约定：</p>
 * <ul>
 *   <li>{@link #id()} 使用小写字母/数字/连字符，同时作为语言命名空间（{@code assets/<id>/lang/*.json}）；</li>
 *   <li>模块、命令、HUD 元素的 id 全局唯一（建议加插件前缀），翻译键规则与内置内容一致；</li>
 *   <li>插件需要的自定义分类通过 {@link Category#register(String)} 注册。</li>
 * </ul>
 */
public abstract class DangoAddon {
    /** 插件唯一 id（小写）。 */
    public abstract String id();

    /** 插件版本，默认 1.0.0；建议返回真实版本号。 */
    public String version() {
        return "1.0.0";
    }

    /** 向 Dango 注册模块、命令、HUD 元素或常驻监听。 */
    public abstract void init(AddonContext ctx);
}
