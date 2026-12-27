package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.OccultStorage;
import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.common.container.storage.StorageControllerContainerBase", remap = false)
abstract class OccultReservationMixin {
    @Shadow(remap = false) public static ConcurrentMap<BlockPos, UUID> openContainers;

    // Both blocks reserve after openMenu, even when using a source a second
    // time toggled it closed. Preserve native opens and require a live host.
    @Inject(method = "reserve", at = @At("HEAD"), cancellable = true, remap = false)
    private static void siu$requireOpenTerminal(Player player, BlockPos position, CallbackInfo ci) {
        if (player instanceof ServerPlayer user && user.containerMenu == user.inventoryMenu
                && DesktopSessions.shouldCapture(user)
                && !DesktopSessions.hasOpenSessionMatching(user, menu -> position.equals(OccultStorage.reservation(menu))))
            ci.cancel();
    }

    // Vanilla has one open terminal. Detached windows must not release all
    // reservations of this UUID when only one of them closes.
    @WrapOperation(method = {"removed", "m_6877_"}, at = @At(value = "INVOKE",
            target = "Ljava/util/Collection;removeIf(Ljava/util/function/Predicate;)Z"), remap = false)
    private boolean siu$releaseTerminal(Collection<UUID> owners, Predicate<UUID> matches,
                                        Operation<Boolean> original, Player player) {
        var menu = (AbstractContainerMenu) (Object) this;
        // In single-player the client mirror shares the publisher's static
        // reservation map with the server. Only the server may release it.
        if (menu instanceof OccultStorage.ClientTerminal client && client.siu$hostedTerminal()) return false;
        if (!(player instanceof ServerPlayer user) || user.containerMenu == menu || !DesktopSessions.shouldCapture(user))
            return original.call(owners, matches);
        var position = OccultStorage.reservation(menu);
        return position != null && openContainers.remove(position, user.getUUID());
    }
}
