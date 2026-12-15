package com.daqem.necessities.mixin;

import com.daqem.necessities.data.KitManager;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.ServerAdvancementManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerAdvancementManager.class)
public class ServerAdvancementManagerMixin {

    // Created on the server before every data reload, with the registries that the reload listeners should use.
    @Inject(method = "<init>", at = @At("RETURN"))
    private void init(HolderLookup.Provider registries, CallbackInfo ci) {
        KitManager.getInstance().setRegistries(registries);
    }
}
