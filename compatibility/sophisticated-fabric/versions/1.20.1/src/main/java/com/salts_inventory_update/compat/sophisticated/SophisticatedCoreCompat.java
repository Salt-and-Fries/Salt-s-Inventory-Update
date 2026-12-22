package com.salts_inventory_update.compat.sophisticated;


import com.salts_inventory_update.compat.sophisticated.mixin.SlotSuppliedHandlerAccessor;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SlotItemHandler;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SlotSuppliedHandler;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase.StorageUpgradeSlot;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageInventorySlot;

/** Shared Core adapters installed only after at least one supported Sophisticated mod is present. */
public final class SophisticatedCoreCompat {
    public static final net.minecraft.resources.ResourceLocation STORAGE_COLUMNS =
            new net.minecraft.resources.ResourceLocation("salts_inventory_compat", "sophisticated_columns");

    private static final DesktopMenuBindings.GesturePolicy MAIN_MENU_GESTURE_POLICY = new DesktopMenuBindings.GesturePolicy() {
        @Override
        public boolean canQuickCraft(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot, ItemStack carried) {
            return StorageContainerMenuBase.canItemQuickReplace(slot, carried);
        }

        @Override
        public int quickCraftPlaceCount(
            AbstractContainerMenu menu,
            net.minecraft.world.inventory.Slot slot,
            int targetCount,
            int quickCraftType,
            ItemStack carried
        ) {
            return StorageContainerMenuBase.getQuickCraftPlaceCount(slot, targetCount, quickCraftType, carried);
        }

        @Override
        public int quickCraftMaxStackSize(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot, ItemStack carried) {
            return slot instanceof StorageInventorySlot
                ? slot.getMaxStackSize(carried)
                : Math.min(carried.getMaxStackSize(), slot.getMaxStackSize(carried));
        }

        @Override
        public boolean allowsPickupAll(AbstractContainerMenu menu, ItemStack carried, net.minecraft.world.inventory.Slot slot) {
            if (!(menu instanceof StorageContainerMenuBase<?> storage)) {
                return true;
            }
            return storage.getSlotUpgradeContainer(slot)
                .map(container -> container.allowsPickupAll(slot))
                .orElse(true);
        }

        @Override
        public int repeatedQuickMoveLimit(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot, ItemStack stack) {
            if (!(menu instanceof StorageContainerMenuBase<?> storage)) {
                return Integer.MAX_VALUE;
            }
            return Integer.MAX_VALUE; // Native release has no per-upgrade repeat limit.
        }

        @Override
        public boolean useNativeQuickMove(AbstractContainerMenu menu) {
            return menu instanceof StorageContainerMenuBase<?>;
        }

        @Override
        public boolean allowsTargetedQuickMoveSource(
            AbstractContainerMenu menu,
            net.minecraft.world.inventory.Slot slot
        ) {
            if (!(menu instanceof StorageContainerMenuBase<?> storage)) {
                return true;
            }
            return !(slot instanceof StorageUpgradeSlot) && storage.getSlotUpgradeContainer(slot).isEmpty();
        }

        @Override
        public Object physicalOwner(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot) {
            return sophisticatedPhysicalOwner(menu, slot);
        }

        @Override
        public int physicalIndex(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot) {
            return sophisticatedPhysicalIndex(slot);
        }
    };
    private static final DesktopMenuBindings.GesturePolicy SETTINGS_MENU_GESTURE_POLICY = new DesktopMenuBindings.GesturePolicy() {
        @Override
        public boolean canQuickCraft(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot, ItemStack carried) {
            return false;
        }

        @Override
        public int quickCraftPlaceCount(
            AbstractContainerMenu menu,
            net.minecraft.world.inventory.Slot slot,
            int targetCount,
            int quickCraftType,
            ItemStack carried
        ) {
            return 0;
        }

        @Override
        public int quickCraftMaxStackSize(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot, ItemStack carried) {
            return 0;
        }

        @Override
        public boolean allowsPickupAll(AbstractContainerMenu menu, ItemStack carried, net.minecraft.world.inventory.Slot slot) {
            return false;
        }

        @Override
        public boolean allowsPickupAllAnchor(
            AbstractContainerMenu menu,
            ItemStack carried,
            net.minecraft.world.inventory.Slot slot
        ) {
            return false;
        }

        @Override
        public int repeatedQuickMoveLimit(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot, ItemStack stack) {
            return 0;
        }

        @Override
        public boolean allowsTargetedQuickMoveSource(
            AbstractContainerMenu menu,
            net.minecraft.world.inventory.Slot slot
        ) {
            return false;
        }

        @Override
        public Object physicalOwner(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot) {
            return sophisticatedPhysicalOwner(menu, slot);
        }

        @Override
        public int physicalIndex(AbstractContainerMenu menu, net.minecraft.world.inventory.Slot slot) {
            return sophisticatedPhysicalIndex(slot);
        }
    };

    private SophisticatedCoreCompat() {
    }

    public static void initializeCommon() {
    }

    public static void initializeClient() {
        var id = new net.minecraft.resources.ResourceLocation("salts_inventory_compat", "sophisticated_stash");
        com.salts_inventory_update.api.client.desktop.DesktopClientApi.registerBuiltinAttachment(
                id, com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY,
                com.salts_inventory_update.compat.sophisticated.client.SophisticatedStashIndicators::new);
    }

    public static net.p3pp3rf1y.sophisticatedcore.api.IStashStorageItem.StashResult stashResult(
            net.minecraft.world.entity.player.Player player, net.p3pp3rf1y.sophisticatedcore.api.IStashStorageItem item,
            ItemStack storage, ItemStack input) {
        return item.getItemStashable(storage, input);
    }

    public static void registerMainMenu(MenuType<?> menuType) {
        DesktopMenuBindings.registerStorage(menuType,
            (menu, slot) -> MAIN_MENU_GESTURE_POLICY.allowsTargetedQuickMoveSource(menu, slot));
        SophisticatedLegacyMessageBridge.register(menuType);

    }

    public static void registerSettingsMenu(MenuType<?> menuType) {
        SophisticatedLegacyMessageBridge.register(menuType);

    }

    public static DesktopMenuBindings.GesturePolicy mainMenuGesturePolicy() {
        return MAIN_MENU_GESTURE_POLICY;
    }

    public static DesktopMenuBindings.GesturePolicy settingsMenuGesturePolicy() {
        return SETTINGS_MENU_GESTURE_POLICY;
    }

    private static Object sophisticatedPhysicalOwner(
        AbstractContainerMenu menu,
        net.minecraft.world.inventory.Slot slot
    ) {
        if (slot instanceof SlotItemHandler itemHandlerSlot) {
            return itemHandlerSlot.getItemHandler();
        }
        return slot.container;
    }

    private static int sophisticatedPhysicalIndex(net.minecraft.world.inventory.Slot slot) {
        if (slot instanceof SlotSuppliedHandler supplied) {
            // SlotSuppliedHandler deliberately passes zero to Slot and keeps the real index here.
            return ((SlotSuppliedHandlerAccessor) supplied).salts_inventory_update$slot();
        }
        return slot.getContainerSlot();
    }

}
