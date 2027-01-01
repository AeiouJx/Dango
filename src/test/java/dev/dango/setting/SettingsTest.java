package dev.dango.setting;

import com.google.gson.JsonPrimitive;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsTest {
    private enum Mode {
        SLOW, FAST, OFF
    }

    // ------------------------------------------------------------ 各设置类型

    @Test
    void boolSettingDefaultsTogglesAndSanitizesNull() {
        BoolSetting setting = new BoolSetting("enabled", true);
        assertTrue(setting.get());

        setting.toggle();
        assertFalse(setting.get());

        setting.set(null);
        assertFalse(setting.get(), "null 应回落为 false");

        setting.set(true);
        assertTrue(setting.get());
        assertTrue(setting.toJson().getAsBoolean());

        setting.fromJson(new JsonPrimitive(false));
        assertFalse(setting.get());
    }

    @Test
    void intSettingClampsToRangeAndSnapsToStep() {
        IntSetting setting = new IntSetting("threshold", 10, 1, 20, 5);
        assertEquals(10, setting.get());

        setting.set(0);
        assertEquals(1, setting.get());
        setting.set(999);
        assertEquals(20, setting.get());

        setting.set(null);
        assertEquals(10, setting.get(), "null 应回落为默认值");

        setting.setQuantized(12);
        assertEquals(11, setting.get(), "1 + round((12-1)/5)*5 = 11");
        setting.setQuantized(14);
        assertEquals(16, setting.get(), "1 + round((14-1)/5)*5 = 16");

        setting.fromJson(new JsonPrimitive(17));
        assertEquals(17, setting.get());
        setting.fromJson(new JsonPrimitive("not-a-number"));
        assertEquals(17, setting.get(), "非法 JSON 不应改变当前值");
    }

    @Test
    void doubleSettingClampsHandlesNaNAndFormatsDisplay() {
        DoubleSetting setting = new DoubleSetting("speed", 1.0, 0.5, 2.0, 0.25);
        setting.set(0.0);
        assertEquals(0.5, setting.get());
        setting.set(5.0);
        assertEquals(2.0, setting.get());

        setting.set(Double.NaN);
        assertEquals(1.0, setting.get(), "NaN 应回落为默认值");
        setting.set(null);
        assertEquals(1.0, setting.get());

        setting.setQuantized(1.12);
        assertEquals(1.0, setting.get());
        assertEquals("1.00", setting.displayValue());

        DoubleSetting integerStep = new DoubleSetting("count", 2.0, 0.0, 10.0, 1.0);
        assertEquals("2", integerStep.displayValue());

        setting.fromJson(new JsonPrimitive(1.75));
        assertEquals(1.75, setting.get());
    }

    @Test
    void enumSettingCyclesWrapsAndParsesNames() {
        EnumSetting<Mode> setting = new EnumSetting<>("mode", Mode.SLOW);
        assertEquals(Mode.SLOW, setting.get());

        setting.cycle();
        assertEquals(Mode.FAST, setting.get());
        setting.cycle();
        assertEquals(Mode.OFF, setting.get());
        setting.cycle();
        assertEquals(Mode.SLOW, setting.get(), "枚举应循环回第一项");

        setting.set(null);
        assertEquals(Mode.SLOW, setting.get());

        setting.fromJson(new JsonPrimitive("fast"));
        assertEquals(Mode.FAST, setting.get(), "解析应忽略大小写");
        setting.fromJson(new JsonPrimitive("UNKNOWN"));
        assertEquals(Mode.FAST, setting.get(), "未知枚举值不应改变当前值");

        assertEquals("FAST", setting.toJson().getAsString());
        assertEquals(3, setting.values().length);
    }

    @Test
    void stringSettingFallsBackToDefaultOnNull() {
        StringSetting setting = new StringSetting("prefix", "hi");
        setting.set("hello");
        assertEquals("hello", setting.get());
        setting.set(null);
        assertEquals("hi", setting.get());

        setting.fromJson(new JsonPrimitive("json"));
        assertEquals("json", setting.get());
    }

    // ------------------------------------------------------------ 容器与键名

    @Test
    void settingsContainerTracksChildrenAndRejectsDuplicateIds() {
        AtomicInteger changes = new AtomicInteger();
        Settings settings = new Settings("demo", changes::incrementAndGet);

        assertTrue(settings.isEmpty());
        IntSetting a = settings.add(new IntSetting("range", 4, 1, 8, 1));
        BoolSetting b = settings.add(new BoolSetting("flag", false));
        assertFalse(settings.isEmpty());
        assertEquals(2, settings.all().size());
        assertEquals(a, settings.byId("range"));
        assertEquals(b, settings.byId("flag"));

        assertThrows(IllegalArgumentException.class,
                () -> settings.add(new IntSetting("range", 0, 0, 1, 1)));
    }

    @Test
    void settingsNotifyOnlyOnRealChangesAndResetAll() {
        AtomicInteger changes = new AtomicInteger();
        Settings settings = new Settings("demo", changes::incrementAndGet);
        IntSetting setting = settings.add(new IntSetting("range", 5, 1, 8, 1));

        setting.set(5);
        assertEquals(0, changes.get(), "值未变化不应通知保存");

        setting.set(6);
        assertEquals(1, changes.get());
        setting.set(99);
        assertEquals(8, setting.get(), "超范围应被钳制到 max");
        assertEquals(2, changes.get());

        settings.resetAll();
        assertEquals(5, setting.get(), "resetAll 应恢复默认值");
        assertEquals(3, changes.get());
    }

    @Test
    void translationKeysFollowModuleAndSettingIds() {
        Settings settings = new Settings("auto-sprint", () -> {
        });
        BoolSetting attached = settings.add(new BoolSetting("pause", true));
        assertEquals("dango.setting.auto-sprint.pause.name", attached.nameKey());
        assertEquals("dango.setting.auto-sprint.pause.desc", attached.descriptionKey());

        BoolSetting standalone = new BoolSetting("pause", true);
        assertEquals("dango.setting.pause.name", standalone.nameKey());
        assertEquals("dango.setting.pause.desc", standalone.descriptionKey());
    }
}
