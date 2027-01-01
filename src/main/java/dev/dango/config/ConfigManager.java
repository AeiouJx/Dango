package dev.dango.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.dango.DangoClient;
import dev.dango.hud.HudElement;
import dev.dango.hud.HudManager;
import dev.dango.i18n.Lang;
import dev.dango.input.Keybinds;
import dev.dango.module.Module;
import dev.dango.module.Modules;
import dev.dango.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 配置读写：{@code config/dango/config.json}。
 *
 * <p>结构：</p>
 * <pre>
 * {
 *   "language": "zh_cn",
 *   "clickGuiKey": 344,
 *   "modules": {
 *     "auto-sprint": { "enabled": false, "keybind": 0, "settings": { "pause-while-sneaking": true } }
 *   },
 *   "hud": {
 *     "watermark": { "enabled": true, "x": 4, "y": 4 }
 *   }
 * }
 * </pre>
 *
 * <p>加载期间内部对 {@link #save()} 的调用会被忽略，避免半加载状态写盘。</p>
 */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir().resolve(DangoClient.MOD_ID);
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("config.json");

    private static boolean loading = false;
    private static boolean initialized = false;

    private ConfigManager() {
    }

    public static boolean isLoading() {
        return loading;
    }

    public static Path configFile() {
        return CONFIG_FILE;
    }

    public static void load() {
        loading = true;
        try {
            JsonObject root = readRoot();

            if (root.has("clickGuiKey") && root.get("clickGuiKey").isJsonPrimitive()) {
                Keybinds.get().setClickGuiKey(root.get("clickGuiKey").getAsInt());
            }
            if (root.has("language") && root.get("language").isJsonPrimitive()) {
                Lang.setLanguage(root.get("language").getAsString());
            }

            JsonObject modulesObj = objectOrEmpty(root, "modules");
            for (Module module : Modules.get().all()) {
                JsonObject moduleObj = objectOrNull(modulesObj, module.id());
                if (moduleObj == null) continue;

                JsonObject settingsObj = objectOrNull(moduleObj, "settings");
                if (settingsObj != null) {
                    for (Setting<?> setting : module.settings().all()) {
                        if (settingsObj.has(setting.id())) {
                            setting.fromJson(settingsObj.get(setting.id()));
                        }
                    }
                }
                if (moduleObj.has("keybind") && moduleObj.get("keybind").isJsonPrimitive()) {
                    module.setKeybind(Math.max(0, moduleObj.get("keybind").getAsInt()));
                }
                if (moduleObj.has("enabled") && moduleObj.get("enabled").isJsonPrimitive()) {
                    module.setEnabled(moduleObj.get("enabled").getAsBoolean());
                }
            }

            JsonObject hudObj = objectOrEmpty(root, "hud");
            for (HudElement element : HudManager.get().all()) {
                JsonObject elementObj = objectOrNull(hudObj, element.id());
                if (elementObj == null) continue;
                if (elementObj.has("x") && elementObj.get("x").isJsonPrimitive()) {
                    element.setX(Math.max(0, elementObj.get("x").getAsInt()));
                }
                if (elementObj.has("y") && elementObj.get("y").isJsonPrimitive()) {
                    element.setY(Math.max(0, elementObj.get("y").getAsInt()));
                }
                if (elementObj.has("enabled") && elementObj.get("enabled").isJsonPrimitive()) {
                    element.setEnabled(elementObj.get("enabled").getAsBoolean());
                }
            }
        } catch (Exception e) {
            DangoClient.LOG.error("Failed to load config from {}, using defaults", CONFIG_FILE, e);
        } finally {
            loading = false;
            initialized = true;
        }
    }

    /**
     * 将当前状态写盘。加载中或初始化完成前调用会被忽略。
     */
    public static synchronized void save() {
        if (loading || !initialized) return;
        try {
            JsonObject root = new JsonObject();
            root.addProperty("language", Lang.currentCode());
            root.addProperty("clickGuiKey", Keybinds.get().clickGuiKey());

            JsonObject modulesObj = new JsonObject();
            for (Module module : Modules.get().all()) {
                JsonObject moduleObj = new JsonObject();
                moduleObj.addProperty("enabled", module.isEnabled());
                moduleObj.addProperty("keybind", module.getKeybind());
                JsonObject settingsObj = new JsonObject();
                for (Setting<?> setting : module.settings().all()) {
                    settingsObj.add(setting.id(), setting.toJson());
                }
                moduleObj.add("settings", settingsObj);
                modulesObj.add(module.id(), moduleObj);
            }
            root.add("modules", modulesObj);

            JsonObject hudObj = new JsonObject();
            for (HudElement element : HudManager.get().all()) {
                JsonObject elementObj = new JsonObject();
                elementObj.addProperty("enabled", element.isEnabled());
                elementObj.addProperty("x", element.x());
                elementObj.addProperty("y", element.y());
                hudObj.add(element.id(), elementObj);
            }
            root.add("hud", hudObj);

            Files.createDirectories(CONFIG_DIR);
            Files.writeString(CONFIG_FILE, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (Exception e) {
            DangoClient.LOG.error("Failed to save config to {}", CONFIG_FILE, e);
        }
    }

    private static JsonObject readRoot() {
        if (!Files.exists(CONFIG_FILE)) return new JsonObject();
        try {
            String content = Files.readString(CONFIG_FILE, StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(content);
            if (parsed != null && parsed.isJsonObject()) return parsed.getAsJsonObject();
            DangoClient.LOG.warn("Config file {} is not a JSON object, ignoring it", CONFIG_FILE);
        } catch (Exception e) {
            DangoClient.LOG.warn("Config file {} is unreadable ({}), starting with defaults", CONFIG_FILE, e.toString());
            try {
                Path backup = CONFIG_FILE.resolveSibling("config.json.broken");
                Files.move(CONFIG_FILE, backup, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                DangoClient.LOG.warn("Corrupted config backed up to {}", backup);
            } catch (Exception ignored) {
            }
        }
        return new JsonObject();
    }

    private static JsonObject objectOrEmpty(JsonObject parent, String key) {
        JsonObject obj = objectOrNull(parent, key);
        return obj != null ? obj : new JsonObject();
    }

    private static JsonObject objectOrNull(JsonObject parent, String key) {
        if (parent == null || !parent.has(key)) return null;
        JsonElement el = parent.get(key);
        return el != null && el.isJsonObject() ? el.getAsJsonObject() : null;
    }
}
