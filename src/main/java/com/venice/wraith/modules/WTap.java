package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.Setting;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

@SideOnly(Side.CLIENT)
public class WTap extends Module {

    private final Setting mode = add(new Setting("Mode 0=W 1=S 2=Zest", 2f, 0f, 2f, 1f));

    private int ticks;

    public WTap() {
        super("WTap", "Sprint reset on every hit.", Category.MOVE, true);
    }

    @Override public void onEnable() { ticks = 0; }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (event.entityPlayer != mc.thePlayer) return;
        if (!mc.thePlayer.onGround || ticks > 0) return;

        int m = (int) mode.getValue();
        mc.thePlayer.setSprinting(false);
        ticks = m == 2 ? 1 : 2;

        if (m >= 1) {
            mc.thePlayer.motionX *= 0.92;
            mc.thePlayer.motionZ *= 0.92;
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (ticks > 0) ticks--;
    }
}
