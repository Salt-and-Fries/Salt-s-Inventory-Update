package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.dank.DankContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tfar.dankstorage.menu.AbstractDankMenu;

/** Preserve the superclass slot/data broadcast. Replace only Dank's loop that sends
 * every lock every tick to player.containerMenu, which isn't a detached session. */
@Pseudo
@Mixin(targets = "tfar.dankstorage.menu.AbstractDankMenu", remap = false)
abstract class DankGhostMixin implements DankContents {
    @Unique private ItemStack[] siu$locks;

    @Override public int siu$dankRows() { return ((AbstractDankMenu) (Object) this).rows; }
    @Override public ItemStack siu$dankGhost(int slot) {
        return ((AbstractDankMenu) (Object) this).dankInventory.getGhostItem(slot);
    }

    // Release 16 writes each sorted stack before restoring its filter. Let the
    // inventory publish the finished state once, after the last restored ghost.
    @Inject(method = {"clickMenuButton", "method_7604", "m_6366_"}, at = @At(value = "INVOKE",
            target = "Ltfar/dankstorage/inventory/DankInterface;sort()V", shift = At.Shift.AFTER),
            remap = false, require = 1)
    private void siu$saveSortedFilters(CallbackInfoReturnable<Boolean> cir) {
        var menu = (AbstractDankMenu) (Object) this;
        if (menu.playerInventory.player instanceof ServerPlayer player
                && DesktopSessions.hasOpenSessionMatching(player, active -> active == menu)) {
            menu.dankInventory.setChangedDank();
        }
    }

    // The publisher overrides AbstractContainerMenu.broadcastChanges (intermediary and SRG names).
    @Inject(method = {"broadcastChanges", "method_7623", "m_38946_"}, at = @At(value = "FIELD", ordinal = 0,
            target = "Ltfar/dankstorage/menu/AbstractDankMenu;dankInventory:Ltfar/dankstorage/inventory/DankInterface;"),
            cancellable = true, remap = false, require = 1)
    private void siu$sendChangedLocks(CallbackInfo ci) {
        var menu = (AbstractDankMenu) (Object) this;
        if (!(menu.playerInventory.player instanceof ServerPlayer player)) return;
        siu$locks = siu$publishDankLocks(player, siu$locks);
        if (siu$locks != null) ci.cancel();
    }
}
