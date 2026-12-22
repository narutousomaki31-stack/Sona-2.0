package dev.sona;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.List;

public final class Modules {
    public static final Module ZOOM = new Module("Zoom", "Visual", "Factor", 4, 2, 10);
    public static final Module SPRINT = new Module("Toggle Sprint", "Movement", null, 0, 0, 0);
    public static final Module FPS = new Module("FPS", "HUD", "Height", 6, 0, 300);
    public static final Module COORDS = new Module("Coordinates", "HUD", "Height", 18, 0, 300);
    public static final Module KEYS = new Module("Keystrokes", "HUD", "Height", 48, 0, 300);
    public static final Module ARMOR = new Module("Armor Status", "HUD", "Height", 120, 0, 300);
    public static final List<Module> ALL = List.of(ZOOM, SPRINT, FPS, COORDS, KEYS, ARMOR);
    public static boolean zooming;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("sona.json");

    static { ZOOM.enabled = true; ZOOM.key = 67; }

    static void load() {
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            for (Module m : ALL) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                m.enabled = o.get("enabled").getAsBoolean();
                m.key = o.get("key").getAsInt();
                m.value = Math.clamp(o.get("value").getAsFloat(), m.min, m.max);
            }
        } catch (Exception ignored) { }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("key", m.key);
            o.addProperty("value", m.value);
            root.add(m.name, o);
        }
        try { Files.writeString(FILE, root.toString()); } catch (Exception e) { e.printStackTrace(); }
    }
}
