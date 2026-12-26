package dev.nova.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.List;

public final class ModeSetting extends Setting<String> {
    public final List<String> modes;

    public ModeSetting(String name, String... modes) {
        super(name, modes[0]);
        this.modes = List.of(modes);
    }

    public boolean is(String mode) { return value.equals(mode); }

    public void cycle(int direction) {
        value = modes.get(Math.floorMod(modes.indexOf(value) + direction, modes.size()));
    }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }

    @Override
    public void fromJson(JsonElement json) {
        if (modes.contains(json.getAsString())) value = json.getAsString();
    }
}
