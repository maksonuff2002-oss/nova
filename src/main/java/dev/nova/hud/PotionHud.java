package dev.nova.hud;

import dev.nova.render.RenderUtils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class PotionHud extends HudElement {
    public PotionHud() { super("PotionHUD", 0.01f, 0.3f); }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean editing) {
        if (mc.player == null) return;
        List<StatusEffectInstance> effects = new ArrayList<>(mc.player.getStatusEffects());
        if (effects.isEmpty() && editing) effects.add(new StatusEffectInstance(StatusEffects.SPEED, 1200));
        if (effects.isEmpty()) return;
        effects.sort(Comparator.comparingInt(StatusEffectInstance::getDuration).reversed());
        w = 120;
        h = effects.size() * 22 + 4;
        float x = x(), y = y();
        panel(ctx, x, y, w, h);
        for (int i = 0; i < effects.size(); i++) {
            StatusEffectInstance effect = effects.get(i);
            int rowY = (int) y + 3 + i * 22;
            ctx.drawSpriteStretched(RenderLayer::getGuiTextured,
                    mc.getStatusEffectSpriteManager().getSprite(effect.getEffectType()), (int) x + 4, rowY + 1, 18, 18);
            String name = effect.getEffectType().value().getName().getString();
            if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
            int seconds = effect.getDuration() / 20;
            String time = effect.isInfinite() ? "∞" : String.format("%d:%02d", seconds / 60, seconds % 60);
            RenderUtils.text(ctx, mc.textRenderer.trimToWidth(name, 90), x + 26, rowY + 1, 0xFFECECF4);
            RenderUtils.text(ctx, time, x + 26, rowY + 11,
                    !effect.isInfinite() && seconds < 10 ? 0xFFFF6060 : accent.get());
        }
    }
}
