package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.ModuleManager;
import com.venice.wraith.core.Setting;
import com.venice.wraith.util.ClickCounter;
import com.venice.wraith.util.TargetUtil;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.ArrayList;
import java.util.List;

@SideOnly(Side.CLIENT)
public class Hud extends Module {

    private final Setting stats = add(new Setting("Stats", true));
    private final Setting list = add(new Setting("Module List", true));

    public Hud() {
        super("HUD", "CPS, ping and active modules.", Category.MISC, true);
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT) return;
        if (mc.thePlayer == null) return;

        ScaledResolution sr = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);

        if (stats.getFlag()) {
            int ping = TargetUtil.pingTicks() * 50;
            mc.fontRendererObj.drawStringWithShadow(
                    ClickCounter.cps() + " cps  " + ping + "ms", 3, 3, 0xFF7FE07F);
        }

        if (!list.getFlag()) return;

        List<Module> active = new ArrayList<Module>();
        for (Module m : ModuleManager.INSTANCE.getModules()) if (m.isEnabled() && m != this) active.add(m);

        int y = 14;
        for (Module m : active) {
            int w = mc.fontRendererObj.getStringWidth(m.getName());
            mc.fontRendererObj.drawStringWithShadow(m.getName(), sr.getScaledWidth() - w - 3, y, 0xFF66D9FF);
            y += mc.fontRendererObj.FONT_HEIGHT + 1;
        }
    }
}
