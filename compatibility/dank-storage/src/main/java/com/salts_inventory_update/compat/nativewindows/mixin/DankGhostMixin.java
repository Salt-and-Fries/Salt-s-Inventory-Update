package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tfar.dankstorage.menu.DankMenu;
import tfar.dankstorage.network.client.S2CSendGhostSlotPacket;

/** Preserve the superclass slot/data broadcast. Replace only Dank's loop that sends
 * every lock every tick to player.containerMenu, which isn't a detached session. */
@Pseudo
@Mixin(targets = "tfar.dankstorage.menu.DankMenu", remap = false)
abstract class DankGhostMixin {
    @Unique private ItemStack[] siu$locks;

    // The publisher overrides AbstractContainerMenu.broadcastChanges (intermediary method_7623).
    @Inject(method = {"broadcastChanges", "method_7623"}, at = @At(value = "FIELD", ordinal = 0,
            target = "Ltfar/dankstorage/menu/DankMenu;dankInventory:Ltfar/dankstorage/inventory/DankInventory;"),
            cancellable = true, remap = false, require = 1)
    private void siu$sendChangedLocks(CallbackInfo ci) {
        var menu = (DankMenu) (Object) this;
        if (!(menu.playerInventory.player instanceof ServerPlayer player)
                || !DesktopSessions.hasOpenSessionMatching(player, open -> open == menu)) return;
        int slots = menu.dankInventory.slotCount();
        if (siu$locks == null || siu$locks.length != slots) siu$locks = new ItemStack[slots];
        for (int slot = 0; slot < slots; slot++) {
            var stack = menu.dankInventory.getGhostItem(slot);
            var previous = siu$locks[slot];
            if (previous == null ? stack.isEmpty() : ItemStack.matches(previous, stack)) continue;
            var packet = new S2CSendGhostSlotPacket(menu.containerId, slot, stack);
            var data = DesktopPayloadCodecs.encode(player.registryAccess(), S2CSendGhostSlotPacket.STREAM_CODEC, packet);
            if (DesktopSessions.sendSessionPayload(player, menu.containerId, S2CSendGhostSlotPacket.TYPE.id(), data))
                siu$locks[slot] = stack.copy();
        }
        ci.cancel();
    }
}
