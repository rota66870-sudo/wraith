package com.venice.wraith.core;

import com.google.gson.*;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class ConfigManager {

    private static File file;

    private ConfigManager() {}

    public static void init() {
        file = new File(Minecraft.getMinecraft().mcDataDir, "config/wraith.json");
        File dir = file.getParentFile();
        if (dir != null && !dir.exists()) dir.mkdirs();
    }

    public static boolean exists() { return file != null && file.exists(); }

    public static void save() {
        if (file == null) return;
        try {
            JsonObject root = new JsonObject();
            JsonObject mods = new JsonObject();
            for (Module m : ModuleManager.INSTANCE.getModules()) {
                JsonObject entry = new JsonObject();
                entry.addProperty("enabled", m.isEnabled());
                JsonObject values = new JsonObject();
                for (Setting s : m.getSettings()) {
                    if (s.isBool()) values.addProperty(s.getName(), s.getFlag());
                    else values.addProperty(s.getName(), s.getValue());
                }
                entry.add("settings", values);
                mods.add(m.getName(), entry);
            }
            root.add("modules", mods);
            PrintWriter w = new PrintWriter(file, "UTF-8");
            w.println(new GsonBuilder().setPrettyPrinting().create().toJson(root));
            w.close();
        } catch (Exception ignored) {}
    }

    public static void load() {
        if (file == null || !file.exists()) return;
        try {
            JsonObject root = new JsonParser().parse(
                    new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject mods = root.getAsJsonObject("modules");
            if (mods == null) return;
            for (Module m : ModuleManager.INSTANCE.getModules()) {
                JsonElement el = mods.get(m.getName());
                if (el == null || !el.isJsonObject()) continue;
                JsonObject entry = el.getAsJsonObject();
                JsonObject values = entry.getAsJsonObject("settings");
                if (values != null) {
                    for (Setting s : m.getSettings()) {
                        JsonElement v = values.get(s.getName());
                        if (v == null) continue;
                        if (s.isBool()) s.setFlag(v.getAsBoolean());
                        else s.setValue(v.getAsFloat());
                    }
                }
                if (entry.has("enabled") && entry.get("enabled").getAsBoolean()) m.setEnabled(true, false);
            }
        } catch (Exception ignored) {}
    }
}
