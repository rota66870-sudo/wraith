package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.Setting;
import com.venice.wraith.util.PlayerUtil;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

@SideOnly(Side.CLIENT)
public class BlockHit extends Module {

    private final Setting hold = add(new Setting("Hold ticks", 3f, 1f, 6f, 1f));
    private final Setting cooldown = add(new Setting("Cooldown ticks", 6f, 3f, 14f, 1f));

    private int blocking, cooldownLeft;

    public BlockHit() {
        super("BlockHit", "Auto-blocks briefly on hit.", Category.COMBAT, true);
    }

    @Override public void onEnable() { blocking = 0; cooldownLeft = 0; }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (event.entityPlayer != mc.thePlayer) return;
        if (cooldownLeft > 0 || blocking > 0) return;
        if (!PlayerUtil.holdingSword()) return;
        if (mc.thePlayer.isUsingItem()) return;
        if (!mc.thePlayer.onGround) return;

        if (mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, mc.thePlayer.getHeldItem())) {
            blocking = (int) hold.getValue();
            mc.entityRenderer.itemRenderer.resetEquippedProgress();
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null) return;

        if (cooldownLeft > 0) cooldownLeft--;

        if (blocking > 0) {
            blocking--;
            if (blocking == 0) {
                mc.playerController.onStoppedUsingItem(mc.thePlayer);
                cooldownLeft = (int) cooldown.getValue();
            }
        }
    }

    @Override
    public void onDisable() {
        if (mc.thePlayer != null && blocking > 0) mc.playerController.onStoppedUsingItem(mc.thePlayer);
        blocking = 0;
    }
}
