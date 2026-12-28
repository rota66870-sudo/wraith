package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemBlock;

@SideOnly(Side.CLIENT)
public class FastPlace extends Module {

    public FastPlace() {
        super("FastPlace", "No place delay with blocks.", Category.MISC, true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.currentScreen != null) return;
        if (mc.thePlayer.getHeldItem() == null) return;
        if (!(mc.thePlayer.getHeldItem().getItem() instanceof ItemBlock)) return;
        if (mc.gameSettings.keyBindUseItem.isKeyDown()) mc.rightClickDelayTimer = 0;
    }
}
