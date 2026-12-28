package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.ModuleManager;
import com.venice.wraith.core.Setting;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

@SideOnly(Side.CLIENT)
public class SafeWalk extends Module {

    private final Setting look = add(new Setting("Look Ahead", 0.6f, 0.3f, 1.0f, 0.05f));

    public SafeWalk() {
        super("SafeWalk", "Sneaks at edges so you never walk off.", Category.MOVE, true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (ModuleManager.INSTANCE.get(NinjaBridge.class).isActive()) return;
        if (!mc.thePlayer.onGround || mc.thePlayer.capabilities.isFlying) return;

        double mx = mc.thePlayer.motionX, mz = mc.thePlayer.motionZ;
        double len = Math.hypot(mx, mz);
        if (len < 0.012) return;

        double ahead = look.getValue();
        int nx = MathHelper.floor_double(mc.thePlayer.posX + mx / len * ahead);
        int nz = MathHelper.floor_double(mc.thePlayer.posZ + mz / len * ahead);
        int ny = MathHelper.floor_double(mc.thePlayer.posY) - 1;

        if (mc.theWorld.isAirBlock(new BlockPos(nx, ny, nz))) sneak(true);
    }

    private void sneak(boolean state) {
        mc.gameSettings.keyBindSneak.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), state);
    }

    @Override
    public void onDisable() {
        if (mc.thePlayer != null) sneak(false);
    }
}
