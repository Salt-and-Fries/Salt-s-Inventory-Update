package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.container.GridContainerMenu;
import com.refinedmods.refinedstorage.inventory.player.PlayerSlot;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.ultramega.universalgrid.apiiml.network.grid.WirelessUniversalGridSettingsUpdateMessage;
import com.ultramega.universalgrid.item.WirelessUniversalGrid;
import com.ultramega.universalgrid.item.WirelessUniversalGridItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.ultramega.universalgrid.apiiml.network.grid.WirelessUniversalGridSettingsUpdateMessage", remap = false)
abstract class ClassicUniversalSettingsMixin {
    // After the publisher writes its mode and cursor, replace the vanilla close
    // with its network item open while the desktop still owns this transition.
    @Inject(method = "lambda$handle$0", at = @At(value = "INVOKE",
            target = "Lcom/refinedmods/refinedstorage/container/GridContainerMenu;initSlots()V", remap = false),
            cancellable = true, remap = false)
    private static void siu$reopenSource(Player sender, WirelessUniversalGridSettingsUpdateMessage message, CallbackInfo ci) {
        if (!(sender instanceof ServerPlayer player) || !DesktopSessions.hasActiveSessionTransition(player)
                || !(player.containerMenu instanceof GridContainerMenu menu)
                || DesktopSessions.activeNetworkMenu(player).orElse(null) != menu
                || !(menu.getGrid() instanceof WirelessUniversalGrid grid) || menu.getDisabledSlotNumber() < 0) return;
        ci.cancel();
        var slot = new PlayerSlot(menu.getDisabledSlotNumber());
        var stack = slot.getStackFromSlot(player);
        if (stack == grid.getStack() && stack.getItem() instanceof WirelessUniversalGridItem item) {
            item.applyNetwork(player.getServer(), stack,
                    network -> network.getNetworkItemManager().open(player, stack, slot), player::sendSystemMessage);
        }
    }
}
