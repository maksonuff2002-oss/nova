package dev.nova.module;

import dev.nova.NovaClient;
import dev.nova.setting.Setting;
import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    public final String name;
    public final Category category;
    public final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;

    protected Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean value) { enabled = value; }
    public void toggle() { setEnabled(!enabled); }

    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    /** Подписка на событие, срабатывает только пока модуль включён. */
    protected <E> void on(Class<E> type, Consumer<E> handler) {
        NovaClient.BUS.subscribe(type, e -> {
            if (enabled) handler.accept(e);
        });
    }
}
