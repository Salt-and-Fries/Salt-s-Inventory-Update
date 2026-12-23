package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.compat.nativewindows.ActuallyMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** All four use methods open only the selected main-hand stack. Their
 * removed() methods otherwise write to whatever is selected on close. */
@Pseudo
@Mixin(targets = {"de.ellpeck.actuallyadditions.mod.inventory.SackContainer",
        "de.ellpeck.actuallyadditions.mod.inventory.VoidSackContainer",
        "de.ellpeck.actuallyadditions.mod.inventory.ContainerDrill",
        "de.ellpeck.actuallyadditions.mod.inventory.ContainerFilter"}, remap = false)
abstract class ActuallySourceMixin implements DesktopNativeItemSource, ActuallyMenus.Held {
    @Shadow(remap = false) @Final private Inventory inventory;
    @Unique private int siu$slot = -1;
    @Unique private ItemStack siu$held = ItemStack.EMPTY;

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        if (owner != inventory.player) return ItemStack.EMPTY;
        if (siu$slot < 0) {
            siu$slot = inventory.selected;
            siu$held = inventory.getSelected();
        }
        return siu$held;
    }

    @Override public boolean siu$owns(ServerPlayer player) {
        return siu$slot >= 0 && player == inventory.player && !siu$held.isEmpty()
                && inventory.getItem(siu$slot) == siu$held && DesktopItemSources.isInventorySlotLocked(player, siu$slot);
    }

    @Redirect(method = {"removed", "onButtonPressed"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;getSelected()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack siu$writeBack(Inventory owner) {
        return siu$slot >= 0 && owner == inventory ? siu$held : owner.getSelected();
    }
}
