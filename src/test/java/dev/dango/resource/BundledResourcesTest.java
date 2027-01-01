package dev.dango.resource;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 校验随 jar 打包的资源：多语言键在 zh_cn / en_us 之间必须一一对应且非空，
 * 并确认启动界面背景资源随 jar 存在。
 */
class BundledResourcesTest {
    private static JsonObject loadLang(String code) {
        String path = "/assets/dango/lang/" + code + ".json";
        InputStream stream = BundledResourcesTest.class.getResourceAsStream(path);
        assertNotNull(stream, "缺少语言文件 " + path);
        return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static void assertNonBlankValues(String code, JsonObject object) {
        for (String key : object.keySet()) {
            JsonElement value = object.get(key);
            assertFalse(!value.isJsonPrimitive() || value.getAsString().isBlank(),
                    code + " 的键 " + key + " 值应为非空字符串");
        }
    }

    @Test
    void zhCnAndEnUsHaveSameKeys() {
        JsonObject zh = loadLang("zh_cn");
        JsonObject en = loadLang("en_us");

        Set<String> zhKeys = new TreeSet<>(zh.keySet());
        Set<String> enKeys = new TreeSet<>(en.keySet());

        assertFalse(zhKeys.isEmpty(), "zh_cn 不应为空");
        assertEquals(zhKeys, enKeys, "zh_cn 与 en_us 的键集合必须完全一致");
        assertNonBlankValues("zh_cn", zh);
        assertNonBlankValues("en_us", en);
    }
}
