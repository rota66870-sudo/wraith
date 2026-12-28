package com.venice.wraith.core;

import com.venice.wraith.gui.ClickGui;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.ClientChatEvent;

@SideOnly(Side.CLIENT)
public class Commands {

    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onChat(ClientChatEvent event) {
        String msg = event.getMessage();
        if (!msg.startsWith(".w")) return;
        event.setCanceled(true);

        String[] parts = msg.split(" ");
        if (parts.length == 1) { mc.displayGuiScreen(new ClickGui()); return; }

        if (parts[1].equalsIgnoreCase("list")) {
            StringBuilder sb = new StringBuilder();
            for (Module m : ModuleManager.INSTANCE.getModules()) sb.append(m.isEnabled() ? "+" : "-").append(m.getName()).append(" ");
            print(sb.toString());
            return;
        }

        Module m = ModuleManager.INSTANCE.byName(parts[1]);
        if (m == null) { print("Unknown module: " + parts[1]); return; }
        m.toggle();
        print(m.getName() + (m.isEnabled() ? " ON" : " OFF"));
    }

    private void print(String s) {
        mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText("\u00a7b[Wraith] \u00a7r" + s));
    }
}
