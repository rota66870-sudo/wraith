package com.venice.wraith;

import com.venice.wraith.core.Commands;
import com.venice.wraith.core.ConfigManager;
import com.venice.wraith.core.Keybinds;
import com.venice.wraith.core.ModuleManager;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.common.MinecraftForge;

@Mod(modid = Wraith.MODID, name = Wraith.NAME, version = Wraith.VERSION, acceptedMinecraftVersions = "[1.8.9]")
public class Wraith {

    public static final String MODID = "wraith";
    public static final String NAME = "Wraith";
    public static final String VERSION = "2.0.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if (!event.getSide().isClient()) return;
        ConfigManager.init();
        ModuleManager.INSTANCE.init();
        Keybinds.init();
        MinecraftForge.EVENT_BUS.register(ModuleManager.INSTANCE);
        MinecraftForge.EVENT_BUS.register(new Commands());
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override public void run() { ConfigManager.save(); }
        }));
    }
}
