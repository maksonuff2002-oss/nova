package dev.nova.module.visual;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.setting.BooleanSetting;

public final class NoRender extends Module {
    public final BooleanSetting hurtCam = add(new BooleanSetting("No HurtCam", true));
    public final BooleanSetting fire = add(new BooleanSetting("No Fire Overlay", true));
    public final BooleanSetting totem = add(new BooleanSetting("No Totem Particles", true));

    public NoRender() { super("NoRender", Category.MISC); }

    public static NoRender active() {
        var manager = dev.nova.NovaClient.modules();
        if (manager == null) return null;
        NoRender module = manager.get(NoRender.class);
        return module.isEnabled() ? module : null;
    }
}
