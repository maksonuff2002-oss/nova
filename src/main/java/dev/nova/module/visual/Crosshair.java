package dev.nova.module.visual;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.render.Animation;
import dev.nova.render.RenderUtils;
import dev.nova.setting.*;
import net.minecraft.client.gui.DrawContext;

public final class Crosshair extends Module {
    private final NumberSetting size = add(new NumberSetting("Size", 4, 1, 15, 0.5f));
    private final NumberSetting thickness = add(new NumberSetting("Thickness", 1, 0.5f, 4, 0.5f));
    private final NumberSetting gap = add(new NumberSetting("Gap", 2, 0, 10, 0.5f));
    private final BooleanSetting dynamic = add(new BooleanSetting("Dynamic", true));
    private final BooleanSetting dot = add(new BooleanSetting("Dot", false));
    private final ColorSetting color = add(new ColorSetting("Color", 0xFFFFFFFF));
    private final Animation spread = new Animation(14, 0);

    public Crosshair() { super("Custom Crosshair", Category.VISUALS); }

    /** Вызывается из InGameHudMixin вместо ванильного прицела. */
    public void render(DrawContext ctx) {
        if (mc.player == null || !mc.options.getPerspective().isFirstPerson()) return;
        float target = 0;
        if (dynamic.get()) {
            var v = mc.player.getVelocity();
            target += (float) Math.min(Math.hypot(v.x, v.z) * 14, 5);
            if (!mc.player.isOnGround()) target += 3;
        }
        float g = gap.get() + spread.update(target);
        float s = size.get(), t = thickness.get();
        float cx = ctx.getScaledWindowWidth() / 2f, cy = ctx.getScaledWindowHeight() / 2f;
        int c = color.get();
        RenderUtils.rect(ctx, cx - g - s, cy - t / 2, s, t, 0, c);
        RenderUtils.rect(ctx, cx + g, cy - t / 2, s, t, 0, c);
        RenderUtils.rect(ctx, cx - t / 2, cy - g - s, t, s, 0, c);
        RenderUtils.rect(ctx, cx - t / 2, cy + g, t, s, 0, c);
        if (dot.get()) RenderUtils.rect(ctx, cx - t / 2, cy - t / 2, t, t, t / 2, c);
    }
}
