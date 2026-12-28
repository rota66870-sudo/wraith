package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.Setting;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;

import java.util.HashMap;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class Hitbox extends Module {

    private final Setting expand = add(new Setting("Expand", 0.05f, 0f, 0.3f, 0.01f));
    private final Setting range = add(new Setting("Range", 6f, 3f, 12f, 1f));

    private final Map<Entity, AxisAlignedBB> originals = new HashMap<Entity, AxisAlignedBB>();

    public Hitbox() {
        super("Hitbox", "Tiny box expansion for connection consistency.", Category.COMBAT, true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        restore();
        if (mc.theWorld == null || mc.thePlayer == null) return;

        float e = expand.getValue();
        if (e <= 0f) return;

        AxisAlignedBB area = mc.thePlayer.getEntityBoundingBox().expand(range.getValue(), range.getValue(), range.getValue());
        for (Object o : mc.theWorld.getEntitiesWithinAABBExcludingEntity(mc.thePlayer, area)) {
            if (!(o instanceof EntityLivingBase)) continue;
            EntityLivingBase el = (EntityLivingBase) o;
            if (el.isDead || el.getHealth() <= 0f) continue;
            originals.put(el, el.getEntityBoundingBox());
            el.setEntityBoundingBox(el.getEntityBoundingBox().expand(e, e * 0.5f, e));
        }
    }

    private void restore() {
        for (Map.Entry<Entity, AxisAlignedBB> en : originals.entrySet()) en.getKey().setEntityBoundingBox(en.getValue());
        originals.clear();
    }

    @Override public void onDisable() { restore(); }
}
