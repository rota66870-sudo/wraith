package com.venice.wraith.core;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {

    protected static final Minecraft mc = Minecraft.getMinecraft();

    private final String name, description;
    private final Category category;
    private final boolean defaultOn;
    private final List<Setting> settings = new ArrayList<Setting>();

    private boolean enabled, registered;
    public boolean expanded;

    public Module(String name, String description, Category category, boolean defaultOn) {
        this.name = name; this.description = description;
        this.category = category; this.defaultOn = defaultOn;
    }

    public enum Category { COMBAT, MOVE, MISC }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public boolean isDefaultOn() { return defaultOn; }
    public List<Setting> getSettings() { return settings; }

    protected Setting add(Setting s) { settings.add(s); return s; }

    public float num(String n) {
        for (Setting s : settings) if (!s.isBool() && s.getName().equals(n)) return s.getValue();
        return 0f;
    }

    public boolean flag(String n) {
        for (Setting s : settings) if (s.isBool() && s.getName().equals(n)) return s.getFlag();
        return false;
    }

    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean state) { setEnabled(state, true); }

    public void setEnabled(boolean state, boolean persist) {
        if (this.enabled == state) return;
        this.enabled = state;
        if (state) {
            if (!registered) { MinecraftForge.EVENT_BUS.register(this); registered = true; }
            onEnable();
        } else {
            if (registered) { MinecraftForge.EVENT_BUS.unregister(this); registered = false; }
            onDisable();
        }
        if (persist) ConfigManager.save();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
}
