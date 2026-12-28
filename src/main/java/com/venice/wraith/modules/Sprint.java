package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.util.PlayerUtil;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class Sprint extends Module {

    public Sprint() {
        super("Sprint", "Keeps you sprinting while moving.", Category.MOVE, true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null) return;
        if (!PlayerUtil.moving()) return;
        if (mc.thePlayer.isCollidedHorizontally || mc.thePlayer.isSneaking()) return;
        if (mc.thePlayer.isUsingItem()) return;
        mc.thePlayer.setSprinting(true);
    }
}
