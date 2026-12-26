package dev.nova.module.visual;

import dev.nova.event.Events;
import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.render.RenderUtils;
import dev.nova.render.WorldDraw;
import dev.nova.setting.*;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.List;

public final class JumpCircles extends Module {
    private static final int SEGMENTS = 64;
    private final NumberSetting radius = add(new NumberSetting("Radius", 1.2f, 0.5f, 3, 0.1f));
    private final NumberSetting duration = add(new NumberSetting("Duration", 0.9f, 0.3f, 3, 0.1f));
    private final ColorSetting color = add(new ColorSetting("Color", 0xD07C6CFF));
    private final List<Circle> circles = new ArrayList<>();

    private record Circle(Vec3d pos, long start) {}

    public JumpCircles() {
        super("Jump Circles", Category.WORLD);
        on(Events.Jump.class, e -> {
            // позиция прошлого тика ещё на земле
            var p = mc.player;
            circles.add(new Circle(new Vec3d(p.getX(), p.prevY + 0.02, p.getZ()), System.currentTimeMillis()));
        });
        on(Events.World.class, this::render);
    }

    private void render(Events.World event) {
        long now = System.currentTimeMillis();
        float life = duration.get() * 1000;
        circles.removeIf(c -> now - c.start > life);
        if (circles.isEmpty()) return;
        WorldDraw.quads(event.context(), (buffer, matrix) -> {
            for (Circle c : circles) {
                float t = (now - c.start) / life;
                float ease = 1 - (float) Math.pow(1 - t, 3);
                float outer = radius.get() * ease;
                float inner = Math.max(0, outer - 0.22f);
                int bright = RenderUtils.withAlpha(color.get(), color.opacity * (1 - t));
                int clear = RenderUtils.withAlpha(color.get(), 0);
                for (int i = 0; i < SEGMENTS; i++) {
                    double a = Math.PI * 2 * i / SEGMENTS, b = Math.PI * 2 * (i + 1) / SEGMENTS;
                    WorldDraw.vertex(buffer, matrix, c.pos.x + Math.cos(a) * inner, c.pos.y, c.pos.z + Math.sin(a) * inner, clear);
                    WorldDraw.vertex(buffer, matrix, c.pos.x + Math.cos(a) * outer, c.pos.y, c.pos.z + Math.sin(a) * outer, bright);
                    WorldDraw.vertex(buffer, matrix, c.pos.x + Math.cos(b) * outer, c.pos.y, c.pos.z + Math.sin(b) * outer, bright);
                    WorldDraw.vertex(buffer, matrix, c.pos.x + Math.cos(b) * inner, c.pos.y, c.pos.z + Math.sin(b) * inner, clear);
                }
            }
        });
    }
}
