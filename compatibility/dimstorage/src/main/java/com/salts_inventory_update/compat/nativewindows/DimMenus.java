package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Configuration edits reopen the same block through the original menu provider. */
public final class DimMenus {
    static final String MOD = "dimstorage";
    static final String CHEST = "dimstorage:dimensional_chest";
    static final String TANK = "dimstorage:dimensional_tank";
    static final String TABLET = "dimstorage:dimensional_tablet";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private DimMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register(MOD, () -> {
            for (var id : new String[]{CHEST, TANK, TABLET}) {
                var type = NativeMenuSupport.type(id);
                if (type == null || !BOUND.add(type)) continue;
                NativeMenuSupport.bindNative(type, !id.equals(TABLET));
                if (!id.equals(TANK))
                    DesktopMenuBindings.registerStorage(type, (menu, slot) -> slot.index >= 0 && slot.index < 54);
                if (id.equals(TABLET)) bindTablet(type);
                else DimUpdates.register(type, id.equals(CHEST));
            }
        });
    }

    // The tablet constructor resolves the main hand directly, without a
    // container stack field. Protect that exact hand while the menu is open.
    private static void bindTablet(MenuType<?> type) {
        DesktopItemSources.register(type, (player, menu) -> {
            var tablet = player.getMainHandItem();
            var inventory = player.getInventory();
            if (!tablet.isEmpty()) {
                for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                    if (inventory.getItem(slot) == tablet)
                        return new DesktopItemSources.Source(slot, TABLET + "/" + slot, tablet, stack ->
                                player instanceof ServerPlayer ? stack == tablet && player.getMainHandItem() == tablet
                                        : stack.is(tablet.getItem()));
                }
            }
            throw new IllegalStateException("Missing main-hand dimensional tablet");
        });
    }

    static void update(DesktopServerPayloadContext<AbstractContainerMenu> context, BlockEntity owner,
                       BlockPos position, Runnable apply) {
        var player = context.player();
        var level = player.level();
        if (!context.visible() || player.isSpectator() || owner == null || owner.isRemoved()
                || !owner.getBlockPos().equals(position) || !level.isLoaded(position)
                || level.getBlockEntity(position) != owner || !context.menu().stillValid(player)) {
            context.reject("No matching dimensional storage device");
            return;
        }
        DesktopSessions.withSessionTransition(player, context.sessionId(), apply);
    }
}
