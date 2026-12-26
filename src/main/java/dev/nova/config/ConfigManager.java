package dev.nova.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.nova.hud.HudElement;
import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import dev.nova.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ConfigManager {
    private static final Logger LOG = LoggerFactory.getLogger("nova");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final ModuleManager modules;
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("nova.json");

    public ConfigManager(ModuleManager modules) { this.modules = modules; }

    public void load() {
        if (!Files.exists(file)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            for (Module m : modules.all()) {
                if (!root.has(m.name)) continue;
                JsonObject data = root.getAsJsonObject(m.name);
                if (data.has("enabled")) m.setEnabled(data.get("enabled").getAsBoolean());
                if (m instanceof HudElement hud && data.has("x") && data.has("y")) {
                    hud.relX = data.get("x").getAsFloat();
                    hud.relY = data.get("y").getAsFloat();
                }
                for (Setting<?> s : m.settings) {
                    if (data.has(s.name)) s.fromJson(data.get(s.name));
                }
            }
        } catch (IOException | RuntimeException e) {
            LOG.warn("Не удалось прочитать конфиг {}, используются настройки по умолчанию", file, e);
        }
    }

    public void save() {
        JsonObject root = new JsonObject();
        for (Module m : modules.all()) {
            JsonObject data = new JsonObject();
            data.addProperty("enabled", m.isEnabled());
            if (m instanceof HudElement hud) {
                data.addProperty("x", hud.relX);
                data.addProperty("y", hud.relY);
            }
            for (Setting<?> s : m.settings) data.add(s.name, s.toJson());
            root.add(m.name, data);
        }
        try {
            Path tmp = file.resolveSibling("nova.json.tmp");
            Files.writeString(tmp, GSON.toJson(root));
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOG.error("Не удалось сохранить конфиг", e);
        }
    }
}
