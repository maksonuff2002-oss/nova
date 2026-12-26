package dev.nova.gui;

import dev.nova.NovaClient;
import dev.nova.hud.HudElement;
import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.render.Animation;
import dev.nova.render.RenderUtils;
import dev.nova.setting.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;
import java.util.*;

public final class ClickGuiScreen extends Screen {
    private static final int W = 400, H = 250, SIDE = 96, ROW = 24, LINE = 16, PICKER = 76;
    private static final int ACCENT = 0xFF7C6CFF, TEXT = 0xFFECECF4, MUTED = 0xFF8B8B9E;

    private static Category category = Category.VISUALS;

    private final Animation open = new Animation(14, 0);
    private final Animation tabY = new Animation(16, category.ordinal() * 22);
    private final Animation tabSlide = new Animation(14, 1);
    private final Animation scroll = new Animation(18, 0);
    private final Map<Module, Animation> toggles = new HashMap<>();
    private final Set<Module> expanded = new HashSet<>();
    private final List<Hit> hits = new ArrayList<>();

    private String search = "";
    private float scrollTarget, maxScroll;
    private boolean closing, editorOnly;
    private ColorSetting openColor;
    private Drag activeDrag;
    private HudElement dragged;
    private float dragDx, dragDy;
    private boolean snapX, snapY;

    /** Кликабельная область, пересобирается каждый кадр. */
    private record Hit(float x, float y, float w, float h, Click action) {
        boolean contains(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }
    private interface Click { void run(double mx, double my, int button); }
    private interface Drag { void move(double mx, double my); }

    public ClickGuiScreen() { super(Text.literal("Nova ClickGUI")); }

    private float left() { return (width - W) / 2f; }
    private float top() { return (height - H) / 2f; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        client.gameRenderer.renderBlur(); // сила зависит от настройки "Размытие фона меню"
        client.getFramebuffer().beginWrite(false);
        RenderUtils.gradient(ctx, 0, 0, width, height, 0,
                0x50101020, 0x50101020, 0x90201848, 0x90201848);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float t = open.update(closing ? 0 : 1);
        if (closing && t < 0.02f) {
            client.setScreen(null);
            return;
        }
        RenderUtils.alpha = t;
        renderBackground(ctx, mouseX, mouseY, delta);
        renderHud(ctx, delta);
        hits.clear();

        if (editorOnly) {
            RenderUtils.text(ctx, "HUD Editor — перетаскивайте элементы, Tab вернёт меню", 8, 8, TEXT);
        } else {
            float scale = 0.9f + 0.1f * t;
            ctx.getMatrices().push();
            ctx.getMatrices().translate(width / 2f, height / 2f, 0);
            ctx.getMatrices().scale(scale, scale, 1);
            ctx.getMatrices().translate(-width / 2f, -height / 2f, 0);
            renderWindow(ctx, mouseX, mouseY);
            ctx.getMatrices().pop();
        }
        ctx.draw();
        RenderUtils.alpha = 1;
    }

    private void renderHud(DrawContext ctx, float delta) {
        if (client.player == null) return;
        if (dragged != null) {
            if (snapX) ctx.fill(width / 2, 0, width / 2 + 1, height, 0x807C6CFF);
            if (snapY) ctx.fill(0, height / 2, width, height / 2 + 1, 0x807C6CFF);
        }
        for (HudElement e : NovaClient.modules().hud()) {
            if (!e.isEnabled()) continue;
            e.render(ctx, delta, true);
            RenderUtils.outline(ctx, e.x() - 2, e.y() - 2, e.width() + 4, e.height() + 4, 6, 1,
                    e == dragged ? ACCENT : 0x50FFFFFF);
        }
    }

    private void renderWindow(DrawContext ctx, int mouseX, int mouseY) {
        float x = left(), y = top();
        RenderUtils.shadow(ctx, x, y + 4, W, H, 12, 16, 0x90000000);
        RenderUtils.shadow(ctx, x, y, W, H, 12, 7, 0x407C6CFF);
        RenderUtils.rect(ctx, x, y, W, H, 12, 0xE6121219);
        RenderUtils.outline(ctx, x, y, W, H, 12, 1, ACCENT);
        RenderUtils.text(ctx, NovaClient.NAME.toUpperCase(Locale.ROOT), x + 14, y + 14, ACCENT);

        // поиск
        float sx = x + SIDE, sy = y + 8, sw = W - SIDE - 10;
        RenderUtils.rect(ctx, sx, sy, sw, 20, 6, 0xFF1C1C27);
        boolean caret = System.currentTimeMillis() / 500 % 2 == 0;
        RenderUtils.text(ctx, search.isEmpty() ? "Поиск модулей..." : search + (caret ? "_" : ""),
                sx + 8, sy + 6, search.isEmpty() ? MUTED : TEXT);

        // категории
        float highlight = tabY.update(category.ordinal() * 22);
        if (search.isEmpty()) RenderUtils.rect(ctx, x + 8, y + 36 + highlight, SIDE - 16, 20, 6, 0x407C6CFF);
        for (Category c : Category.values()) {
            float cy = y + 36 + c.ordinal() * 22;
            RenderUtils.text(ctx, c.title, x + 16, cy + 6, c == category ? TEXT : MUTED);
            hits.add(new Hit(x + 8, cy, SIDE - 16, 20, (mx, my, b) -> {
                if (category != c) tabSlide.set(0);
                category = c;
                search = "";
                scrollTarget = 0;
                scroll.set(0);
            }));
        }
        RenderUtils.rect(ctx, x + 8, y + H - 28, SIDE - 16, 20, 6, 0xFF1C1C27);
        RenderUtils.text(ctx, "Edit HUD", x + 16, y + H - 22, TEXT);
        hits.add(new Hit(x + 8, y + H - 28, SIDE - 16, 20, (mx, my, b) -> editorOnly = true));

        // список модулей
        float listY = y + 34, listH = H - 42;
        float offset = scroll.update(scrollTarget);
        float slide = (1 - tabSlide.update(1)) * 18;
        int firstHit = hits.size();
        RenderUtils.scissor(ctx, sx, listY, sw, listH);
        float cy = listY - offset;
        String query = search.toLowerCase(Locale.ROOT);
        for (Module m : NovaClient.modules().all()) {
            if (query.isEmpty() ? m.category != category : !m.name.toLowerCase(Locale.ROOT).contains(query)) continue;
            float cardH = ROW;
            if (expanded.contains(m)) for (Setting<?> s : m.settings) cardH += settingHeight(s);
            renderModule(ctx, m, sx + slide, cy, sw, cardH);
            cy += cardH + 4;
        }
        ctx.disableScissor();
        maxScroll = Math.max(0, cy + offset - listY - listH);
        scrollTarget = MathHelper.clamp(scrollTarget, 0, maxScroll);

        // обрезаем клики по скрытым прокруткой элементам
        for (int i = hits.size() - 1; i >= firstHit; i--) {
            Hit h = hits.get(i);
            float y1 = Math.max(h.y, listY), y2 = Math.min(h.y + h.h, listY + listH);
            if (y2 <= y1) hits.remove(i);
            else hits.set(i, new Hit(h.x, y1, h.w, y2 - y1, h.action));
        }
    }

    private void renderModule(DrawContext ctx, Module m, float x, float y, float w, float h) {
        float on = toggles.computeIfAbsent(m, k -> new Animation(16, k.isEnabled() ? 1 : 0))
                .update(m.isEnabled() ? 1 : 0);
        RenderUtils.rect(ctx, x, y, w, h, 7, 0xFF1A1A24);
        RenderUtils.text(ctx, m.name, x + 9, y + 8, m.isEnabled() ? TEXT : MUTED);
        if (!m.settings.isEmpty()) RenderUtils.text(ctx, expanded.contains(m) ? "-" : "+", x + w - 42, y + 8, MUTED);
        toggleSwitch(ctx, x + w - 28, y + 7, on);
        // переключатель добавлен первым, чтобы иметь приоритет над строкой
        hits.add(new Hit(x + w - 30, y, 30, ROW, (mx, my, b) -> m.toggle()));
        hits.add(new Hit(x, y, w - 30, ROW, (mx, my, b) -> {
            if (b == 0 && mx < x + w - 50) m.toggle();
            else if (!expanded.remove(m)) expanded.add(m);
        }));
        if (!expanded.contains(m)) return;
        float cy = y + ROW;
        for (Setting<?> s : m.settings) {
            renderSetting(ctx, s, x + 10, cy, w - 20);
            cy += settingHeight(s);
        }
    }

    private void toggleSwitch(DrawContext ctx, float x, float y, float on) {
        int off = 0xFF34343F;
        RenderUtils.rect(ctx, x, y, 19, 10, 5, on > 0.5f ? ACCENT : off);
        RenderUtils.rect(ctx, x + 1.5f + 9 * on, y + 1.5f, 7, 7, 3.5f, TEXT);
    }

    private int settingHeight(Setting<?> s) {
        return s == openColor ? LINE + PICKER : LINE;
    }

    private void renderSetting(DrawContext ctx, Setting<?> s, float x, float y, float w) {
        RenderUtils.text(ctx, s.name, x, y + 4, MUTED);
        switch (s) {
            case BooleanSetting b -> {
                toggleSwitch(ctx, x + w - 19, y + 3, b.get() ? 1 : 0);
                hits.add(new Hit(x, y, w, LINE, (mx, my, btn) -> b.set(!b.get())));
            }
            case NumberSetting n -> {
                float bx = x + w - 90;
                float part = (n.get() - n.min) / (n.max - n.min);
                String value = n.step >= 1 ? String.valueOf(Math.round(n.get())) : String.format(Locale.ROOT, "%.2f", n.get());
                RenderUtils.text(ctx, value, bx - RenderUtils.width(value) - 6, y + 4, TEXT);
                RenderUtils.rect(ctx, bx, y + 6, 90, 4, 2, 0xFF34343F);
                RenderUtils.rect(ctx, bx, y + 6, 90 * part, 4, 2, ACCENT);
                RenderUtils.rect(ctx, bx + 90 * part - 3.5f, y + 4.5f, 7, 7, 3.5f, TEXT);
                hits.add(new Hit(bx - 4, y, 98, LINE, (mx, my, btn) -> startDrag(mx, my,
                        (px, py) -> n.set(n.min + (float) MathHelper.clamp((px - bx) / 90, 0, 1) * (n.max - n.min)))));
            }
            case ModeSetting mode -> {
                String label = "< " + mode.get() + " >";
                RenderUtils.text(ctx, label, x + w - RenderUtils.width(label), y + 4, TEXT);
                hits.add(new Hit(x, y, w, LINE, (mx, my, btn) -> mode.cycle(btn == 1 ? -1 : 1)));
            }
            case ColorSetting c -> {
                RenderUtils.rect(ctx, x + w - 19, y + 3, 19, 10, 3, c.get());
                RenderUtils.outline(ctx, x + w - 19, y + 3, 19, 10, 3, 1, 0x80FFFFFF);
                hits.add(new Hit(x, y, w, LINE, (mx, my, btn) -> openColor = openColor == c ? null : c));
                if (openColor == c) renderPicker(ctx, c, x, y + LINE, w);
            }
            default -> {}
        }
    }

    private void renderPicker(DrawContext ctx, ColorSetting c, float x, float y, float w) {
        float boxH = PICKER - 6;
        float boxW = w - 36;
        int pure = 0xFF000000 | Color.HSBtoRGB(c.hue, 1, 1);
        RenderUtils.gradient(ctx, x, y, boxW, boxH, 0, -1, pure, pure, -1);
        RenderUtils.gradient(ctx, x, y, boxW, boxH, 0, 0, 0, 0xFF000000, 0xFF000000);
        RenderUtils.outline(ctx, x + c.saturation * boxW - 3, y + (1 - c.brightness) * boxH - 3, 6, 6, 3, 1, -1);

        float hx = x + boxW + 6, ax = hx + 18;
        for (int i = 0; i < 6; i++) {
            int a = 0xFF000000 | Color.HSBtoRGB(i / 6f, 1, 1);
            int b = 0xFF000000 | Color.HSBtoRGB((i + 1) / 6f, 1, 1);
            RenderUtils.gradient(ctx, hx, y + i * boxH / 6, 12, boxH / 6, 0, a, a, b, b);
        }
        int rgb = c.get() & 0xFFFFFF;
        RenderUtils.gradient(ctx, ax, y, 12, boxH, 0, 0xFF000000 | rgb, 0xFF000000 | rgb, rgb, rgb);
        RenderUtils.rect(ctx, hx - 1, y + c.hue * boxH - 1, 14, 2, 1, -1);
        RenderUtils.rect(ctx, ax - 1, y + (1 - c.opacity) * boxH - 1, 14, 2, 1, -1);

        hits.add(new Hit(x, y, boxW, boxH, (mx, my, b) -> startDrag(mx, my, (px, py) -> {
            c.saturation = (float) MathHelper.clamp((px - x) / boxW, 0, 1);
            c.brightness = 1 - (float) MathHelper.clamp((py - y) / boxH, 0, 1);
            c.applyHsb();
        })));
        hits.add(new Hit(hx, y, 12, boxH, (mx, my, b) -> startDrag(mx, my, (px, py) -> {
            c.hue = (float) MathHelper.clamp((py - y) / boxH, 0, 0.999);
            c.applyHsb();
        })));
        hits.add(new Hit(ax, y, 12, boxH, (mx, my, b) -> startDrag(mx, my, (px, py) -> {
            c.opacity = 1 - (float) MathHelper.clamp((py - y) / boxH, 0, 1);
            c.applyHsb();
        })));
    }

    private void startDrag(double mx, double my, Drag drag) {
        activeDrag = drag;
        drag.move(mx, my);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (closing) return true;
        if (!editorOnly) {
            // переключатель категории/модуля: берём первую подходящую область
            for (Hit h : List.copyOf(hits)) {
                if (h.contains(mx, my)) {
                    h.action.run(mx, my, button);
                    return true;
                }
            }
            if (mx >= left() && mx < left() + W && my >= top() && my < top() + H) return true;
        }
        List<HudElement> hud = NovaClient.modules().hud();
        for (int i = hud.size() - 1; i >= 0; i--) {
            HudElement e = hud.get(i);
            if (e.isEnabled() && mx >= e.x() && mx < e.x() + e.width() && my >= e.y() && my < e.y() + e.height()) {
                dragged = e;
                dragDx = (float) mx - e.x();
                dragDy = (float) my - e.y();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (activeDrag != null) {
            activeDrag.move(mx, my);
        } else if (dragged != null) {
            float nx = Math.round((mx - dragDx) / 5f) * 5f;
            float ny = Math.round((my - dragDy) / 5f) * 5f;
            snapX = Math.abs(nx + dragged.width() / 2f - width / 2f) < 7;
            snapY = Math.abs(ny + dragged.height() / 2f - height / 2f) < 7;
            if (snapX) nx = (width - dragged.width()) / 2f;
            if (snapY) ny = (height - dragged.height()) / 2f;
            dragged.moveTo(nx, ny);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        activeDrag = null;
        dragged = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scrollTarget = MathHelper.clamp(scrollTarget - (float) vertical * 28, 0, maxScroll);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_ESCAPE || NovaClient.guiKey.matchesKey(key, scanCode)) {
            close();
        } else if (key == GLFW.GLFW_KEY_TAB) {
            editorOnly = !editorOnly;
        } else if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
        }
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (!editorOnly && search.length() < 24 && chr >= ' ') {
            search += chr;
            scrollTarget = 0;
        }
        return true;
    }

    @Override
    public void close() {
        closing = true;
        activeDrag = null;
        dragged = null;
    }

    @Override
    public void removed() {
        RenderUtils.alpha = 1;
        NovaClient.config().save();
    }

    @Override
    public boolean shouldPause() { return false; }
}
