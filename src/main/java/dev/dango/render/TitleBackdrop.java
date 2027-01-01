package dev.dango.render;

import dev.dango.i18n.Lang;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/**
 * 启动界面（{@code TitleScreen}）背景：纯黑底 + 居中的《健康游戏忠告》标准文字。
 *
 * <p>文字由游戏字体实时绘制，不依赖截图或贴图资源，并跟随 {@link Lang} 的当前语言切换。
 * 标题、版本号与按钮仍由原版 {@code TitleScreen} 绘制在最上层。</p>
 */
public final class TitleBackdrop {
    /** 标准《健康游戏忠告》正文，共四句（来自新闻出版总署 2003 年通知，属固定文本）。 */
    public static final List<String> NOTICE_KEYS = List.of(
            "dango.title.notice.line1",
            "dango.title.notice.line2",
            "dango.title.notice.line3",
            "dango.title.notice.line4"
    );

    /** 基准设计尺寸（GUI 坐标），实际按窗口大小等比缩放。 */
    private static final float BASE_WIDTH = 480.0F;
    private static final float BASE_HEIGHT = 270.0F;
    private static final float BLOCK_HEIGHT = 96.0F;
    private static final float TITLE_SCALE = 1.6F;
    private static final float TITLE_GAP = 34.0F;
    private static final float LINE_HEIGHT = 16.0F;

    private TitleBackdrop() {
    }

    /** 在 {@code TitleScreen} 绘制背景的位置调用：铺黑底并居中绘制忠告文字。 */
    public static void render(DrawContext context) {
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();
        if (screenWidth <= 0 || screenHeight <= 0) return;

        context.fill(0, 0, screenWidth, screenHeight, 0xFF000000);

        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        if (textRenderer == null) return;

        float scale = Math.max(0.75F, Math.min(2.5F,
                Math.min(screenWidth / BASE_WIDTH, screenHeight / BASE_HEIGHT)));
        float startY = (screenHeight - BLOCK_HEIGHT * scale) / 2.0F;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(screenWidth / 2.0F, startY);
        context.getMatrices().scale(scale, scale);

        context.getMatrices().pushMatrix();
        context.getMatrices().scale(TITLE_SCALE, TITLE_SCALE);
        context.drawCenteredTextWithShadow(textRenderer, noticeTitle(), 0, 0, 0xFFFFFFFF);
        context.getMatrices().popMatrix();

        float y = TITLE_GAP;
        for (String line : noticeLines()) {
            context.drawCenteredTextWithShadow(textRenderer, line, 0, (int) y, 0xFFD0D0D0);
            y += LINE_HEIGHT;
        }
        context.getMatrices().popMatrix();
    }

    /** 标题文本（跟随当前语言）。 */
    public static String noticeTitle() {
        return Lang.getOr("dango.title.notice.title", "健康游戏忠告");
    }

    /** 四句正文（跟随当前语言，空行会被跳过）。 */
    public static List<String> noticeLines() {
        List<String> lines = new ArrayList<>(NOTICE_KEYS.size());
        for (String key : NOTICE_KEYS) {
            String line = Lang.getOr(key, "");
            if (!line.isBlank()) lines.add(line);
        }
        return lines;
    }
}
