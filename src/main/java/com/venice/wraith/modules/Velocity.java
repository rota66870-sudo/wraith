package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.Setting;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraftforge.event.entity.living.LivingEvent;

@SideOnly(Side.CLIENT)
public class Velocity extends Module {

    private final Setting horizontal = add(new Setting("Horizontal %", 88f, 0f, 100f, 1f));
    private final Setting vertical = add(new Setting("Vertical %", 100f, 0f, 100f, 1f));

    public Velocity() {
        super("Velocity", "Scales incoming knockback once.", Category.COMBAT, true);
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (event.entity != mc.thePlayer) return;
        if (mc.thePlayer.maxHurtTime <= 0) return;
        if (mc.thePlayer.hurtTime != mc.thePlayer.maxHurtTime) return;
        if (mc.thePlayer.isInWater() || mc.thePlayer.isInLava()) return;

        mc.thePlayer.motionX *= horizontal.getValue() / 100f;
        mc.thePlayer.motionZ *= horizontal.getValue() / 100f;
        mc.thePlayer.motionY *= vertical.getValue() / 100f;
    }
}
