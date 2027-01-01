package dev.dango.module.modules;

import dev.dango.module.Category;
import dev.dango.module.Module;
import dev.dango.setting.BoolSetting;

/**
 * 自动疾跑：向前移动时保持疾跑状态。
 * 作为「Movement 分类 + 设置项 + tick 回调」的参考实现。
 */
public final class AutoSprintModule extends Module {
    private final BoolSetting pauseWhileSneaking = settings().add(new BoolSetting("pause-while-sneaking", true));
    private final BoolSetting pauseWhileUsingItem = settings().add(new BoolSetting("pause-while-using-item", true));

    public AutoSprintModule() {
        super(Category.MOVEMENT, "auto-sprint");
    }

    @Override
    public void tick() {
        if (mc.player == null || mc.world == null) return;
        if (mc.player.forwardSpeed <= 0.0F) return;
        if (pauseWhileSneaking.get() && mc.player.isSneaking()) return;
        if (pauseWhileUsingItem.get() && mc.player.isUsingItem()) return;
        mc.player.setSprinting(true);
    }
}
