package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.Setting;
import com.venice.wraith.util.PlayerUtil;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

@SideOnly(Side.CLIENT)
public class JumpReset extends Module {

    private final Setting cooldown = add(new Setting("Cooldown ticks", 9f, 4f, 20f, 1f));

    private int pending = -1;
    private int cooldownLeft;

    public JumpReset() {
        super("JumpReset", "Jumps on the knockback tick to kill momentum.", Category.MOVE, true);
    }

    @Override public void onEnable() { pending = -1; cooldownLeft = 0; }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (event.entity != mc.thePlayer) return;
        if (cooldownLeft > 0 || pending >= 0) return;
        if (!mc.thePlayer.onGround || mc.thePlayer.isSneaking()) return;
        if (!PlayerUtil.moving()) return;
        if (mc.thePlayer.motionY < -0.2) return;
        pending = 1;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null) return;

        if (cooldownLeft > 0) cooldownLeft--;

        if (pending > 0) { pending--; return; }
        if (pending == 0) {
            pending = -1;
            if (!mc.thePlayer.onGround || !PlayerUtil.moving()) return;
            mc.thePlayer.jump();
            mc.thePlayer.jumpTicks = 0;
            cooldownLeft = (int) cooldown.getValue();
        }
    }
}
