package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** A vest reference can resolve a UUID in a different slot. Bind what the
 * server actually used to create the item handler, never the display copy. */
@Pseudo
@Mixin(targets = "dev.satherov.utilityvest.common.menu.UVVestMenu", remap = false)
abstract class VestSourceMixin implements DesktopNativeItemSource {
    @Unique private ItemStack siu$vest;

    @ModifyExpressionValue(method = "<init>", require = 1, at = @At(value = "INVOKE",
        target = "Ldev/satherov/utilityvest/common/item/UVVestReference;resolve("
            + "Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack siu$source(ItemStack resolved) {
        return siu$vest = resolved;
    }

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return siu$vest;
    }
}
