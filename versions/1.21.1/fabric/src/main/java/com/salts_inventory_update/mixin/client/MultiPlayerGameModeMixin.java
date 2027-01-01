package com.salts_inventory_update.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.salts_inventory_update.client.InventoryDesktopScreen;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$toggleHeldItem(Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> result) {
        Minecraft client = Minecraft.getInstance();
        if (player == client.player && InventoryDesktopScreen.toggleHeldItemWindow(client, hand)) {
            result.setReturnValue(InteractionResult.CONSUME);
        }
    }

    // Vanilla tries interactAt first. Consume that attempt too, before either
    // packet can start another interaction with the just-closed entity.
    @Inject(method = "interactAt", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$toggleEntityAt(Player player, Entity target, EntityHitResult hit,
            InteractionHand hand, CallbackInfoReturnable<InteractionResult> result) {
        if (InventoryDesktopScreen.toggleEntityWindow(Minecraft.getInstance(), target)) result.setReturnValue(InteractionResult.CONSUME);
    }

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$toggleEntity(Player player, Entity target, InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> result) {
        if (InventoryDesktopScreen.toggleEntityWindow(Minecraft.getInstance(), target)) result.setReturnValue(InteractionResult.CONSUME);
    }

    @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$fullNativeClick(int menu, int slot, int button,
            net.minecraft.world.inventory.ClickType input, net.minecraft.world.entity.player.Player player, CallbackInfo ci) {
        if (com.salts_inventory_update.client.NativeContainerView.click(Minecraft.getInstance(), menu, slot, button, input)) ci.cancel();
    }

    @Inject(method = "handleInventoryButtonClick", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$nativeButton(int menu, int button, CallbackInfo ci) {
        var scope = com.salts_inventory_update.client.NativeContainerView.input();
        if (scope != null && scope.screen().getMenu().containerId == menu) {
            if (scope.context().inventoryAvailable())
                com.salts_inventory_update.client.DesktopContainerClient.queueNativeButton(scope, button);
            ci.cancel();
        }
    }

    @Inject(method = "handlePlaceRecipe", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$placeDesktopRecipe(int containerId, RecipeHolder<?> recipe, boolean useMaxItems, CallbackInfo ci) {
        var scope = com.salts_inventory_update.client.NativeContainerView.input();
        if (com.salts_inventory_update.client.NativeContainerView.isActive(Minecraft.getInstance()) && scope != null
                && scope.screen().getMenu().containerId == containerId) {
            com.salts_inventory_update.client.DesktopContainerClient.placeRecipe(scope.sessionId(), recipe.id(), useMaxItems);
            ci.cancel(); return;
        }
        if (InventoryDesktopScreen.interceptRecipeBookPlacement(Minecraft.getInstance(), containerId, recipe.id(), useMaxItems)) {
            ci.cancel();
        }
    }
}
