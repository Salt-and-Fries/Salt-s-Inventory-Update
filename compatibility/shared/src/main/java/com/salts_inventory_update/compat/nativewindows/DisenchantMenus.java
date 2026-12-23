package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.RegistrationSet;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.BiConsumer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Version 5 selects one of two menus on the server. Version 6 always opens
 * the same menu and has a separate, empty toggle packet for the tile. */
final class DisenchantMenus {
    static final String MOD = "disenchanting_table";
    static final String TABLE = MOD + ":disenchanting_table";
    static final String MANUAL = MOD + ":disenchanting_menu";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final String ROOT = "io.github.jason13official.disenchanting_table.impl.common.";

    private DisenchantMenus() {}

    static synchronized void legacy() {
        bind(TABLE);
        bind(MANUAL);
    }

    static synchronized void modern(BiConsumer<MenuType<AbstractContainerMenu>,
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>> register) {
        var type = bind(TABLE);
        if (type == null) return;
        try {
            var config = Class.forName(ROOT + "ModConfig");
            var action = new Mode(config.getMethod("get"), config.getField("automaticModeAllowed"));
            register.accept(type, action::toggle);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Dis-Enchanting Table configuration", failure);
        }
    }

    private static MenuType<AbstractContainerMenu> bind(String name) {
        var type = NativeMenuSupport.type(name);
        if (type == null || !BOUND.add(type)) return null;
        NativeMenuSupport.bindNative(type, false);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
            @Override public boolean usesNativeOpening() { return true; }
            @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
        });
        return type;
    }

    private record Mode(Method config, Field allowed) {
        void toggle(DesktopServerPayloadContext<AbstractContainerMenu> context) {
            var player = context.player();
            var menu = context.menu();
            if (context.data().length != 0 || !context.visible() || player.isSpectator()
                    || !menu.getClass().getName().equals(ROOT + "menu.DisEnchantingMenu")
                    || !menu.stillValid(player)) return;
            try {
                if (!allowed.getBoolean(config.invoke(null))) return;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read Dis-Enchanting Table configuration", failure);
            }
            if (!(ForeignMenuAccess.invoke(menu, "getContainer") instanceof BlockEntity tile)
                    || !tile.getClass().getName().equals(ROOT + "block.tile.DisEnchantingTableTile")
                    || tile.isRemoved() || player.level() != tile.getLevel()
                    || !tile.getBlockPos().closerToCenterThan(player.position(), 8)
                    || player.level().getBlockEntity(tile.getBlockPos()) != tile) return;
            // The original tile refuses a switch with pending automatic output
            // and owns progress reset, book consumption, XP and synchronization.
            ForeignMenuAccess.invoke(tile, "toggleMode");
            context.broadcastChanges();
        }
    }
}
