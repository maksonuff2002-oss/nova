package dev.nova.hud;

import dev.nova.render.RenderUtils;
import dev.nova.setting.ModeSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import java.util.ArrayList;
import java.util.List;

public final class ArmorHud extends HudElement {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
    private final ModeSetting format = add(new ModeSetting("Durability", "Percent", "Value"));

    public ArmorHud() {
        super("ArmorHUD", 0.62f, 0.86f);
        h = 32;
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean editing) {
        if (mc.player == null) return;
        List<ItemStack> items = new ArrayList<>();
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (!stack.isEmpty()) items.add(stack);
        }
        if (items.isEmpty() && editing) items.add(new ItemStack(Items.DIAMOND_CHESTPLATE));
        if (items.isEmpty()) return;
        w = items.size() * 28 + 4;
        float x = x(), y = y();
        panel(ctx, x, y, w, h);
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            int ix = (int) x + 8 + i * 28, iy = (int) y + 3;
            ctx.drawItem(stack, ix, iy);
            String label;
            int color = 0xFFECECF4;
            if (stack.isDamageable()) {
                int remaining = stack.getMaxDamage() - stack.getDamage();
                float part = remaining / (float) stack.getMaxDamage();
                label = format.is("Percent") ? Math.round(part * 100) + "%" : String.valueOf(remaining);
                color = 0xFF000000 | java.awt.Color.HSBtoRGB(part / 3f, 0.8f, 1f);
            } else {
                label = stack.getCount() > 1 ? "x" + stack.getCount() : "";
            }
            ctx.getMatrices().push();
            ctx.getMatrices().translate(ix + 8, iy + 19, 0);
            ctx.getMatrices().scale(0.75f, 0.75f, 1);
            RenderUtils.text(ctx, label, -RenderUtils.width(label) / 2f, 0, color);
            ctx.getMatrices().pop();
        }
    }
}
