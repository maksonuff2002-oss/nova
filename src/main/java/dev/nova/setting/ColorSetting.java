package dev.nova.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.awt.Color;

/** ARGB-цвет; HSB хранится отдельно, чтобы оттенок не терялся на чёрном и сером. */
public final class ColorSetting extends Setting<Integer> {
    public float hue, saturation, brightness, opacity;

    public ColorSetting(String name, int argb) {
        super(name, argb);
        set(argb);
    }

    @Override
    public void set(Integer argb) {
        value = argb;
        float[] hsb = Color.RGBtoHSB((argb >> 16) & 255, (argb >> 8) & 255, argb & 255, null);
        hue = hsb[0];
        saturation = hsb[1];
        brightness = hsb[2];
        opacity = (argb >>> 24) / 255f;
    }

    public void applyHsb() {
        value = (Math.round(opacity * 255) << 24) | (Color.HSBtoRGB(hue, saturation, brightness) & 0xFFFFFF);
    }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement json) { set(json.getAsInt()); }
}
