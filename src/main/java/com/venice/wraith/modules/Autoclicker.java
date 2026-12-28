package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.ModuleManager;
import com.venice.wraith.core.Setting;
import com.venice.wraith.util.ClickCounter;
import com.venice.wraith.util.PlayerUtil;
import com.venice.wraith.util.TargetUtil;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;

import java.util.Random;

@SideOnly(Side.CLIENT)
public class Autoclicker extends Module {

    private final Setting minCps = add(new Setting("Min CPS", 9f, 4f, 18f, 0.5f));
    private final Setting maxCps = add(new Setting("Max CPS", 14f, 5f, 20f, 0.5f));
    private final Setting variance = add(new Setting("Variance %", 15f, 0f, 40f, 1f));
    private final Setting weapons = add(new Setting("Weapons Only", true));
    private final Setting blocks = add(new Setting("Click Blocks", false));

    private final Random random = new Random();
    private long next;

    public Autoclicker() {
        super("Autoclicker", "Humanised CPS, no pattern.", Category.COMBAT, true);
    }

    @Override public void onEnable() { next = 0L; }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.currentScreen != null || mc.thePlayer == null || mc.theWorld == null) return;
        if (!mc.gameSettings.keyBindAttack.isKeyDown()) return;
        if (weapons.getFlag() && !PlayerUtil.holdingWeapon()) return;
        if (System.currentTimeMillis() < next) return;

        double reach = ModuleManager.INSTANCE.get(Reach.class).isEnabled()
                ? ModuleManager.INSTANCE.get(Reach.class).num("Reach") : 3.0;

        EntityLivingBase target = TargetUtil.rayTrace(reach);
        HitSelect hs = ModuleManager.INSTANCE.get(HitSelect.class);

        if (target != null) {
            if (hs.isEnabled() && !hs.gate(target)) return;
            mc.playerController.attackEntity(mc.thePlayer, target);
            mc.thePlayer.swingItem();
            ClickCounter.record();
            schedule();
            return;
        }

        if (!blocks.getFlag()) return;
        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop == null || mop.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        mc.playerController.clickBlock(mop.getBlockPos(), mop.sideHit);
        mc.thePlayer.swingItem();
        ClickCounter.record();
        schedule();
    }

    private void schedule() {
        float min = minCps.getValue(), max = Math.max(maxCps.getValue(), minCps.getValue());
        double cps = min + random.nextDouble() * (max - min);
        double jitter = 1.0 + ((random.nextDouble() * 2.0 - 1.0) * (variance.getValue() / 100.0));
        long delay = (long) (1000.0 / Math.max(1.0, cps * jitter));
        next = System.currentTimeMillis() + Math.max(35L, delay);
    }
}
