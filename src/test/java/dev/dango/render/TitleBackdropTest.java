package dev.dango.render;

import dev.dango.i18n.Lang;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 校验标题界面背景使用的《健康游戏忠告》文本：两套语言都必须有标题与四句正文；
 * 实际绘制效果需在 runClient 中人工确认。
 */
class TitleBackdropTest {
    @Test
    void noticeTextExistsInBothLanguages() {
        for (String code : List.of("zh_cn", "en_us")) {
            Lang.setLanguage(code);
            assertFalse(TitleBackdrop.noticeTitle().isBlank(), code + " 缺少忠告标题");
            List<String> lines = TitleBackdrop.noticeLines();
            assertEquals(4, lines.size(), code + " 应包含四句忠告正文");
            for (String line : lines) {
                assertTrue(!line.isBlank() && !line.startsWith("dango.title."),
                        code + " 的忠告正文缺失翻译: " + line);
            }
        }
        Lang.setLanguage("zh_cn");
    }
}
