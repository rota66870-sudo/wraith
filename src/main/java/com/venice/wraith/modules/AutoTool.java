package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.util.MovingObjectPosition;

@SideOnly(Side.CLIENT)
public class AutoTool extends Module {

    private int cooldown;

    public AutoTool() {
        super("AutoTool", "Best tool for the block you mine.", Category.MISC, true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.currentScreen != null) return;
        if (cooldown > 0) { cooldown--; return; }
        if (!mc.gameSettings.keyBindAttack.isKeyDown()) return;

        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop == null || mop.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;

        Block block = mc.theWorld.getBlockState(mop.getBlockPos()).getBlock();
        int best = -1;
        float speed = 1f;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(i);
            if (stack == null) continue;
            float s = stack.getStrVsBlock(block);
            if (s > speed) { speed = s; best = i; }
        }
        if (best < 0 || best == mc.thePlayer.inventory.currentItem) return;

        mc.thePlayer.inventory.currentItem = best;
        mc.getNetHandler().addToSendQueue(new C09PacketHeldItemChange(best));
        cooldown = 3;
    }
}
