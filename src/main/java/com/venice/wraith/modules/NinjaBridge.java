package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.Setting;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

@SideOnly(Side.CLIENT)
public class NinjaBridge extends Module {

    private final Setting sneakTicks = add(new Setting("Sneak Ticks", 2f, 1f, 6f, 1f));
    private final Setting releaseTicks = add(new Setting("Release Ticks", 1f, 1f, 4f, 1f));
    private final Setting minPitch = add(new Setting("Min Pitch", 45f, 20f, 80f, 5f));
    private final Setting autoBack = add(new Setting("Auto Back", true));

    private boolean active, sneaking, prevSneak, prevBack;
    private int timer;

    public NinjaBridge() {
        super("NinjaBridge", "Hold place + a block: auto sneak rhythm bridging.", Category.MOVE, true);
    }

    public boolean isActive() { return active && isEnabled(); }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;

        if (!conditions()) { deactivate(); return; }
        if (!active) activate();

        mc.rightClickDelayTimer = 0;

        if (!mc.thePlayer.onGround) { setSneak(true); return; }

        if (--timer <= 0) {
            setSneak(!sneaking);
            timer = sneaking ? (int) sneakTicks.getValue() : (int) releaseTicks.getValue();
        }

        if (!sneaking && isAirBehind()) setSneak(true);
    }

    private boolean conditions() {
        if (!mc.gameSettings.keyBindUseItem.isKeyDown()) return false;
        if (mc.thePlayer.getHeldItem() == null) return false;
        if (!(mc.thePlayer.getHeldItem().getItem() instanceof ItemBlock)) return false;
        if (mc.thePlayer.rotationPitch < minPitch.getValue()) return false;
        if (mc.thePlayer.isInWater() || mc.thePlayer.isOnLadder()) return false;
        if (!autoBack.getFlag()) return mc.thePlayer.moveForward != 0f || mc.thePlayer.moveStrafing != 0f;
        return true;
    }

    private boolean isAirBehind() {
        double mx = mc.thePlayer.motionX, mz = mc.thePlayer.motionZ;
        double len = Math.hypot(mx, mz);
        if (len < 0.008) return false;
        int bx = MathHelper.floor_double(mc.thePlayer.posX + mx / len * 0.7);
        int bz = MathHelper.floor_double(mc.thePlayer.posZ + mz / len * 0.7);
        int by = MathHelper.floor_double(mc.thePlayer.posY) - 1;
        return mc.theWorld.isAirBlock(new BlockPos(bx, by, bz));
    }

    private void activate() {
        active = true;
        prevSneak = mc.gameSettings.keyBindSneak.isKeyDown();
        prevBack = mc.gameSettings.keyBindBack.isKeyDown();
        sneaking = false;
        timer = (int) releaseTicks.getValue();
        setSneak(true);
        if (autoBack.getFlag()) back(true);
    }

    private void deactivate() {
        if (!active) return;
        active = false;
        sneaking = false;
        setSneak(prevSneak);
        back(prevBack);
    }

    private void setSneak(boolean state) {
        sneaking = state;
        mc.gameSettings.keyBindSneak.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), state);
    }

    private void back(boolean state) {
        if (!autoBack.getFlag()) return;
        mc.gameSettings.keyBindBack.setKeyBindState(mc.gameSettings.keyBindBack.getKeyCode(), state);
    }

    @Override
    public void onDisable() { deactivate(); }
}
