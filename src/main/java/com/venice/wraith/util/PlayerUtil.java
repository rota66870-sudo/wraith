package com.venice.wraith.util;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemSword;
import net.minecraft.util.AxisAlignedBB;

public final class PlayerUtil {

    private static final Minecraft mc = Minecraft.getMinecraft();

    public enum AimPoint { HEAD, CHEST, NEAREST }

    private PlayerUtil() {}

    public static boolean holdingSword() {
        return mc.thePlayer != null && mc.thePlayer.getHeldItem() != null
                && mc.thePlayer.getHeldItem().getItem() instanceof ItemSword;
    }

    public static boolean holdingWeapon() {
        return mc.thePlayer != null && mc.thePlayer.getHeldItem() != null
                && (mc.thePlayer.getHeldItem().getItem() instanceof ItemSword
                || mc.thePlayer.getHeldItem().getItem() instanceof ItemAxe);
    }

    public static boolean moving() {
        return mc.thePlayer != null && (mc.thePlayer.moveStrafing != 0f || mc.thePlayer.moveForward != 0f);
    }

    public static double[] aimPoint(EntityLivingBase target, AimPoint point) {
        if (point == AimPoint.HEAD) return new double[]{target.posX, target.posY + target.getEyeHeight() - 0.1, target.posZ};
        if (point == AimPoint.CHEST) return new double[]{target.posX, target.posY + target.getEyeHeight() * 0.55, target.posZ};

        double px = mc.thePlayer.posX;
        double py = mc.thePlayer.posY + mc.thePlayer.getEyeHeight();
        double pz = mc.thePlayer.posZ;
        AxisAlignedBB bb = target.getEntityBoundingBox();
        return new double[]{
                AngleUtil.clamp(px, bb.minX, bb.maxX),
                AngleUtil.clamp(py, bb.minY, bb.maxY),
                AngleUtil.clamp(pz, bb.minZ, bb.maxZ)
        };
    }

    public static float[] rotationsTo(double x, double y, double z) {
        double dx = x - mc.thePlayer.posX;
        double dy = y - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
        double dz = z - mc.thePlayer.posZ;
        double flat = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, flat)));
        return new float[]{AngleUtil.wrap(yaw), AngleUtil.clamp(pitch, -90f, 90f)};
    }
}
