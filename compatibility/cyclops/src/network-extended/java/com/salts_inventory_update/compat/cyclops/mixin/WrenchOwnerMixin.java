package com.salts_inventory_update.compat.cyclops.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "org.cyclops.integrateddynamics.inventory.container.ContainerWrenchConfig", remap = false)
abstract class WrenchOwnerMixin implements DesktopNativeItemSource {
    @Shadow public abstract ItemStack getItemStack();

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return getItemStack();
    }
}
