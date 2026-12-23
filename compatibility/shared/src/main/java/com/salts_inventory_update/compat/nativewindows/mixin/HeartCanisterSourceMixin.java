package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** The same constructor accepts a hotbar index or the offhand index. */
@Pseudo
@Mixin(targets = "com.traverse.bhc.common.container.base.SoulContainerMenu", remap = false)
abstract class HeartCanisterSourceMixin implements DesktopNativeItemSource {
    @Shadow(remap = false) @Final protected int containerSlotId;

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return owner.getInventory().getItem(containerSlotId);
    }
}
