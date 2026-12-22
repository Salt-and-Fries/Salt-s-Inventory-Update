package com.salts_inventory_update.compat.sophisticated.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;
import java.util.function.BiConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import org.jspecify.annotations.Nullable;

/** A player slot opens a new menu. A storage slot navigates inside its owning session. */
public record BackpackShortcuts(Predicate<InputConstants.Key> binding,
                                ObjIntConsumer<DesktopInputContext<?, ?>> navigate) {
    public static BackpackShortcuts register(MenuType<?> type, Predicate<InputConstants.Key> binding,
            BiConsumer<Integer, String> open, ObjIntConsumer<DesktopInputContext<?, ?>> navigate) {
        DesktopClientApi.registerBuiltinAttachment(BuiltInRegistries.MENU.getKey(type),
                DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new BackpackKeys(binding, open));
        return new BackpackShortcuts(binding, navigate);
    }

    static boolean inventory(DesktopInputContext<?, ?> context, int slotId, InputConstants.Key key,
            Predicate<InputConstants.Key> binding, BiConsumer<Integer, String> open) {
        if (slotId < 0 || !matches(key, binding)) return false;
        var player = context.minecraft().player;
        if (player == null || slotId >= player.inventoryMenu.slots.size()) return false;
        var slot = player.inventoryMenu.getSlot(slotId);
        if (slot.container != player.getInventory() || !slot.isActive()
                || !(slot.getItem().getItem() instanceof BackpackItem)) return false;
        int index = slot.getContainerSlot();
        String handler;
        if (index >= 0 && index < Inventory.INVENTORY_SIZE) handler = PlayerInventoryProvider.MAIN_INVENTORY;
        else if (index == Inventory.SLOT_OFFHAND) handler = PlayerInventoryProvider.OFFHAND_INVENTORY;
        else if (index == EquipmentSlot.CHEST.getIndex(Inventory.INVENTORY_SIZE)) handler = PlayerInventoryProvider.ARMOR_INVENTORY;
        else return false;
        if (DesktopClientApi.canDispatchOptimisticMutationNow()) open.accept(index, handler);
        return true;
    }

    boolean handle(DesktopInputContext<?, ?> context, @Nullable Slot slot, InputConstants.Key key) {
        if (!matches(key, binding)) return false;
        var menu = (StorageContainerMenuBase<?>) context.model();
        boolean enter = menu.isFirstLevelStorage();
        if (enter && (slot == null || !(slot.getItem().getItem() instanceof BackpackItem))) {
            return context.windowHandle().close();
        }
        if (enter && (slot.getItem().getCount() != 1 || slot.index < 0
                || slot.index >= menu.getNumberOfStorageInventorySlots() || menu.getSlot(slot.index) != slot)) return false;
        if (DesktopClientApi.canDispatchOptimisticMutationNow()) navigate.accept(context, enter ? slot.index : -1);
        return true;
    }

    private static boolean matches(InputConstants.Key key, Predicate<InputConstants.Key> binding) {
        return !InputConstants.UNKNOWN.equals(key) && binding.test(key);
    }
}
