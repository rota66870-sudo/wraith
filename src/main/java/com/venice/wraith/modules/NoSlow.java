package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.Setting;
import com.venice.wraith.util.PlayerUtil;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class NoSlow extends Module {

    private final Setting factor = add(new Setting("Factor", 5.0f, 1.0f, 5.0f, 0.1f));
    private final Setting swordOnly = add(new Setting("Sword Only", true));

    public NoSlow() {
        super("NoSlow", "Removes item-use slowdown.", Category.MOVE, true);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null) return;
        if (!mc.thePlayer.isUsingItem()) return;
        if (swordOnly.getFlag() && !PlayerUtil.holdingSword()) return;
        if (!PlayerUtil.moving()) return;

        double speed = Math.hypot(mc.thePlayer.motionX, mc.thePlayer.motionZ);
        if (speed > 0.32) return;

        mc.thePlayer.motionX *= factor.getValue();
        mc.thePlayer.motionZ *= factor.getValue();
    }
}
