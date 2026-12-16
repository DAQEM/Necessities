package com.daqem.necessities.forge;

import com.daqem.necessities.Necessities;
import net.minecraftforge.fml.common.Mod;

@Mod(Necessities.MOD_ID)
public class NecessitiesForge {

    public NecessitiesForge() {
        Necessities.init();
    }
}
