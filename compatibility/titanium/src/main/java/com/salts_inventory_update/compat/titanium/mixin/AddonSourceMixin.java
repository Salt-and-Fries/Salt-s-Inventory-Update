package com.salts_inventory_update.compat.titanium.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.compat.titanium.TitaniumWindows;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.hrznstudio.titanium.container.BasicAddonContainer", remap = false)
abstract class AddonSourceMixin implements DesktopNativeItemSource {
    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return TitaniumWindows.infinity((AbstractContainerMenu) (Object) this);
    }
}
