package dev.nova.module.visual;

import dev.nova.event.Events;
import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.render.RenderUtils;
import dev.nova.render.WorldDraw;
import dev.nova.setting.*;
import net.minecraft.util.math.Vec3d;

public final class ChinaHat extends Module {
    private static final int SEGMENTS = 48;
    private final NumberSetting radius = add(new NumberSetting("Radius", 0.6f, 0.3f, 1.2f, 0.05f));
    private final NumberSetting height = add(new NumberSetting("Height", 0.3f, 0.1f, 0.8f, 0.05f));
    private final ColorSetting color = add(new ColorSetting("Color", 0x907C6CFF));

    public ChinaHat() {
        super("China Hat", Category.VISUALS);
        on(Events.World.class, this::render);
    }

    private void render(Events.World event) {
        var player = mc.player;
        if (player == null || mc.options.getPerspective().isFirstPerson() || player.isInvisible()) return;
        float delta = event.context().tickCounter().getTickDelta(false);
        Vec3d base = player.getLerpedPos(delta).add(0, player.getHeight() + 0.05, 0);
        int tip = RenderUtils.withAlpha(color.get(), Math.min(1, color.opacity + 0.3f));
        int rim = color.get();
        WorldDraw.quads(event.context(), (buffer, matrix) -> {
            for (int i = 0; i < SEGMENTS; i++) {
                double a = Math.PI * 2 * i / SEGMENTS, b = Math.PI * 2 * (i + 1) / SEGMENTS;
                double r = radius.get();
                // треугольник конуса как вырожденный квад
                WorldDraw.vertex(buffer, matrix, base.x, base.y + height.get(), base.z, tip);
                WorldDraw.vertex(buffer, matrix, base.x + Math.cos(a) * r, base.y, base.z + Math.sin(a) * r, rim);
                WorldDraw.vertex(buffer, matrix, base.x + Math.cos(b) * r, base.y, base.z + Math.sin(b) * r, rim);
                WorldDraw.vertex(buffer, matrix, base.x, base.y + height.get(), base.z, tip);
            }
        });
    }
}
