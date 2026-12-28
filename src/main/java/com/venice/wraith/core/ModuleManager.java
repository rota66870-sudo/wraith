package com.venice.wraith.core;

import com.venice.wraith.modules.*;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {

    public static final ModuleManager INSTANCE = new ModuleManager();

    private final List<Module> modules = new ArrayList<Module>();

    public void init() {
        add(new Autoclicker());
        add(new AimAssist());
        add(new HitSelect());
        add(new Reach());
        add(new Hitbox());
        add(new Velocity());
        add(new JumpReset());
        add(new WTap());
        add(new BlockHit());
        add(new AutoSword());
        add(new Criticals());
        add(new Sprint());
        add(new SafeWalk());
        add(new NinjaBridge());
        add(new AutoTool());
        add(new NoSlow());
        add(new FastPlace());
        add(new NoJumpDelay());
        add(new Hud());

        if (!ConfigManager.exists()) {
            for (Module m : modules) if (m.isDefaultOn()) m.setEnabled(true, false);
            ConfigManager.save();
        } else {
            ConfigManager.load();
        }
    }

    private void add(Module m) { modules.add(m); }

    public List<Module> getModules() { return modules; }

    public Module byName(String name) {
        for (Module m : modules) {
            if (m.getName().equalsIgnoreCase(name) || m.getName().toLowerCase().startsWith(name.toLowerCase())) return m;
        }
        return null;
    }

    public <T extends Module> T get(Class<T> type) {
        for (Module m : modules) if (type.isInstance(m)) return type.cast(m);
        return null;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        for (int i = 0; i < modules.size(); i++) {
            Module m = modules.get(i);
            if (m.isEnabled()) m.onTick();
        }
    }
}
