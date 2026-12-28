package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.Setting;
import com.venice.wraith.util.AngleUtil;
import com.venice.wraith.util.PlayerUtil;
import com.venice.wraith.util.TargetUtil;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;

@SideOnly(Side.CLIENT)
public class AimAssist extends Module {

    private final Setting fov = add(new Setting("FOV", 45f, 10f, 180f, 5f));
    private final Setting range = add(new Setting("Range", 4.0f, 2f, 5.5f, 0.1f));
    private final Setting speed = add(new Setting("Speed", 16f, 1f, 100f, 1f));
    private final Setting maxStep = add(new Setting("Max Step", 5f, 0.5f, 30f, 0.5f));
    private final Setting vertical = add(new Setting("Vertical", 55f, 10f, 150f, 5f));
    private final Setting predict = add(new Setting("Predict", 0.5f, 0f, 1f, 0.05f));
    private final Setting gcd = add(new Setting("GCD Fix", false));
    private final Setting clicking = add(new Setting("Only Clicking", true));
    private final Setting point = add(new Setting("Point 0=H 1=C 2=N", 1f, 0f, 2f, 1f));

    public AimAssist() {
        super("AimAssist", "Smooth, latency-aware rotation assist.", Category.COMBAT, true);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (clicking.getFlag() && !mc.gameSettings.keyBindAttack.isKeyDown()) return;

        EntityLivingBase target = TargetUtil.bestInFov(range.getValue(), fov.getValue());
        if (target == null) return;

        double[] aim = PlayerUtil.aimPoint(target, PlayerUtil.AimPoint.values()[(int) point.getValue()]);

        double lead = TargetUtil.pingTicks() / 20.0 * predict.getValue();
        double px = aim[0] + (target.posX - target.lastTickPosX) * lead;
        double py = aim[1] + (target.posY - target.lastTickPosY) * lead;
        double pz = aim[2] + (target.posZ - target.lastTickPosZ) * lead;

        float[] want = PlayerUtil.rotationsTo(px, py, pz);

        float yawDelta = AngleUtil.wrap(want[0] - mc.thePlayer.rotationYaw);
        float pitchDelta = AngleUtil.wrap(want[1] - mc.thePlayer.rotationPitch);

        float factor = speed.getValue() / 100f;
        float vFactor = factor * (vertical.getValue() / 100f);

        yawDelta = AngleUtil.clamp(yawDelta * factor, -maxStep.getValue(), maxStep.getValue());
        pitchDelta = AngleUtil.clamp(pitchDelta * vFactor, -maxStep.getValue(), maxStep.getValue());

        if (gcd.getFlag()) {
            yawDelta = AngleUtil.gcd(yawDelta, mc.gameSettings.mouseSensitivity);
            pitchDelta = AngleUtil.gcd(pitchDelta, mc.gameSettings.mouseSensitivity);
        }

        mc.thePlayer.rotationYaw += yawDelta;
        mc.thePlayer.rotationPitch = AngleUtil.clamp(mc.thePlayer.rotationPitch + pitchDelta, -90f, 90f);
    }
}
