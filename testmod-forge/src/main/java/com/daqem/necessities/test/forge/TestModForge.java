package com.daqem.necessities.test.forge;

import com.daqem.necessities.test.TestMod;
import net.minecraftforge.fml.common.Mod;

@Mod(TestMod.MOD_ID)
public class TestModForge {

    public TestModForge() {
        TestMod.init();
    }
}
