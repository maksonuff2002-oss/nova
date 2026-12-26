package dev.nova.hud;

import dev.nova.NovaClient;
import dev.nova.render.RenderUtils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public final class Watermark extends HudElement {
    public Watermark() { super("Watermark", 0.01f, 0.015f); }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean editing) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        int ping = entry == null ? 0 : entry.getLatency();
        String title = NovaClient.NAME;
        String info = "  |  " + mc.getCurrentFps() + " FPS  |  " + ping + " ms  |  "
                + mc.player.getGameProfile().getName();
        w = RenderUtils.width(title) + RenderUtils.width(info) + 14;
        h = 18;
        float x = x(), y = y();
        panel(ctx, x, y, w, h);
        RenderUtils.text(ctx, title, x + 7, y + 5, accent.get());
        RenderUtils.text(ctx, info, x + 7 + RenderUtils.width(title), y + 5, 0xFFECECF4);
    }
}
