package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.ModuleManager;
import com.venice.wraith.core.Setting;
import com.venice.wraith.util.TargetUtil;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;

import java.lang.reflect.Field;

@SideOnly(Side.CLIENT)
public class HitSelect extends Module {

    private final Setting mode = add(new Setting("Mode 0=Legit 1=Crit", 0f, 0f, 1f, 1f));
    private final Setting compensation = add(new Setting("Ping Comp", true));

    private static Field leftClickCounter;

    static {
        try {
            leftClickCounter = Minecraft.class.getDeclaredField("leftClickCounter");
            leftClickCounter.setAccessible(true);
        } catch (Exception ignored) {}
    }

    public HitSelect() {
        super("HitSelect", "Only attacks when the hit will actually land.", Category.COMBAT, true);
    }

    public boolean gate(EntityLivingBase target) {
        if (target == null) return false;

        if ((int) mode.getValue() == 1) {
            return mc.thePlayer.motionY < -0.08 && !mc.thePlayer.onGround;
        }

        int buffer = compensation.getFlag() ? TargetUtil.pingTicks() : 0;
        int threshold = Math.max(1, 10 - buffer + 1);
        return target.hurtResistantTime <= threshold;
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (leftClickCounter == null) return;
        if (mc.currentScreen != null || mc.thePlayer == null || mc.theWorld == null) return;
        if (!mc.gameSettings.keyBindAttack.isKeyDown()) return;
        if (ModuleManager.INSTANCE.get(Autoclicker.class).isEnabled()) return;

        EntityLivingBase target = TargetUtil.rayTrace(3.1);
        if (target == null) return;

        try {
            if ((int) mode.getValue() == 1) {
                leftClickCounter.setInt(mc, mc.thePlayer.motionY < -0.08 && !mc.thePlayer.onGround ? 0 : 1);
            } else {
                int buffer = compensation.getFlag() ? TargetUtil.pingTicks() : 0;
                int threshold = Math.max(1, 10 - buffer + 1);
                int wait = Math.max(0, target.hurtResistantTime - threshold);
                if (wait > 0) leftClickCounter.setInt(mc, Math.min(wait, 10));
            }
        } catch (Exception ignored) {}
    }
}
