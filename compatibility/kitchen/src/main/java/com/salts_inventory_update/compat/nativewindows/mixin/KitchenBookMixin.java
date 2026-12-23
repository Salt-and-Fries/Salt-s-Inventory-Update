package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.compat.nativewindows.KitchenSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "net.blay09.mods.cookingforblockheads.menu.KitchenMenu", remap = false)
abstract class KitchenBookMixin implements DesktopNativeItemSource, KitchenSessions.Book {
    @Unique private ItemStack siu$book;

    @Override public void siu$source(ItemStack item) { siu$book = item; }

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return siu$book == null ? ItemStack.EMPTY : siu$book;
    }
}
