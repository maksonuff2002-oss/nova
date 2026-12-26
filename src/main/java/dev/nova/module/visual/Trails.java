package dev.nova.module.visual;

import dev.nova.event.Events;
import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.render.RenderUtils;
import dev.nova.render.WorldDraw;
import dev.nova.setting.*;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public final class Trails extends Module {
    private final NumberSetting length = add(new NumberSetting("Length", 0.8f, 0.2f, 3, 0.1f));
    private final ModeSetting style = add(new ModeSetting("Style", "Ribbon", "Line"));
    private final ColorSetting color = add(new ColorSetting("Color", 0xA07C6CFF));
    private final ArrayDeque<Point> points = new ArrayDeque<>();
    private Object world;

    private record Point(Vec3d pos, long time) {}

    public Trails() {
        super("Trails", Category.VISUALS);
        on(Events.World.class, this::render);
    }

    @Override
    public void setEnabled(boolean value) {
        super.setEnabled(value);
        if (points != null) points.clear();
    }

    private void render(Events.World event) {
        if (mc.player == null) return;
        if (world != mc.world) {
            world = mc.world;
            points.clear();
        }
        long now = System.currentTimeMillis();
        Vec3d pos = mc.player.getLerpedPos(event.context().tickCounter().getTickDelta(false));
        Point last = points.peekLast();
        if (last != null && last.pos.squaredDistanceTo(pos) > 64) points.clear(); // телепорт
        if (last == null || last.pos.squaredDistanceTo(pos) > 0.0025) points.add(new Point(pos, now));
        float life = length.get() * 1000;
        while (!points.isEmpty() && now - points.peekFirst().time > life) points.pollFirst();
        if (points.size() < 2) return;

        List<Point> list = new ArrayList<>(points);
        boolean ribbon = style.is("Ribbon");
        float bottom = ribbon ? 0.15f : 0.9f;
        float top = ribbon ? mc.player.getHeight() * 0.7f : 0.96f;
        WorldDraw.quads(event.context(), (buffer, matrix) -> {
            for (int i = 1; i < list.size(); i++) {
                Point a = list.get(i - 1), b = list.get(i);
                int ca = RenderUtils.withAlpha(color.get(), color.opacity * (1 - (now - a.time) / life));
                int cb = RenderUtils.withAlpha(color.get(), color.opacity * (1 - (now - b.time) / life));
                WorldDraw.vertex(buffer, matrix, a.pos.x, a.pos.y + bottom, a.pos.z, ca);
                WorldDraw.vertex(buffer, matrix, a.pos.x, a.pos.y + top, a.pos.z, ca);
                WorldDraw.vertex(buffer, matrix, b.pos.x, b.pos.y + top, b.pos.z, cb);
                WorldDraw.vertex(buffer, matrix, b.pos.x, b.pos.y + bottom, b.pos.z, cb);
            }
        });
    }
}
