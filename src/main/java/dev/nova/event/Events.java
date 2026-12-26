package dev.nova.event;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;

public final class Events {
    private Events() {}

    public record Tick() {}
    public record Hud(DrawContext context, float tickDelta) {}
    public record World(WorldRenderContext context) {}
    public record Attack(LivingEntity target) {}
    public record Jump() {}
    public record Click(int button) {}
}
