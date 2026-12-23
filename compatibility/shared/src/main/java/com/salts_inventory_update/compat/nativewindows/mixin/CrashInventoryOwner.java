package com.salts_inventory_update.compat.nativewindows.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.darkere.crashutils.Screens.PlayerInvContainer", remap = false)
public interface CrashInventoryOwner {
    @Accessor("otherPlayerName")
    String salts$otherPlayerName();
}
