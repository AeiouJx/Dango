package dev.dango.module.modules;

import dev.dango.module.Category;
import dev.dango.module.Module;

/**
 * 死亡后自动点击「重生」，省去死亡界面的等待。
 */
public final class AutoRespawnModule extends Module {
    public AutoRespawnModule() {
        super(Category.PLAYER, "auto-respawn");
    }

    @Override
    public void tick() {
        if (mc.player == null) return;
        if (mc.player.isDead()) {
            mc.player.requestRespawn();
        }
    }
}
