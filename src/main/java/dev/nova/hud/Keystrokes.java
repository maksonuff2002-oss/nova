package dev.nova.hud;

import dev.nova.event.Events;
import dev.nova.render.Animation;
import dev.nova.render.RenderUtils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import java.util.ArrayDeque;

public final class Keystrokes extends HudElement {
    private final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private final Animation[] anim = new Animation[7];

    public Keystrokes() {
        super("Keystrokes", 0.01f, 0.6f);
        w = 70;
        h = 88;
        for (int i = 0; i < anim.length; i++) anim[i] = new Animation(22, 0);
        dev.nova.NovaClient.BUS.subscribe(Events.Click.class, e -> {
            if (e.button() == 0) left.add(System.currentTimeMillis());
            if (e.button() == 1) right.add(System.currentTimeMillis());
            cps(left);
            cps(right);
        });
    }

    private static int cps(ArrayDeque<Long> clicks) {
        long limit = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peekFirst() < limit) clicks.pollFirst();
        return clicks.size();
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean editing) {
        float x = x(), y = y();
        var o = mc.options;
        key(ctx, 0, o.forwardKey, "W", x + 24, y, 22, 22);
        key(ctx, 1, o.leftKey, "A", x, y + 24, 22, 22);
        key(ctx, 2, o.backKey, "S", x + 24, y + 24, 22, 22);
        key(ctx, 3, o.rightKey, "D", x + 48, y + 24, 22, 22);
        key(ctx, 4, o.attackKey, "LMB " + cps(left), x, y + 48, 34, 22);
        key(ctx, 5, o.useKey, "RMB " + cps(right), x + 36, y + 48, 34, 22);
        key(ctx, 6, o.jumpKey, "SPACE", x, y + 72, 70, 16);
    }

    private void key(DrawContext ctx, int i, KeyBinding key, String label, float x, float y, float kw, float kh) {
        float p = anim[i].update(key.isPressed() ? 1 : 0);
        float inset = p * 1.2f;
        RenderUtils.rect(ctx, x + inset, y + inset, kw - inset * 2, kh - inset * 2, 5, background.get());
        RenderUtils.rect(ctx, x + inset, y + inset, kw - inset * 2, kh - inset * 2, 5,
                RenderUtils.withAlpha(accent.get(), p * 0.85f));
        RenderUtils.text(ctx, label, x + (kw - RenderUtils.width(label)) / 2f, y + (kh - 8) / 2f, 0xFFFFFFFF);
    }
}
