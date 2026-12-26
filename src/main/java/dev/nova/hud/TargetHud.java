package dev.nova.hud;

import dev.nova.event.Events;
import dev.nova.render.Animation;
import dev.nova.render.RenderUtils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.MathHelper;
import java.util.Locale;

public final class TargetHud extends HudElement {
    private final Animation health = new Animation(8, 1);
    private final Animation visibility = new Animation(12, 0);
    private LivingEntity target;
    private long lastSeen;

    public TargetHud() {
        super("TargetHUD", 0.56f, 0.56f);
        w = 140;
        h = 40;
        on(Events.Attack.class, e -> select(e.target()));
        on(Events.Tick.class, e -> {
            if (mc.targetedEntity instanceof LivingEntity living) select(living);
            if (target != null && target.getWorld() != mc.world) target = null;
        });
    }

    private void select(LivingEntity entity) {
        if (entity instanceof ArmorStandEntity) return;
        if (entity != target) health.set(entity.getHealth() / entity.getMaxHealth());
        target = entity;
        lastSeen = System.currentTimeMillis();
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean editing) {
        boolean active = target != null && !target.isRemoved() && System.currentTimeMillis() - lastSeen < 3000;
        LivingEntity shown = editing && !active ? mc.player : target;
        float v = editing ? 1 : visibility.update(active ? 1 : 0);
        if (shown == null || v < 0.02f) return;

        float previousAlpha = RenderUtils.alpha;
        RenderUtils.alpha *= v;
        float x = x(), y = y();
        panel(ctx, x, y, w, h);
        if (shown instanceof AbstractClientPlayerEntity player) {
            PlayerSkinDrawer.draw(ctx, player.getSkinTextures(), (int) x + 5, (int) y + 5, 30);
        } else {
            // у мобов нет скина: показываем уменьшенную модель
            int size = (int) MathHelper.clamp(26 / Math.max(shown.getHeight(), shown.getWidth()), 5, 30);
            InventoryScreen.drawEntity(ctx, (int) x + 5, (int) y + 4, (int) x + 35, (int) y + 36,
                    size, 0.0625f, x + 20, y + 20, shown);
        }
        float hp = shown.getHealth() + shown.getAbsorptionAmount();
        float part = health.update(MathHelper.clamp(shown.getHealth() / shown.getMaxHealth(), 0, 1));
        RenderUtils.text(ctx, mc.textRenderer.trimToWidth(shown.getName().getString(), 96), x + 40, y + 6, 0xFFFFFFFF);
        RenderUtils.text(ctx, String.format(Locale.ROOT, "%.1f HP  %.1f m", hp, mc.player.distanceTo(shown)),
                x + 40, y + 17, 0xFFAAAAC0);
        RenderUtils.rect(ctx, x + 40, y + 30, 94, 5, 2.5f, 0xFF2A2A35);
        RenderUtils.rect(ctx, x + 40, y + 30, 94 * part, 5, 2.5f, accent.get());
        RenderUtils.alpha = previousAlpha;
    }
}
