package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "com.mrbysco.forcecraft.menu.ItemCardMenu", remap = false)
abstract class ForceCardSourceMixin implements DesktopNativeItemSource {
    @Shadow private ItemStack heldStack;
    @Override public ItemStack desktopSourceItem(ServerPlayer owner) { return heldStack; }
}
