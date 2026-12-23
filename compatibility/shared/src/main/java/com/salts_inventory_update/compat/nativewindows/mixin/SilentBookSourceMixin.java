package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = {
        "net.silentchaos512.gear.item.blueprint.book.BlueprintBookContainer",
        "net.silentchaos512.gear.item.blueprint.book.BlueprintBookContainerMenu"
}, remap = false)
abstract class SilentBookSourceMixin implements DesktopNativeItemSource {
    @Shadow(remap = false) @Final ItemStack item;

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return item;
    }
}
