package dev.dango.i18n;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.dango.DangoClient;
import net.minecraft.text.Text;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Dango 自带的多语言系统。
 *
 * <p>每个命名空间（内置为 {@code dango}，插件使用自己的 mod id）在
 * {@code assets/<namespace>/lang/<code>.json} 下提供 UTF-8 的扁平键值表。
 * 缺失的键先回退到 {@code en_us}，再回退到调用方给出的默认值。</p>
 */
public final class Lang {
    public record Language(String code, String name) {
    }

    private static final List<Language> LANGUAGES = List.of(
            new Language("zh_cn", "简体中文"),
            new Language("en_us", "English")
    );

    private static final String DEFAULT_CODE = "zh_cn";
    private static final String FALLBACK_CODE = "en_us";

    private static final Map<String, String> PRIMARY = new HashMap<>();
    private static final Map<String, String> FALLBACK = new HashMap<>();
    private static final Set<String> NAMESPACES = new LinkedHashSet<>();
    private static String currentCode = DEFAULT_CODE;

    private Lang() {
    }

    public static List<Language> languages() {
        return LANGUAGES;
    }

    public static String currentCode() {
        return currentCode;
    }

    public static Language current() {
        return LANGUAGES.stream().filter(l -> l.code().equals(currentCode)).findFirst().orElse(LANGUAGES.get(0));
    }

    public static boolean isSupported(String code) {
        return LANGUAGES.stream().anyMatch(l -> l.code().equals(code));
    }

    /**
     * 注册语言命名空间（内置 {@code dango} + 各插件 id），随后重新加载当前语言。
     */
    public static void setNamespaces(Collection<String> namespaces) {
        NAMESPACES.clear();
        NAMESPACES.add("dango");
        NAMESPACES.addAll(namespaces);
        reload();
    }

    /**
     * 切换语言。运行时可随时调用：下次取文本即生效，界面重绘后全部更新。
     */
    public static void setLanguage(String code) {
        if (!isSupported(code)) {
            DangoClient.LOG.warn("Unsupported language '{}', falling back to {}", code, DEFAULT_CODE);
            code = DEFAULT_CODE;
        }
        if (code.equals(currentCode) && !PRIMARY.isEmpty()) return;
        currentCode = code;
        reload();
    }

    public static void reload() {
        PRIMARY.clear();
        FALLBACK.clear();
        if (NAMESPACES.isEmpty()) NAMESPACES.add("dango");
        for (String namespace : NAMESPACES) {
            load(namespace, currentCode, PRIMARY);
            if (!FALLBACK_CODE.equals(currentCode)) {
                load(namespace, FALLBACK_CODE, FALLBACK);
            }
        }
    }

    private static void load(String namespace, String code, Map<String, String> target) {
        String path = "assets/" + namespace + "/lang/" + code + ".json";
        ClassLoader loader = Lang.class.getClassLoader();
        try (InputStream in = loader.getResourceAsStream(path)) {
            if (in == null) return;
            JsonElement root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            if (root == null || !root.isJsonObject()) return;
            JsonObject obj = root.getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
                if (entry.getValue().isJsonPrimitive()) {
                    target.put(entry.getKey(), entry.getValue().getAsString());
                }
            }
        } catch (Exception e) {
            DangoClient.LOG.warn("Failed to load language file {}: {}", path, e.toString());
        }
    }

    /** 取翻译文本，缺失时返回键本身。 */
    public static String get(String key, Object... args) {
        String value = getOr(key, null);
        if (value == null) return key;
        return format(value, args);
    }

    /** 取翻译文本，缺失时返回 fallback（可为 null）。 */
    public static String getOr(String key, String fallback) {
        String value = PRIMARY.get(key);
        if (value == null) value = FALLBACK.get(key);
        return value != null ? value : fallback;
    }

    public static boolean has(String key) {
        return PRIMARY.containsKey(key) || FALLBACK.containsKey(key);
    }

    public static Text getText(String key, Object... args) {
        return Text.literal(get(key, args));
    }

    private static String format(String template, Object[] args) {
        if (args == null || args.length == 0) return template;
        try {
            return String.format(template, args);
        } catch (Exception ignored) {
            return template;
        }
    }

    /** 供命令补全/调试使用的快照。 */
    public static List<String> keys() {
        return new ArrayList<>(PRIMARY.keySet());
    }
}
