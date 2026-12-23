package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.ultramega.playershells.container.ShellForgeContainerMenu;
import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** Leave the radial shell transfer and first-person view in the publisher's hands. */
public final class ShellMachines {
    static final String MOD = "playershells";
    static final String CENTRIFUGE = MOD + ":centrifuge";
    static final String FORGE = MOD + ":shell_forge";

    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private ShellMachines() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        CompatibilityRegistrations.register(MOD, () -> {
            for (String id : List.of(CENTRIFUGE, FORGE)) {
                var type = NativeMenuSupport.type(id);
                if (type == null || !BOUND.add(type)) continue;
                // Both releases append the same 36 inventory cells. 0.0.11 wraps
                // them in SlotItemHandler, so container identity alone is insufficient.
                NativeMenuSupport.bindNative(type, true, new DesktopMenuBindings.SlotAccess() {
                    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
                    @Override public boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, Inventory inventory) {
                        return slot.index >= menu.slots.size() - 36;
                    }
                }, null);
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
                DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
                    @Override public boolean usesNativeOpening() { return true; }
                    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) {
                        return true;
                    }
                });
                if (id.equals(FORGE)) ShellActions.bind(type);
            }
        });
    }

    static boolean active(DesktopServerPayloadContext<AbstractContainerMenu> context, ShellForgeContainerMenu menu) {
        var player = context.player();
        var block = menu.getBlockEntity();
        return context.visible() && !player.isSpectator() && menu.stillValid(player)
                && block != null && player.level().getBlockEntity(block.getBlockPos()) == block;
    }
}
