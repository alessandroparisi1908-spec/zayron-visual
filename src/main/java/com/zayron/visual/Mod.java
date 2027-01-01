package com.zayron.visual;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Mth;
import java.nio.file.*;
import java.util.*;

public final class Mod {
    public static final class Setting {
        public final String name;
        public final boolean color;
        public final float min, max;
        public float value, h, s, v;
        Setting(String name, float value, float min, float max) {
            this.name = name; this.value = value; this.min = min; this.max = max; this.color = false;
        }
        Setting(String name, float h, float s, float v, boolean isColor) {
            this.name = name; this.h = h; this.s = s; this.v = v; this.color = true; this.min = 0; this.max = 1;
        }
        public int rgb() { return 0xFF000000 | Mth.hsvToRgb(Math.min(h, 0.999f), s, v); }
    }

    public static final Map<String, Mod> ALL = new LinkedHashMap<>();
    public final String name;
    public boolean on;
    public float anim;
    public final List<Setting> settings = new ArrayList<>();

    private Mod(String name, boolean on) { this.name = name; this.on = on; this.anim = on ? 1 : 0; }

    private static Mod add(String name, boolean on) {
        Mod m = new Mod(name, on);
        ALL.put(name, m);
        return m;
    }
    private Mod num(String n, float v, float min, float max) { settings.add(new Setting(n, v, min, max)); return this; }
    private Mod col(String n, float h, float s, float v) { settings.add(new Setting(n, h, s, v, true)); return this; }

    public static boolean on(String name) { return ALL.get(name).on; }
    public static float num(String name, int i) { return ALL.get(name).settings.get(i).value; }
    public static int color(String name, int i) { return ALL.get(name).settings.get(i).rgb(); }
    public static int accent() { return color("Tema", 0); }

    static {
        add("Reach Visual", false);
        add("Hit Particles", true).num("Quantita", 1, 1, 5);
        add("Criticals", false);
        add("Combo Counter", true);
        add("CPS Display", true);
        add("FPS Display", true);
        add("Ping Display", true);
        add("Armor HUD", true);
        add("Swing Animation", true).num("Durata (tick)", 9, 4, 20);
        add("Jump Circle", true).num("Raggio", 0.8f, 0.3f, 2).num("Punti", 24, 8, 48);
        add("Hand Animation", false).num("X", 0, -0.5f, 0.5f).num("Y", 0, -0.5f, 0.5f).num("Z", 0, -0.5f, 0.5f);
        add("Custom Crosshair", true).num("Lunghezza", 5, 2, 12).num("Spazio", 3, 0, 8).num("Spessore", 1, 1, 3).col("Colore", 0.76f, 0.7f, 1);
        add("Totem Spirit", true);
        add("Keystrokes", true);
        add("Coordinate", false);
        add("Pozioni", false);
        add("Velocita", false);
        add("Zoom", true).num("Ingrandimento", 4, 2, 10);
        add("Watermark", true);
        add("Pannello Server", true);
        add("Badge", true);
        add("Messaggi Chat", true);
        add("Tema", true).col("Colore accento", 0.76f, 0.72f, 0.95f).num("Opacita pannelli", 0.92f, 0.5f, 1).num("Velocita animazioni", 0.25f, 0.05f, 1);
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("zayronvisual.json"); }

    public static void load() {
        try {
            if (!Files.exists(file())) return;
            JsonObject root = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            for (Mod m : ALL.values()) {
                if (!root.has(m.name)) continue;
                JsonArray a = root.getAsJsonArray(m.name);
                m.on = a.get(0).getAsBoolean();
                m.anim = m.on ? 1 : 0;
                int i = 1;
                for (Setting s : m.settings) {
                    if (s.color) { s.h = a.get(i++).getAsFloat(); s.s = a.get(i++).getAsFloat(); s.v = a.get(i++).getAsFloat(); }
                    else s.value = a.get(i++).getAsFloat();
                }
            }
        } catch (Exception e) {
            System.err.println("[Zayron] Config non leggibile: " + e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Mod m : ALL.values()) {
            JsonArray a = new JsonArray();
            a.add(m.on);
            for (Setting s : m.settings) {
                if (s.color) { a.add(s.h); a.add(s.s); a.add(s.v); } else a.add(s.value);
            }
            root.add(m.name, a);
        }
        try { Files.writeString(file(), root.toString()); }
        catch (Exception e) { System.err.println("[Zayron] Config non salvata: " + e); }
    }
}
