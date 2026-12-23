package com.salts_inventory_update.compat.nativewindows;

import static com.salts_inventory_update.compat.nativewindows.SecurityCraftDevice.*;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.geforcemods.securitycraft.inventory.DisguiseModuleMenu;
import net.geforcemods.securitycraft.inventory.InventoryScannerMenu;
import net.geforcemods.securitycraft.inventory.ItemContainer;
import net.geforcemods.securitycraft.inventory.KeycardReaderMenu;
import net.geforcemods.securitycraft.inventory.OwnerRestrictedSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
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
                NativeMenuSupport.bindNative(type, !device.handContainer(), SLOTS, null);
                if (device.handContainer()) DesktopItemSources.register(type,
                        (player, menu) -> source(player, menu, device.id));
                if (device == BRIEFCASE) DesktopMenuBindings.registerStorage(type,
                        (menu, slot) -> slot.container instanceof ItemContainer);
                if (device == READER) DeviceMessages.reader(type);
                if (device == SCANNER) DeviceMessages.scanner(type);
            }
        });
    }

    private static DesktopItemSources.Source source(Player player, AbstractContainerMenu menu, String id) {
        var stack = menu instanceof DisguiseModuleMenu module ? module.getInventory().getModule()
                : ((ItemContainer) menu.getSlot(0).container).getContainerStack();
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            if (stack.isEmpty() || inventory.getItem(i) != stack) continue;
            var item = stack.getItem();
            return new DesktopItemSources.Source(i, id + "/" + i, stack,
                    current -> player instanceof ServerPlayer ? current == stack : current.is(item));
        }
        throw new IllegalStateException("Missing source item for " + id);
    }

    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }

    @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
        return slot instanceof OwnerRestrictedSlot restricted && restricted.isGhostSlot();
    }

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
