package dev.nova.module.visual;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.setting.NumberSetting;

/** Гамма подменяется только на время расчёта lightmap, options.txt не меняется. */
public final class Fullbright extends Module {
    public final NumberSetting strength = add(new NumberSetting("Strength", 15, 2, 20, 1));
    /** true, пока выполняется LightmapTextureManager.update (поток рендера). */
    public static boolean updatingLightmap;

    public Fullbright() { super("Fullbright", Category.WORLD); }
}
