package dev.nova.hud;

import dev.nova.event.Events;
import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.render.RenderUtils;
import dev.nova.setting.ColorSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public abstract class HudElement extends Module {
    /** Позиция в долях экрана, чтобы переживать смену разрешения и GUI Scale. */
    public float relX, relY;
    protected float w = 80, h = 20;
    protected final ColorSetting accent = add(new ColorSetting("Accent", 0xFF7C6CFF));
    protected final ColorSetting background = add(new ColorSetting("Background", 0xC0121219));

    protected HudElement(String name, float relX, float relY) {
        super(name, Category.HUD);
        this.relX = relX;
        this.relY = relY;
        setEnabled(true);
        on(Events.Hud.class, e -> render(e.context(), e.tickDelta(), false));
    }

    /** editing = true в редакторе: элемент должен показать превью, даже если данных нет. */
    public abstract void render(DrawContext ctx, float tickDelta, boolean editing);

    public float width() { return w; }
    public float height() { return h; }
    public float x() { return MathHelper.clamp(relX * mc.getWindow().getScaledWidth(), 0, Math.max(0, mc.getWindow().getScaledWidth() - w)); }
    public float y() { return MathHelper.clamp(relY * mc.getWindow().getScaledHeight(), 0, Math.max(0, mc.getWindow().getScaledHeight() - h)); }

    public void moveTo(float x, float y) {
        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        relX = MathHelper.clamp(x, 0, Math.max(0, sw - w)) / sw;
        relY = MathHelper.clamp(y, 0, Math.max(0, sh - h)) / sh;
    }

    protected void panel(DrawContext ctx, float x, float y, float width, float height) {
        RenderUtils.shadow(ctx, x, y + 2, width, height, 6, 8, 0x70000000);
        RenderUtils.rect(ctx, x, y, width, height, 6, background.get());
        RenderUtils.outline(ctx, x, y, width, height, 6, 1, RenderUtils.withAlpha(accent.get(), 0.5f));
    }
}
