package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.server.desktop.DesktopEnderChestMenu;
import com.salts_inventory_update.compat.nativewindows.EnderKeyBinding;
import java.util.UUID;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The same key menu can be opened by a pack, a Key Chest or a key on a vanilla chest. */
@Pseudo
@Mixin(targets = "dev.gigaherz.enderthing.gui.KeyContainer", remap = false)
public abstract class EnderKeyMenuMixin implements DesktopEnderChestMenu, EnderKeyBinding {
    @Unique private DesktopItemSources.Source salts$item;
    @Unique private EnderChestBlockEntity salts$chest;
    @Unique private EnderKeyBinding.Viewer salts$viewer;
    @Unique private boolean salts$hidden;

    @Override public void salts$bindEnderItem(DesktopItemSources.Source source) {
        salts$item = source;
    }

    // The handheld interaction's native canBeUsed always returns true. Keep the
    // publisher's decision for every route and require the opening item as well.
    @Inject(method = {"stillValid", "m_6875_"}, at = @At("RETURN"), cancellable = true)
    private void salts$validItem(Player player, CallbackInfoReturnable<Boolean> result) {
        if (salts$item != null && result.getReturnValueZ()
                && !salts$item.identityMatcher().test(player.getInventory().getItem(salts$item.inventorySlot()))) {
            result.setReturnValue(false);
        }
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/level/block/entity/EnderChestBlockEntity;ZIJLjava/util/UUID;)V",
            at = @At("RETURN"))
    private void salts$rememberChest(int id, Inventory inventory, EnderChestBlockEntity chest,
                                    boolean personal, int slot, long key, UUID owner, CallbackInfo ci) {
        salts$chest = chest;
    }

    @Override public boolean ownsEnderChest(LidBlockEntity chest) {
        // On a Key Chest the tile itself handles viewing. On a vanilla Ender
        // Chest the mod uses an adapter, so compare the constructor argument.
        return salts$viewer != null && (salts$chest == chest || salts$viewer == chest);
    }

    // Every route delegates to the five-argument constructor. Its inventory type
    // changed from Forge to NeoForge and then to the vanilla Container interface.
    @Inject(method = {
            "<init>(ILnet/minecraft/world/entity/player/Inventory;ILnet/minecraftforge/items/IItemHandler;Ldev/gigaherz/enderthing/gui/IContainerInteraction;)V",
            "<init>(ILnet/minecraft/world/entity/player/Inventory;ILnet/neoforged/neoforge/items/IItemHandler;Ldev/gigaherz/enderthing/gui/IContainerInteraction;)V",
            "<init>(ILnet/minecraft/world/entity/player/Inventory;ILnet/minecraft/world/Container;Ldev/gigaherz/enderthing/gui/IContainerInteraction;)V"
    }, at = @At("RETURN"), require = 1, allow = 1)
    private void salts$opened(int id, Inventory inventory, int slot, @Coerce Object contents,
                              @Coerce Object interaction, CallbackInfo ci) {
        salts$viewer = (EnderKeyBinding.Viewer) interaction;
    }

    @Override public void salts$setEnderViewer(Player player, boolean visible) {
        if (salts$viewer == null || salts$hidden != visible) return;
        salts$hidden = !visible;
        if (visible) salts$viewer.openChest(player);
        else salts$viewer.closeChest(player);
    }

    @WrapOperation(method = {"removed", "m_6877_"}, at = @At(value = "INVOKE",
            target = "Ldev/gigaherz/enderthing/gui/IContainerInteraction;closeChest(Lnet/minecraft/world/entity/player/Player;)V"))
    private void salts$removed(@Coerce Object interaction, Player player, Operation<Void> original) {
        if (salts$viewer == null) return;
        salts$viewer = null;
        if (!salts$hidden) original.call(interaction, player);
    }
}
