package com.venice.wraith.modules;

import com.venice.wraith.core.Module;
import com.venice.wraith.core.Setting;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class Reach extends Module {

    private final Setting reach = add(new Setting("Reach", 3.10f, 3.0f, 3.6f, 0.01f));

    public Reach() {
        super("Reach", "Custom entity ray trace distance.", Category.COMBAT, true);
    }
}
