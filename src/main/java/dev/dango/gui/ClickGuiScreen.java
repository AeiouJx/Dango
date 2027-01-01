package dev.dango.gui;

import dev.dango.DangoClient;
import dev.dango.config.ConfigManager;
import dev.dango.i18n.Lang;
import dev.dango.input.Keybinds;
import dev.dango.module.Category;
import dev.dango.module.Module;
import dev.dango.module.Modules;
import dev.dango.render.Render2D;
import dev.dango.render.Theme;
import dev.dango.setting.BoolSetting;
import dev.dango.setting.DoubleSetting;
import dev.dango.setting.EnumSetting;
import dev.dango.setting.IntSetting;
import dev.dango.setting.Setting;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * ClickGUI：左栏分类、中栏模块列表、右栏模块设置。
 *
 * <p>操作：左键点击模块切换开关，右键只选中查看设置；设置面板内可直接改布尔/枚举/数值，
 * 点击「按键」一行后按下新按键即可绑定热键（ESC 取消绑定）。</p>
 */
public final class ClickGuiScreen extends Screen {
    private static final int HEADER_H = 30;
    private static final int SIDEBAR_W = 94;
    private static final int LIST_W = 150;
    private static final int CAT_H = 24;
    private static final int ROW_H = 20;

    private record Hit(int x1, int y1, int x2, int y2, IntConsumer onClick) {
        boolean contains(int x, int y) {
            return x >= x1 && y >= y1 && x < x2 && y < y2;
        }
    }

    private final List<Hit> hits = new ArrayList<>();

    private Category selectedCategory;
    private Module selectedModule;
    private Module awaitingBind;

    private Setting<?> dragSlider;
    private int dragBarX1;
    private int dragBarW;

    private int px, py, pw, ph;
    private int listX, listY, listW, listH;
    private int setX, setY, setW, setH;
    private int scroll;

    public ClickGuiScreen() {
        super(Text.literal("Dango"));
        this.selectedCategory = defaultCategory();
        this.selectedModule = firstModule(this.selectedCategory);
    }

    public ClickGuiScreen(Category category, Module module) {
        super(Text.literal("Dango"));
        this.selectedCategory = category != null ? category : defaultCategory();
        this.selectedModule = module != null ? module : firstModule(this.selectedCategory);
    }

    private static Category defaultCategory() {
        for (Category category : Category.ALL) {
            if (!Modules.get().byCategory(category).isEmpty()) return category;
        }
        return Category.ALL.get(0);
    }

    private static Module firstModule(Category category) {
        List<Module> modules = Modules.get().byCategory(category);
        return modules.isEmpty() ? null : modules.get(0);
    }

    private void selectCategory(Category category) {
        selectedCategory = category;
        selectedModule = firstModule(category);
        awaitingBind = null;
        scroll = 0;
    }

    @Override
    protected void init() {
        pw = Math.min(560, Math.max(360, width - 32));
        ph = Math.min(360, Math.max(220, height - 32));
        px = (width - pw) / 2;
        py = (height - ph) / 2;

        listX = px + SIDEBAR_W + 1;
        listY = py + HEADER_H;
        listW = LIST_W;
        listH = ph - HEADER_H;

        setX = listX + listW + 1;
        setY = py + HEADER_H;
        setW = px + pw - setX;
        setH = ph - HEADER_H;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, Theme.BACKDROP);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        hits.clear();
        renderBackground(ctx, mouseX, mouseY, delta);

        // 窗口阴影、底板、标题栏与描边
        Render2D.rect(ctx, px + 3, py + 4, px + pw + 3, py + ph + 4, 0x55000000);
        Render2D.rect(ctx, px, py, px + pw, py + ph, Theme.WINDOW);
        Render2D.rect(ctx, px, py, px + pw, py + HEADER_H, Theme.HEADER);
        Render2D.rect(ctx, px, py + HEADER_H - 1, px + pw, py + HEADER_H, Theme.OUTLINE);
        Render2D.accentBar(ctx, px, py, HEADER_H, Theme.ACCENT);
        Render2D.outline(ctx, px, py, px + pw, py + ph, Theme.OUTLINE);

        // 标题
        int titleWidth = textRenderer.getWidth("Dango");
        Render2D.text(ctx, textRenderer, "Dango", px + 12, py + 9, Theme.ACCENT, false);
        Render2D.text(ctx, textRenderer, "v" + DangoClient.VERSION, px + 12 + titleWidth + 6, py + 11, Theme.TEXT_DIM, false);

        // HUD 编辑按钮
        int hudX2 = px + pw - 10;
        int hudX1 = hudX2 - 46;
        int hudY1 = py + 7;
        int hudY2 = py + 23;
        boolean hudHover = mouseX >= hudX1 && mouseX < hudX2 && mouseY >= hudY1 && mouseY < hudY2;
        Render2D.rect(ctx, hudX1, hudY1, hudX2, hudY2, hudHover ? Theme.ACCENT : Theme.ROW_HOVER);
        Render2D.textCenteredInRect(ctx, textRenderer, Lang.get("dango.gui.hud"), hudX1, hudY1, hudX2, hudY2,
                hudHover ? Theme.WINDOW : Theme.TEXT, false);
        hits.add(new Hit(hudX1, hudY1, hudX2, hudY2, button -> {
            if (button == 0) DangoClient.mc().setScreen(new HudEditorScreen());
        }));

        renderSidebar(ctx, mouseX, mouseY);
        renderModuleList(ctx, mouseX, mouseY);
        renderSettings(ctx, mouseX, mouseY);
    }

    private void renderSidebar(DrawContext ctx, int mouseX, int mouseY) {
        Render2D.rect(ctx, px + 1, py + HEADER_H, px + SIDEBAR_W, py + ph - 1, Theme.PANEL);

        int y = py + HEADER_H + 6;
        for (Category category : Category.ALL) {
            if (y + CAT_H > py + ph - 4) break;
            boolean selected = category == selectedCategory;
            boolean hover = mouseX >= px + 1 && mouseX < px + SIDEBAR_W && mouseY >= y && mouseY < y + CAT_H;

            if (selected) {
                Render2D.rect(ctx, px + 1, y, px + SIDEBAR_W, y + CAT_H, Theme.ROW_SELECTED);
                Render2D.accentBar(ctx, px + 1, y + 4, CAT_H - 8, Theme.ACCENT);
            } else if (hover) {
                Render2D.rect(ctx, px + 1, y, px + SIDEBAR_W, y + CAT_H, Theme.ROW_HOVER);
            }

            int count = Modules.get().byCategory(category).size();
            int textY = y + (CAT_H - textRenderer.fontHeight) / 2;
            Render2D.text(ctx, textRenderer, category.name(), px + 14, textY, selected ? Theme.ACCENT : Theme.TEXT, false);
            Render2D.textRight(ctx, textRenderer, String.valueOf(count), px + SIDEBAR_W - 8, textY, Theme.TEXT_DIM, false);

            final Category target = category;
            hits.add(new Hit(px + 1, y, px + SIDEBAR_W, y + CAT_H, button -> selectCategory(target)));
            y += CAT_H;
        }
    }

    private void renderModuleList(DrawContext ctx, int mouseX, int mouseY) {
        List<Module> modules = Modules.get().byCategory(selectedCategory);
        int maxScroll = Math.max(0, modules.size() * ROW_H + 8 - listH);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        int rowY = listY + 4 - scroll;
        for (Module module : modules) {
            int top = rowY;
            int bottom = rowY + ROW_H;
            boolean visible = bottom > listY && top < listY + listH;
            if (visible) {
                boolean selected = module == selectedModule;
                boolean hover = mouseX >= listX && mouseX < listX + listW && mouseY >= top && mouseY < bottom;

                if (selected) {
                    Render2D.rect(ctx, listX, top, listX + listW, bottom, Theme.ROW_SELECTED);
                    Render2D.accentBar(ctx, listX, top + 3, ROW_H - 6, Theme.ACCENT);
                } else if (hover) {
                    Render2D.rect(ctx, listX, top, listX + listW, bottom, Theme.ROW_HOVER);
                }

                // 开关圆点
                int dotColor = module.isEnabled() ? Theme.ACCENT : Theme.TRACK;
                int midY = top + ROW_H / 2;
                Render2D.rect(ctx, listX + 12, midY - 2, listX + 16, midY + 2, dotColor);

                int textY = top + (ROW_H - textRenderer.fontHeight) / 2;
                Render2D.text(ctx, textRenderer, module.name(), listX + 24, textY,
                        module.isEnabled() ? Theme.TEXT : Theme.TEXT_DIM, false);
                if (module.getKeybind() != Keybinds.NONE) {
                    Render2D.textRight(ctx, textRenderer, Keybinds.keyName(module.getKeybind()),
                            listX + listW - 8, textY, Theme.TEXT_DIM, false);
                }

                final Module target = module;
                hits.add(new Hit(listX, top, listX + listW, bottom, button -> {
                    selectedModule = target;
                    awaitingBind = null;
                    if (button == 0) target.toggle();
                }));
            }
            rowY += ROW_H;
        }

        if (modules.isEmpty()) {
            Render2D.textCentered(ctx, textRenderer, Lang.get("dango.gui.empty"),
                    listX + listW / 2, listY + 26, Theme.TEXT_DIM, false);
        }

        // 列表与设置面板之间的分隔线
        Render2D.rect(ctx, listX + listW, py + HEADER_H, listX + listW + 1, py + ph - 1, Theme.OUTLINE);
    }

    private void renderSettings(DrawContext ctx, int mouseX, int mouseY) {
        Render2D.rect(ctx, setX, setY, setX + setW, setY + setH, Theme.PANEL);

        if (selectedModule == null) {
            Render2D.textCentered(ctx, textRenderer, Lang.get("dango.gui.select-module"),
                    setX + setW / 2, setY + setH / 2 - 4, Theme.TEXT_DIM, false);
            return;
        }

        Module module = selectedModule;
        int left = setX + 14;
        int right = setX + setW - 14;
        int bottomLimit = setY + setH - 10;

        // 模块标题 + 状态
        Render2D.text(ctx, textRenderer, module.name(), left, setY + 12, module.isEnabled() ? Theme.ACCENT : Theme.TEXT, false);
        Render2D.textRight(ctx, textRenderer,
                Lang.get(module.isEnabled() ? "dango.command.state.on" : "dango.command.state.off"),
                right, setY + 12, module.isEnabled() ? Theme.OK : Theme.TEXT_DIM, false);
        String description = module.description().getString();
        if (!description.isEmpty()) {
            Render2D.text(ctx, textRenderer, description, left, setY + 26, Theme.TEXT_DIM, false);
        }
        Render2D.rect(ctx, setX, setY + 40, setX + setW, setY + 41, Theme.OUTLINE);

        int y = setY + 50;

        // 按键绑定行
        if (y + 22 < bottomLimit) {
            boolean binding = awaitingBind == module;
            boolean hover = mouseX >= left - 8 && mouseX < right + 8 && mouseY >= y - 3 && mouseY < y + 19;
            if (hover || binding) Render2D.rect(ctx, left - 8, y - 3, right + 8, y + 19, Theme.ROW_HOVER);
            Render2D.text(ctx, textRenderer, Lang.get("dango.gui.keybind"), left, y + 3, Theme.TEXT, false);
            String keyText = binding ? Lang.get("dango.gui.keybind.waiting") : Keybinds.keyName(module.getKeybind());
            Render2D.textRight(ctx, textRenderer, keyText, right, y + 3, binding ? Theme.ACCENT : Theme.TEXT_DIM, false);
            hits.add(new Hit(left - 8, y - 3, right + 8, y + 19, button -> {
                if (button == 0) awaitingBind = (awaitingBind == module ? null : module);
            }));
            y += 30;
        }

        if (module.settings().isEmpty()) {
            if (y < bottomLimit) {
                Render2D.text(ctx, textRenderer, Lang.get("dango.gui.no-settings"), left, y, Theme.TEXT_DIM, false);
            }
            return;
        }

        for (Setting<?> setting : module.settings().all()) {
            if (y > bottomLimit) break;
            String label = setting.name().getString();

            if (setting instanceof BoolSetting bool) {
                Render2D.text(ctx, textRenderer, label, left, y, Theme.TEXT, false);
                int pillW = 24;
                int pillH = 12;
                int pillX1 = right - pillW;
                int pillY = y;
                Render2D.rect(ctx, pillX1, pillY, right, pillY + pillH, bool.get() ? Theme.ACCENT : Theme.TRACK);
                int knobX = bool.get() ? right - pillH + 2 : pillX1 + 2;
                Render2D.rect(ctx, knobX, pillY + 2, knobX + pillH - 4, pillY + pillH - 2, Theme.TEXT);
                hits.add(new Hit(left - 8, y - 4, right + 8, y + pillH + 4, button -> {
                    if (button == 0) bool.toggle();
                }));
                y += 24;
            } else if (setting instanceof EnumSetting<?> enumSetting) {
                Render2D.text(ctx, textRenderer, label, left, y, Theme.TEXT, false);
                Render2D.textRight(ctx, textRenderer, enumSetting.displayValue(), right, y, Theme.ACCENT_DIM, false);
                hits.add(new Hit(left - 8, y - 4, right + 8, y + textRenderer.fontHeight + 6, button -> {
                    if (button == 0) enumSetting.cycle();
                }));
                y += 22;
            } else if (setting instanceof DoubleSetting doubleSetting) {
                Render2D.text(ctx, textRenderer, label, left, y, Theme.TEXT, false);
                Render2D.textRight(ctx, textRenderer, doubleSetting.displayValue(), right, y, Theme.ACCENT_DIM, false);
                int barX1 = left;
                int barX2 = right;
                int barY = y + 14;
                float progress = (float) ((doubleSetting.get() - doubleSetting.min()) / (doubleSetting.max() - doubleSetting.min()));
                Render2D.bar(ctx, barX1, barY, barX2, barY + 3, progress, Theme.TRACK, Theme.ACCENT);
                int knobX = barX1 + Math.round((barX2 - barX1) * Math.max(0.0F, Math.min(1.0F, progress)));
                Render2D.rect(ctx, knobX - 2, barY - 2, knobX + 2, barY + 5, Theme.TEXT);
                hits.add(new Hit(barX1 - 4, barY - 6, barX2 + 4, barY + 8, button -> {
                    if (button == 0) beginSlider(doubleSetting, barX1, barX2 - barX1, mouseX);
                }));
                y += 34;
            } else if (setting instanceof IntSetting intSetting) {
                Render2D.text(ctx, textRenderer, label, left, y, Theme.TEXT, false);
                Render2D.textRight(ctx, textRenderer, intSetting.displayValue(), right, y, Theme.ACCENT_DIM, false);
                int barX1 = left;
                int barX2 = right;
                int barY = y + 14;
                float progress = (intSetting.get() - intSetting.min()) / (float) (intSetting.max() - intSetting.min());
                Render2D.bar(ctx, barX1, barY, barX2, barY + 3, progress, Theme.TRACK, Theme.ACCENT);
                int knobX = barX1 + Math.round((barX2 - barX1) * Math.max(0.0F, Math.min(1.0F, progress)));
                Render2D.rect(ctx, knobX - 2, barY - 2, knobX + 2, barY + 5, Theme.TEXT);
                hits.add(new Hit(barX1 - 4, barY - 6, barX2 + 4, barY + 8, button -> {
                    if (button == 0) beginSlider(intSetting, barX1, barX2 - barX1, mouseX);
                }));
                y += 34;
            } else {
                Render2D.text(ctx, textRenderer, label, left, y, Theme.TEXT, false);
                Render2D.textRight(ctx, textRenderer, setting.displayValue(), right, y, Theme.TEXT_DIM, false);
                y += 22;
            }
        }

        if (awaitingBind == module) {
            Render2D.textCentered(ctx, textRenderer, Lang.get("dango.gui.keybind.hint"),
                    setX + setW / 2, setY + setH - 16, Theme.ACCENT, false);
        }
    }

    private void beginSlider(Setting<?> setting, int barX1, int barW, int mouseX) {
        dragSlider = setting;
        dragBarX1 = barX1;
        dragBarW = barW;
        applySlider(mouseX);
    }

    private void applySlider(int mouseX) {
        if (dragSlider == null || dragBarW <= 0) return;
        double t = Math.max(0.0, Math.min(1.0, (mouseX - dragBarX1) / (double) dragBarW));
        if (dragSlider instanceof DoubleSetting doubleSetting) {
            doubleSetting.setQuantized(doubleSetting.min() + t * (doubleSetting.max() - doubleSetting.min()));
        } else if (dragSlider instanceof IntSetting intSetting) {
            intSetting.setQuantized(intSetting.min() + t * (intSetting.max() - intSetting.min()));
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int mx = (int) click.x();
        int my = (int) click.y();

        // 等待绑定按键时，屏蔽面板点击
        if (awaitingBind != null) return true;

        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit hit = hits.get(i);
            if (hit.contains(mx, my)) {
                hit.onClick().accept(click.button());
                return true;
            }
        }
        if (mx < px || mx >= px + pw || my < py || my >= py + ph) {
            close();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (dragSlider != null) {
            applySlider((int) click.x());
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragSlider != null) {
            dragSlider = null;
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= listX && mouseX < listX + listW && mouseY >= listY && mouseY < listY + listH) {
            scroll -= (int) Math.round(verticalAmount * ROW_H);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (awaitingBind != null && selectedModule != null) {
            if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
                awaitingBind = null;
                return true;
            }
            selectedModule.setKeybind(input.key());
            awaitingBind = null;
            return true;
        }
        if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() {
        ConfigManager.save();
        super.removed();
    }
}
