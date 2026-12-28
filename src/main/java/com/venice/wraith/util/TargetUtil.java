package com.venice.wraith.util;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public final class TargetUtil {

    private static final Minecraft mc = Minecraft.getMinecraft();

    private TargetUtil() {}

    public static EntityLivingBase rayTrace(double dist) {
        if (mc.thePlayer == null || mc.theWorld == null) return null;

        Vec3 eyes = mc.thePlayer.getPositionEyes(1f);
        Vec3 look = mc.thePlayer.getLook(1f);
        Vec3 end = eyes.addVector(look.xCoord * dist, look.yCoord * dist, look.zCoord * dist);

        EntityLivingBase best = null;
        double bestDist = dist;

        AxisAlignedBB area = mc.thePlayer.getEntityBoundingBox().expand(dist, dist, dist);
        for (Object o : mc.theWorld.getEntitiesWithinAABBExcludingEntity(mc.thePlayer, area)) {
            if (!(o instanceof EntityLivingBase)) continue;
            EntityLivingBase el = (EntityLivingBase) o;
            if (el.isDead || el.getHealth() <= 0f || !el.canBeCollidedWith()) continue;

            float border = el.getCollisionBorderSize();
            AxisAlignedBB bb = el.getEntityBoundingBox().expand(border, border, border);
            MovingObjectPosition mop = bb.calculateIntercept(eyes, end);
            if (mop == null) continue;

            double d = eyes.distanceTo(mop.hitVec);
            if (d < bestDist) { bestDist = d; best = el; }
        }
        return best;
    }

    public static EntityLivingBase bestInFov(double range, float fov) {
        if (mc.thePlayer == null || mc.theWorld == null) return null;

        EntityLivingBase best = null;
        float bestDelta = fov / 2f;
        AxisAlignedBB area = mc.thePlayer.getEntityBoundingBox().expand(range, range, range);

        for (Object o : mc.theWorld.getEntitiesWithinAABBExcludingEntity(mc.thePlayer, area)) {
            if (!(o instanceof EntityLivingBase)) continue;
            EntityLivingBase el = (EntityLivingBase) o;
            if (el.isDead || el.getHealth() <= 0f) continue;
            if (mc.thePlayer.getDistanceToEntity(el) > range) continue;

            float[] rot = PlayerUtil.rotationsTo(el.posX, el.posY + el.getEyeHeight() * 0.6, el.posZ);
            float delta = Math.abs(AngleUtil.wrap(rot[0] - mc.thePlayer.rotationYaw));
            if (delta < bestDelta) { bestDelta = delta; best = el; }
        }
        return best;
    }

    public static int pingTicks() {
        if (mc.getNetHandler() == null || mc.thePlayer == null) return 4;
        try {
            net.minecraft.client.network.NetworkPlayerInfo info =
                    mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
            if (info == null) return 4;
            return AngleUtil.clamp(info.getResponseTime() / 50, 0, 8);
        } catch (Exception e) {
            return 4;
        }
    }
}
