package dev.nova.module;

import dev.nova.hud.*;
import dev.nova.module.visual.*;
import java.util.List;

public final class ModuleManager {
    private final List<Module> modules = List.of(
            new Crosshair(), new ChinaHat(), new Trails(),
            new Watermark(), new Keystrokes(), new ArmorHud(), new PotionHud(), new TargetHud(),
            new JumpCircles(), new Fullbright(),
            new NoRender());

    public List<Module> all() { return modules; }

    public List<HudElement> hud() {
        return modules.stream().filter(HudElement.class::isInstance).map(HudElement.class::cast).toList();
    }

    public <T extends Module> T get(Class<T> type) {
        for (Module m : modules) if (type.isInstance(m)) return type.cast(m);
        throw new IllegalStateException("Unknown module " + type);
    }

    /** Для миксинов: безопасно, даже если мод ещё не инициализирован. */
    public static boolean enabled(Class<? extends Module> type) {
        ModuleManager manager = dev.nova.NovaClient.modules();
        return manager != null && manager.get(type).isEnabled();
    }
}
