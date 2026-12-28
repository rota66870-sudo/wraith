package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.util.PlayerUtil;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

@SideOnly(Side.CLIENT)
public class AutoSword extends Module {

    private int restoreSlot = -1, restoreTimer;

    public AutoSword() {
        super("AutoSword", "Swaps to a sword for the hit, then back.", Category.COMBAT, true);
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (event.entityPlayer != mc.thePlayer) return;
        if (PlayerUtil.holdingSword()) return;

        int slot = bestSword();
        if (slot < 0) return;

        if (restoreSlot < 0) restoreSlot = mc.thePlayer.inventory.currentItem;
        switchTo(slot);
        restoreTimer = 60;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (restoreSlot < 0) return;
        if (restoreTimer > 0) { restoreTimer--; return; }
        switchTo(restoreSlot);
        restoreSlot = -1;
    }

    private int bestSword() {
        int best = -1;
        float dmg = 0f;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(i);
            if (stack == null || !(stack.getItem() instanceof ItemSword)) continue;
            float d = ((ItemSword) stack.getItem()).getDamageVsEntity();
            if (d > dmg) { dmg = d; best = i; }
        }
        return best;
    }

    private void switchTo(int slot) {
        if (slot == mc.thePlayer.inventory.currentItem) return;
        mc.thePlayer.inventory.currentItem = slot;
        mc.getNetHandler().addToSendQueue(new C09PacketHeldItemChange(slot));
    }
}
