package dev.nova.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class RenderUtils {
    private static final ShaderProgramKey RECT = new ShaderProgramKey(
            Identifier.of("nova", "core/rect"), VertexFormats.POSITION_TEXTURE_COLOR, Defines.EMPTY);

    /** Общая прозрачность (используется для fade-анимации GUI). */
    public static float alpha = 1f;

    private RenderUtils() {}

    public static int withAlpha(int color, float a) {
        int value = MathHelper.clamp((int) (a * 255), 0, 255);
        return (value << 24) | (color & 0xFFFFFF);
    }

    private static int faded(int color) {
        return ((int) ((color >>> 24) * alpha) << 24) | (color & 0xFFFFFF);
    }

    public static void rect(DrawContext ctx, float x, float y, float w, float h, float radius, int color) {
        draw(ctx, x, y, w, h, radius, 0, 0, color, color, color, color);
    }

    /** Цвета: левый верх, правый верх, правый низ, левый низ. */
    public static void gradient(DrawContext ctx, float x, float y, float w, float h, float radius,
                                int tl, int tr, int br, int bl) {
        draw(ctx, x, y, w, h, radius, 0, 0, tl, tr, br, bl);
    }

    public static void outline(DrawContext ctx, float x, float y, float w, float h, float radius,
                               float thickness, int color) {
        draw(ctx, x, y, w, h, radius, 0, thickness, color, color, color, color);
    }

    /** Мягкая тень или неоновое свечение вокруг прямоугольника. */
    public static void shadow(DrawContext ctx, float x, float y, float w, float h, float radius,
                              float softness, int color) {
        draw(ctx, x, y, w, h, radius, softness, 0, color, color, color, color);
    }

    private static void draw(DrawContext ctx, float x, float y, float w, float h, float radius,
                             float softness, float thickness, int tl, int tr, int br, int bl) {
        if (w <= 0 || h <= 0) return;
        ctx.draw(); // сбрасываем накопленный текст и заливки, чтобы сохранить порядок слоёв
        ShaderProgram program = RenderSystem.setShader(RECT);
        if (program == null) return;
        program.getUniform("HalfSize").set(w / 2f, h / 2f);
        program.getUniform("Radius").set(Math.min(radius, Math.min(w, h) / 2f));
        program.getUniform("Softness").set(softness);
        program.getUniform("Thickness").set(thickness);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();

        float pad = softness + 1f;
        float x1 = x - pad, y1 = y - pad, x2 = x + w + pad, y2 = y + h + pad;
        float hw = w / 2f + pad, hh = h / 2f + pad;
        Matrix4f matrix = ctx.getMatrices().peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance()
                .begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        buffer.vertex(matrix, x1, y1, 0).texture(-hw, -hh).color(faded(tl));
        buffer.vertex(matrix, x1, y2, 0).texture(-hw, hh).color(faded(bl));
        buffer.vertex(matrix, x2, y2, 0).texture(hw, hh).color(faded(br));
        buffer.vertex(matrix, x2, y1, 0).texture(hw, -hh).color(faded(tr));
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void text(DrawContext ctx, String s, float x, float y, int color) {
        int c = faded(color);
        if ((c >>> 24) < 8) return; // при alpha < 4 игра рисует текст непрозрачным
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.drawText(MinecraftClient.getInstance().textRenderer, s, 0, 0, c, false);
        ctx.getMatrices().pop();
    }

    public static int width(String s) {
        return MinecraftClient.getInstance().textRenderer.getWidth(s);
    }

    /** Scissor с учётом текущих масштаба и смещения матрицы. */
    public static void scissor(DrawContext ctx, float x, float y, float w, float h) {
        Matrix4f m = ctx.getMatrices().peek().getPositionMatrix();
        Vector3f a = m.transformPosition(new Vector3f(x, y, 0));
        Vector3f b = m.transformPosition(new Vector3f(x + w, y + h, 0));
        ctx.enableScissor((int) a.x, (int) a.y, (int) Math.ceil(b.x), (int) Math.ceil(b.y));
    }
}
