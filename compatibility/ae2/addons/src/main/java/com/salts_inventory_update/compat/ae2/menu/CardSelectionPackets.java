package com.salts_inventory_update.compat.ae2.menu;

import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import java.lang.reflect.Method;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;

/** Authorize a gesture against the open terminal's installed card, never a client-supplied stack or selection array. */
public final class CardSelectionPackets {
    public static final int INVENTORY = 40;
    public static final int HOTBAR = 41;

    private CardSelectionPackets() {}

    private record Access(Method upgradeHost, Method read, Method write, Method filterCount) {
        static Access resolve(Class<?> menu) {
            try {
                var host = menu.getMethod("getUpgradeHost");
                var type = host.getReturnType();
                return new Access(host, type.getMethod("getSelectedInventorySlots"),
                        type.getMethod("setSelectedInventorySlots", int[].class),
                        menu.getName().contains(".ae2insertexportcard.") ? null : type.getMethod("getActiveFilterSlotCount"));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot bind the terminal's import/export card", failure);
            }
        }

        int capacity(Object host) throws ReflectiveOperationException {
            return filterCount == null ? 18 : (int) filterCount.invoke(host);
        }
    }

    private static final ClassValue<Access> ACCESS = new ClassValue<>() {
        @Override protected Access computeValue(Class<?> type) { return Access.resolve(type); }
    };

    public static int capacity(AEBaseMenu menu) {
        var access = ACCESS.get(menu.getClass());
        try {
            return access.capacity(access.upgradeHost.invoke(menu));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the terminal card's filter capacity", failure);
        }
    }

    public static void register(MenuType<AEBaseMenu> type) {
        var key = BuiltInRegistries.MENU.getKey(type);
        String owner = switch (String.valueOf(key)) {
            case "ae2:insert_card", "ae2:export_card" -> "ae2insertexportcard";
            case "ae2importexportcard:import_card", "ae2importexportcard:export_card" -> "ae2importexportcard";
            default -> null;
        };
        if (owner == null) return;
        String menuClass = "com.ultramega." + owner + ".container.UpgradeContainerMenu";
        boolean export = key.getPath().equals("export_card");
        DesktopServerApi.registerPayload(type, key, request -> {
            var menu = request.menu();
            var data = request.data();
            if (!menu.getClass().getName().equals(menuClass) || menu.getPlayerInventory() != request.player().getInventory()
                    || !menu.stillValid(request.player()) || !menu.getCarried().isEmpty() || data.length != 2) {
                request.reject("No matching terminal card editor");
                return;
            }
            var access = ACCESS.get(menu.getClass());
            try {
                Object host = access.upgradeHost.invoke(menu);
                int[] selection = (int[]) access.read.invoke(host);
                if (!apply(selection, data[0], data[1], export, access.capacity(host))) {
                    request.reject("Invalid terminal card selection");
                    return;
                }
                access.write.invoke(host, selection);
                request.broadcastChanges();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot update the terminal card", failure);
            }
        });
    }

    /** Import toggles each position. Export cycles through the active numbered filters. */
    public static boolean apply(int[] values, int position, int button, boolean export, int capacity) {
        if ((values.length != 36 && values.length != 40) || capacity < 18 || capacity > 45
                || capacity % 9 != 0 || button < 0 || button > 1) return false;
        if (position != INVENTORY && position != HOTBAR && (position < 0 || position >= values.length)) return false;
        int start = position == HOTBAR ? 0 : position == INVENTORY ? 9 : position;
        int end = position == HOTBAR ? 9 : position == INVENTORY ? 36 : position + 1;
        int last = export ? capacity : 1;
        for (int i = start; i < end; i++) {
            values[i] = button == 1 || values[i] >= last ? 0 : values[i] + 1;
        }
        return true;
    }
}
