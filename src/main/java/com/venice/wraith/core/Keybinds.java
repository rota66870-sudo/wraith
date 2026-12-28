package com.venice.wraith.core;

import com.venice.wraith.gui.ClickGui;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;

public class Keybinds {

    private static final Minecraft mc = Minecraft.getMinecraft();
    private static KeyBinding gui;

    public static void init() {
        gui = new KeyBinding("key.wraith.gui", Keyboard.KEY_RSHIFT, "Wraith");
        ClientRegistry.registerKeyBinding(gui);
        MinecraftForge.EVENT_BUS.register(new Keybinds());
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (mc.currentScreen == null && gui.isPressed()) mc.displayGuiScreen(new ClickGui());
    }
}
