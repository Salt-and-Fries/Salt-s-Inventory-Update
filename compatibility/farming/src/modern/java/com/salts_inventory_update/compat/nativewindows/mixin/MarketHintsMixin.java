package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.FarmWindows;
import net.minecraft.client.gui.screens.recipebook.GhostSlots;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "net.blay09.mods.farmingforblockheads.client.gui.screen.MarketScreen", remap = false)
abstract class MarketHintsMixin implements FarmWindows.Ghosts {
    @Shadow @Final private GhostSlots ghostSlots;

    @Override public void siu$clearGhosts() { ghostSlots.clear(); }
}
