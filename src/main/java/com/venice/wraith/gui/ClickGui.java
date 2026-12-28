package com.venice.wraith.gui;

import com.venice.wraith.core.ConfigManager;
import com.venice.wraith.core.Module;
import com.venice.wraith.core.ModuleManager;
import com.venice.wraith.core.Setting;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiScreen;

import java.util.ArrayList;
import java.util.List;

@SideOnly(Side.CLIENT)
public class ClickGui extends GuiScreen {

    private static final int W = 128, ROW = 12;

    private Setting dragging;
    private Module dragModule;

    private final List<Module> combat = new ArrayList<Module>();
    private final List<Module> move = new ArrayList<Module>();
    private final List<Module> misc = new ArrayList<Module>();

    @Override
    public void initGui() {
        combat.clear(); move.clear(); misc.clear();
        for (Module m : ModuleManager.INSTANCE.getModules()) {
            if (m.getCategory() == Module.Category.COMBAT) combat.add(m);
            else if (m.getCategory() == Module.Category.MOVE) move.add(m);
            else misc.add(m);
        }
    }

    @Override
    public void drawScreen(int mx, int my, float partial) {
        drawRect(0, 0, width, height, 0x95101014);
        drawPanel(combat, 10, 24, "COMBAT", mx, my);
        drawPanel(move, 10 + W + 10, 24, "MOVE", mx, my);
        drawPanel(misc, 10 + (W + 10) * 2, 24, "MISC", mx, my);
        drawCenteredString(fontRendererObj, "Wraith", width / 2, 8, 0xFFFFFFFF);
        super.drawScreen(mx, my, partial);
    }

    private void drawPanel(List<Module> mods, int x, int y, String title, int mx, int my) {
        int rows = mods.size();
        for (Module m : mods) if (m.expanded) rows += m.getSettings().size();
        drawRect(x, y, x + W, y + 14 + rows * ROW + 4, 0xB0181820);
        drawRect(x, y, x + W, y + 12, 0xFF2B2B38);
        fontRendererObj.drawStringWithShadow(title, x + 4, y + 3, 0xFF8FA8C8);

        int rowY = y + 14;
        for (Module m : mods) {
            if (mx >= x && mx <= x + W && my >= rowY && my < rowY + ROW) drawRect(x, rowY, x + W, rowY + ROW, 0x30FFFFFF);
            fontRendererObj.drawStringWithShadow(m.getName(), x + 4, rowY + 2, m.isEnabled() ? 0xFF66D9FF : 0xFF9A9A9A);
            rowY += ROW;

            if (!m.expanded) continue;
            for (Setting s : m.getSettings()) {
                if (s.isBool()) {
                    fontRendererObj.drawStringWithShadow(s.getName() + ": " + (s.getFlag() ? "ON" : "OFF"),
                            x + 10, rowY + 2, s.getFlag() ? 0xFF7FE07F : 0xFF7A7A7A);
                } else {
                    fontRendererObj.drawStringWithShadow(s.getName(), x + 10, rowY + 2, 0xFFBBBBBB);
                    int bx = x + 80, bw = 42, by = rowY + 6;
                    drawRect(bx, by, bx + bw, by + 2, 0xFF333333);
                    drawRect(bx, by, bx + (int) (bw * s.percent()), by + 2, 0xFF55C8FF);
                }
                rowY += ROW;
            }
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) {
        int x = 10;
        for (int p = 0; p < 3; p++) {
            List<Module> mods = p == 0 ? combat : p == 1 ? move : misc;
            int rowY = 24 + 14;
            for (Module m : mods) {
                if (in(mx, my, x, rowY)) {
                    if (button == 0) m.toggle();
                    else if (button == 1) m.expanded = !m.expanded;
                    return;
                }
                rowY += ROW;
                if (!m.expanded) continue;
                for (Setting s : m.getSettings()) {
                    if (in(mx, my, x, rowY)) {
                        if (s.isBool()) { if (button == 0) s.toggle(); }
                        else { dragging = s; dragModule = m; drag(s, mx, x); }
                        return;
                    }
                    rowY += ROW;
                }
            }
            x += W + 10;
        }
    }

    private boolean in(int mx, int my, int x, int y) { return mx >= x && mx <= x + W && my >= y && my < y + ROW; }

    private void drag(Setting s, int mx, int x) {
        float pct = (float) (mx - (x + 80)) / 42f;
        s.setValue(s.getMin() + Math.max(0f, Math.min(1f, pct)) * (s.getMax() - s.getMin()));
    }

    @Override
    protected void mouseClickMove(int mx, int my, int button, long time) {
        if (dragging == null) return;
        drag(dragging, mx, dragModule.getCategory() == Module.Category.COMBAT ? 10
                : dragModule.getCategory() == Module.Category.MOVE ? 10 + W + 10 : 10 + (W + 10) * 2);
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        if (dragging != null) { ConfigManager.save(); dragging = null; dragModule = null; }
    }

    @Override public void onGuiClosed() { ConfigManager.save(); }
    @Override public boolean doesGuiPauseGame() { return false; }
}
