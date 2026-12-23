package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Persisting the filter writes back to this exact stack on removal. */
@Pseudo
@Mixin(targets = "com.yogpc.qp.machine.module.FilterModuleContainer", remap = false)
abstract class QuarryFilterMixin implements DesktopNativeItemSource {
    @Unique private ItemStack siu$filter;

    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void siu$bindFilter(int id, Inventory inventory, ItemStack filter, CallbackInfo ci) {
        siu$filter = filter;
    }

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) { return siu$filter; }
}
