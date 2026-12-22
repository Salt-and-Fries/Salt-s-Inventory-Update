package com.salts_inventory_update.compat.sophisticated.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.sophisticated.BackpackInventorySlots;
import java.util.function.BiConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

/** A player slot opens a new menu. A storage slot navigates inside its owning session. */
@FunctionalInterface
public interface BackpackShortcuts {
    boolean handle(DesktopInputContext<AbstractContainerMenu, Void> context, int slotId, InputConstants.Key key);

    static void register(MenuType<?> type, Predicate<InputConstants.Key> binding,
            BiConsumer<Integer, String> open, ObjIntConsumer<DesktopInputContext<?, ?>> navigate) {
        BackpackShortcuts player = (context, slotId, key) -> inventory(context, slotId, key, binding, open);
        var id = BuiltInRegistries.MENU.getKey(type);
        DesktopClientApi.registerBuiltinAttachment(id.withSuffix("/inventory"),
                DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new BackpackKeys(player));
        DesktopClientApi.registerBuiltinAttachment(id.withSuffix("/character"),
                DesktopWorkspaceWindow.Kind.CHARACTER, () -> new BackpackKeys(player));
        registerStorage(type, binding, navigate);
    }

    static void registerStorage(MenuType<?> type, Predicate<InputConstants.Key> binding,
                                ObjIntConsumer<DesktopInputContext<?, ?>> navigate) {
        DesktopClientApi.registerBuiltinAttachment(BuiltInRegistries.MENU.getKey(type).withSuffix("/nested"),
                DesktopWorkspaceWindow.Kind.STORAGE,
                menu -> menu instanceof StorageContainerMenuBase<?> && menu.getType() == type,
                () -> new BackpackKeys((context, slotId, key) -> matches(key, binding) && nested(context, slotId, navigate)));
    }

    private static boolean inventory(DesktopInputContext<?, ?> context, int slotId, InputConstants.Key key,
            Predicate<InputConstants.Key> binding, BiConsumer<Integer, String> open) {
        if (slotId < 0 || !matches(key, binding)) return false;
        var player = context.minecraft().player;
        if (player == null || slotId >= player.inventoryMenu.slots.size()) return false;
        var slot = player.inventoryMenu.getSlot(slotId);
        if (slot.container != player.getInventory() || !slot.isActive()
                || !(slot.getItem().getItem() instanceof BackpackItem)) return false;
        int index = slot.getContainerSlot();
        String handler = BackpackInventorySlots.handler(index);
        if (handler == null) return false;
        if (DesktopItemSources.isInventorySlotLocked(player, index)) return false;
        if (DesktopClientApi.canDispatchOptimisticMutationNow()) open.accept(index, handler);
        return true;
    }

    private static boolean nested(DesktopInputContext<?, ?> context, int slotId,
                                  ObjIntConsumer<DesktopInputContext<?, ?>> navigate) {
        var menu = (StorageContainerMenuBase<?>) context.model();
        Slot slot = slotId < 0 ? null : DesktopMenuBindings.slot(menu, slotId);
        boolean enter = menu.isFirstLevelStorage();
        int index = -1;
        if (enter) {
            if (slot == null || !(slot.getItem().getItem() instanceof BackpackItem)) return context.windowHandle().close();
            index = slot.index;
            if (slot.getItem().getCount() != 1 || index < 0
                    || index >= menu.getNumberOfStorageInventorySlots() || menu.getSlot(index) != slot) return false;
        }
        if (DesktopClientApi.canDispatchOptimisticMutationNow()) navigate.accept(context, index);
        return true;
    }

    private static boolean matches(InputConstants.Key key, Predicate<InputConstants.Key> binding) {
        return !InputConstants.UNKNOWN.equals(key) && binding.test(key);
    }
}
