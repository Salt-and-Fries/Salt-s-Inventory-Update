package com.salts_inventory_update.compat.modular.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.compat.modular.RouterMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "me.desht.modularrouters.container.AbstractMRContainerMenu", remap = false)
abstract class RouterOwnerMixin implements DesktopNativeBlockSource, DesktopNativeItemSource {
    @Override public BlockPos desktopSourcePosition() {
        return RouterMenus.position((AbstractContainerMenu) (Object) this);
    }

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return RouterMenus.source((AbstractContainerMenu) (Object) this, owner);
    }
}
