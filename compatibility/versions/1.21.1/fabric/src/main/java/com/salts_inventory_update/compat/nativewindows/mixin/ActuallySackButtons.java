package com.salts_inventory_update.compat.nativewindows.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = {"de.ellpeck.actuallyadditions.mod.inventory.SackContainer",
        "de.ellpeck.actuallyadditions.mod.inventory.VoidSackContainer"}, remap = false)
public interface ActuallySackButtons {
    @Invoker("onButtonPressed")
    void siu$press(int button, Player owner);
}
