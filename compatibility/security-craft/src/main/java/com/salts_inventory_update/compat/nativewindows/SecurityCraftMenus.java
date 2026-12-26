package com.salts_inventory_update.compat.nativewindows;

import static com.salts_inventory_update.compat.nativewindows.SecurityCraftDevice.*;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.geforcemods.securitycraft.inventory.BlockPocketManagerMenu;
import net.geforcemods.securitycraft.inventory.InventoryScannerMenu;
import net.geforcemods.securitycraft.inventory.ItemContainer;
import net.geforcemods.securitycraft.inventory.KeycardReaderMenu;
import net.geforcemods.securitycraft.inventory.OwnerRestrictedSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** The original menus and their permission checks stay authoritative. */
public final class SecurityCraftMenus implements DesktopMenuBindings.SlotAccess {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final SecurityCraftMenus SLOTS = new SecurityCraftMenus();

    private SecurityCraftMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        CompatibilityRegistrations.register(MOD, () -> {
            for (var device : SecurityCraftDevice.values()) {
                var type = NativeMenuSupport.type(device.id);
                if (type == null || !BOUND.add(type)) continue;
                if (device == POCKET) {
                    DesktopMenuBindings.register(type, SLOTS, true, null, null, POCKET_GESTURES);
                    DesktopMenuBindings.registerStorage(type, SecurityCraftMenus::pocketStorage);
                } else NativeMenuSupport.bindNative(type, !device.handContainer(), SLOTS, null);
                if (device == BRIEFCASE) DesktopMenuBindings.registerStorage(type,
                        (menu, slot) -> slot.container instanceof ItemContainer);
                if (device == READER) DeviceMessages.reader(type);
                if (device == SCANNER) DeviceMessages.scanner(type);
            }
        });
    }

    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }

    @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
        return slot instanceof OwnerRestrictedSlot restricted && restricted.isGhostSlot();
    }

    private static boolean pocketStorage(AbstractContainerMenu menu, Slot slot) {
        return menu instanceof BlockPocketManagerMenu pocket && pocket.hasStorageModule
                && slot.index >= 36 && slot.index < 92;
    }

    // Earlier releases wrap the grid in SlotItemHandler. Its placeholder container
    // is shared across managers, so the block entity identifies the actual grid.
    private static final DesktopMenuBindings.GesturePolicy POCKET_GESTURES = new DesktopMenuBindings.GesturePolicy() {
        @Override public Object physicalOwner(AbstractContainerMenu menu, Slot slot) {
            return pocketStorage(menu, slot) ? ((BlockPocketManagerMenu) menu).be : slot.container;
        }
        @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) { return true; }
        @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) { return false; }
    };

    static void scanner(DesktopServerPayloadContext<AbstractContainerMenu> context, int index, Runnable action) {
        var player = context.player();
        if (!context.visible() || player.isSpectator() || !(context.menu() instanceof InventoryScannerMenu menu)
                || menu.be == null || menu.be.isRemoved() || !menu.stillValid(player)
                || player.level().getBlockEntity(menu.be.getBlockPos()) != menu.be || !menu.be.isOwnedBy(player)
                || index < 0 || index >= 10 || index >= menu.slots.size()
                || !SLOTS.isVirtualSlot(menu, menu.getSlot(index))) {
            context.reject("Missing scanner filter or owner");
            return;
        }
        DesktopSessions.withSessionTransition(player, context.sessionId(), action);
        context.broadcastChanges();
    }

    // Two publisher messages consult player.containerMenu as well as the
    // reader. Bind both identities before invoking the original handler.
    static void reader(DesktopServerPayloadContext<AbstractContainerMenu> context, BlockPos pos, Runnable action) {
        var player = context.player();
        if (!context.visible() || player.isSpectator() || !(context.menu() instanceof KeycardReaderMenu menu)
                || menu.be == null || menu.be.isRemoved() || !menu.be.getBlockPos().equals(pos)
                || !player.level().isLoaded(pos) || player.level().getBlockEntity(pos) != menu.be
                || !menu.stillValid(player)) {
            context.reject("The keycard reader no longer matches the open menu");
            return;
        }
        DesktopSessions.withSessionTransition(player, context.sessionId(), action);
        context.broadcastChanges();
    }
}
