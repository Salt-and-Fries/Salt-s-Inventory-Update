package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.WorkshopActions;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** The workbench only considers an occupied menu when its exact tile owns it. Preserve
 * this check for multiple workbenches without replacing the player's active menu. */
@Pseudo
@Mixin(targets = "com.mrcrayfish.furniture.refurbished.blockentity.WorkbenchBlockEntity", remap = false)
abstract class FurnitureWorkbenchMixin {
    @Unique private AbstractContainerMenu salts$benchOf(Player player, AbstractContainerMenu original) {
        if (WorkshopActions.owns(original, this)) return original;
        AbstractContainerMenu[] result = {original};
        DesktopSessions.hasOpenSessionMatching(player, candidate -> {
            if (!WorkshopActions.owns(candidate, this)) return false;
            result[0] = candidate;
            return true;
        });
        return result[0];
    }

    @WrapOperation(method = {"getUser", "sendCountsToUser"}, at = {
        @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;", remap = false),
        @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;f_36096_:Lnet/minecraft/world/inventory/AbstractContainerMenu;", remap = false),
        @At(value = "FIELD", target = "Lnet/minecraft/class_1657;field_7512:Lnet/minecraft/class_1703;", remap = false)
    }, require = 2, remap = false)
    private AbstractContainerMenu salts$bench(Player player, Operation<AbstractContainerMenu> original) {
        return salts$benchOf(player, original.call(player));
    }

    @WrapOperation(method = "sendCountsToUser", at = @At(value = "INVOKE",
        target = "Lcom/mrcrayfish/framework/api/network/FrameworkNetwork;sendToPlayer", remap = false), remap = false)
    private void salts$counts(@Coerce Object network, Supplier<?> owner, @Coerce Object message, Operation<Void> original) {
        if (owner.get() instanceof ServerPlayer player) {
            var menu = salts$benchOf(player, player.containerMenu);
            if (menu != player.containerMenu) {
                WorkshopActions.publish(player, menu, message);
                return;
            }
        }
        original.call(network, owner, message);
    }
}
