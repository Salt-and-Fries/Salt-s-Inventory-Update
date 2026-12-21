package com.salts_inventory_update.inventory;


import com.salts_inventory_update.platform.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.salts_inventory_update.mixin.accessor.AbstractContainerMenuAccessor;
import com.salts_inventory_update.network.DesktopPackets;
import com.salts_inventory_update.network.DesktopPackets.InventoryExpansionSyncPayload;
import com.salts_inventory_update.protocol.DesktopProtocol;

public final class InventoryExpansion {
    public static final int VANILLA_MAIN_START = 9;
    public static final int VANILLA_MAIN_END = 36;
    public static final int HOTBAR_START = 0;
    public static final int HOTBAR_END = 9;
    public static final int VANILLA_PLAYER_MENU_SLOTS = 46;
    public static final int HARD_MAX_EXTRA_SLOTS = DesktopProtocol.MAX_EXPANSION_SLOTS;

    private static final String EXTRA_SLOT_COUNT_KEY = "salts_inventory_update_extra_slot_count";
    private static final String EXTRA_INVENTORY_KEY = "salts_inventory_update_extra_inventory";
    private static final int EXTRA_MENU_SLOT_X = 8;
    private static final int EXTRA_MENU_SLOT_Y = 142;

    private InventoryExpansion() {
    }

    public static InventoryExpansionAccess access(net.minecraft.world.entity.player.Player player) {
        return (InventoryExpansionAccess) player;
    }

    public static int costForNextSlot(net.minecraft.world.entity.player.Player player) {
        return costForNextSlot(access(player).salts_inventory_update$getExtraSlotCount());
    }

    public static int costForNextSlot(int currentExtraSlotCount) {
        int clampedCount = clampSlotCount(currentExtraSlotCount);
        return clampedCount >= HARD_MAX_EXTRA_SLOTS ? Integer.MAX_VALUE : clampedCount + 1;
    }

    public static int clampSlotCount(int slotCount) {
        return Math.max(0, Math.min(slotCount, HARD_MAX_EXTRA_SLOTS));
    }

    public static boolean isExtraSlot(Slot slot) {
        return slot instanceof InventoryExpansionSlot;
    }

    public static boolean isMainInventorySlot(net.minecraft.world.entity.player.Player player, Slot slot) {
        boolean vanillaMain = slot.container == com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory.get(player)
            && slot.getContainerSlot() >= VANILLA_MAIN_START
            && slot.getContainerSlot() < VANILLA_MAIN_END;
        boolean negotiatedExtra = slot instanceof InventoryExpansionSlot
            && isGameplayEnabled(player)
            && slot.container == access(player).salts_inventory_update$getExtraInventory();
        return vanillaMain || negotiatedExtra;
    }

    public static int storageOrder(Slot slot) {
        if (isExtraSlot(slot)) {
            return VANILLA_MAIN_END + slot.getContainerSlot();
        }
        return slot.getContainerSlot();
    }

    /** Remove only Core-owned slots and their matching synchronization entries before a native rebuild. */
    public static void detachMenuSlots(InventoryMenu menu) {
        var accessor = (AbstractContainerMenuAccessor) menu;
        for (int i = menu.slots.size() - 1; i >= 0; i--) if (isExtraSlot(menu.slots.get(i))) {
            menu.slots.remove(i);
            accessor.salts_inventory_update$getLastSlots().remove(i);
            accessor.salts_inventory_update$getRemoteSlots().remove(i);
        }
        for (int i = 0; i < menu.slots.size(); i++) menu.slots.get(i).index = i;
    }

    public static void appendMissingMenuSlots(InventoryMenu menu, net.minecraft.world.entity.player.Player player) {
        if (!isTopologyEnabled(player)) {
            return;
        }

        PlayerExtraInventory extraInventory = access(player).salts_inventory_update$getExtraInventory();
        int existing = 0;
        for (Slot slot : menu.slots) {
            if (slot instanceof InventoryExpansionSlot && slot.container == extraInventory) {
                existing++;
            }
        }

        for (int i = existing; i < extraInventory.getContainerSize(); i++) {
            int x = EXTRA_MENU_SLOT_X + i % 9 * 18;
            int y = EXTRA_MENU_SLOT_Y + i / 9 * 18;
            ((AbstractContainerMenuAccessor) menu).salts_inventory_update$invokeAddSlot(new InventoryExpansionSlot(extraInventory, i, x, y));
        }
    }

    public static boolean insertIntoExtra(net.minecraft.world.entity.player.Player player, ItemStack stack) {
        if (!isGameplayEnabled(player)) {
            return false;
        }

        return access(player).salts_inventory_update$getExtraInventory().insert(stack);
    }

    public static void ensurePlayerMenuCanReadSlotCount(net.minecraft.world.entity.player.Player player, int packetSlotCount) {
        if (!isTopologyEnabled(player)) {
            return;
        }

        if (packetSlotCount <= player.inventoryMenu.slots.size()) {
            return;
        }

        // Native equipment owns its own materialization and sync. Never infer expanded storage
        // from an unknown accessory index while another mod's slot data is still arriving.
        if (com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi.hasDynamicEquipment()) return;

        // Installed equipment may extend the native menu. Count only slots
        // absent from this menu, preserving the expansion slots already attached.
        int nativeSlots = 0;
        for (Slot slot : player.inventoryMenu.slots) if (!isExtraSlot(slot)) nativeSlots++;
        int expectedExtraSlots = clampSlotCount(packetSlotCount - nativeSlots);
        InventoryExpansionAccess access = access(player);
        if (expectedExtraSlots > access.salts_inventory_update$getExtraSlotCount()) {
            access.salts_inventory_update$setExtraSlotCount(expectedExtraSlots);
        } else {
            appendMissingMenuSlots(player.inventoryMenu, player);
        }
    }

    public static void save(net.minecraft.world.entity.player.Player player, CompoundTag output) {
        InventoryExpansionAccess access = access(player);
        int extraSlotCount = access.salts_inventory_update$getExtraSlotCount();
        output.putInt(EXTRA_SLOT_COUNT_KEY, extraSlotCount);

        ListTag outputList = new ListTag();
        PlayerExtraInventory extraInventory = access.salts_inventory_update$getExtraInventory();
        for (int slot = 0; slot < extraInventory.getContainerSize(); slot++) {
            ItemStack stack = extraInventory.getItem(slot);
            if (!stack.isEmpty()) {
                CompoundTag slotTag = new CompoundTag();
                slotTag.putInt("Slot", slot);
                slotTag.put("Item", stack.save(new CompoundTag()));
                outputList.add(slotTag);
            }
        }
        output.put(EXTRA_INVENTORY_KEY, outputList);
    }

    public static void load(net.minecraft.world.entity.player.Player player, CompoundTag input) {
        int extraSlotCount = clampSlotCount(input.getInt(EXTRA_SLOT_COUNT_KEY));
        NonNullList<ItemStack> stacks = NonNullList.withSize(extraSlotCount, ItemStack.EMPTY);
        ListTag savedSlots = input.getList(EXTRA_INVENTORY_KEY, Tag.TAG_COMPOUND);
        for (int index = 0; index < savedSlots.size(); index++) {
            CompoundTag savedSlot = savedSlots.getCompound(index);
            int slot = savedSlot.getInt("Slot");
            ItemStack stack = ItemStack.of(savedSlot.getCompound("Item"));
            if (slot >= 0 && slot < extraSlotCount && !stack.isEmpty()) {
                stacks.set(slot, stack);
            }
        }

        InventoryExpansionAccess access = access(player);
        access.salts_inventory_update$setExtraSlotCount(extraSlotCount);
        access.salts_inventory_update$getExtraInventory().loadSnapshot(stacks);
    }

    public static void copyFrom(
        net.minecraft.world.entity.player.Player target,
        net.minecraft.world.entity.player.Player source,
        boolean copyContents
    ) {
        boolean topologyEnabled = isTopologyEnabled(source);
        boolean gameplayEnabled = isGameplayEnabled(source);
        if (target != source) {
            setTopologyEnabled(source, false);
        }
        setTopologyEnabled(target, topologyEnabled);
        setGameplayEnabled(target, gameplayEnabled);
        InventoryExpansionAccess sourceAccess = access(source);
        InventoryExpansionAccess targetAccess = access(target);
        targetAccess.salts_inventory_update$setExtraSlotCount(sourceAccess.salts_inventory_update$getExtraSlotCount());
        targetAccess.salts_inventory_update$getExtraInventory().copyFrom(sourceAccess.salts_inventory_update$getExtraInventory(), copyContents);
    }

    public static void replaceFrom(
        net.minecraft.world.entity.player.Player target,
        net.minecraft.world.entity.player.Player source
    ) {
        InventoryExpansionAccess sourceAccess = access(source);
        InventoryExpansionAccess targetAccess = access(target);
        targetAccess.salts_inventory_update$setExtraSlotCount(sourceAccess.salts_inventory_update$getExtraSlotCount());
        targetAccess.salts_inventory_update$getExtraInventory().copyFrom(sourceAccess.salts_inventory_update$getExtraInventory(), true);
    }

    public static void syncToClient(ServerPlayer player) {
        if (isTopologyEnabled(player) && ServerPlayNetworking.canSend(player, InventoryExpansionSyncPayload.TYPE)) {
            InventoryExpansionAccess access = access(player);
            InventoryExpansionSyncPayload payload = new InventoryExpansionSyncPayload(
                access.salts_inventory_update$getExtraSlotCount(),
                access.salts_inventory_update$getExtraInventory().snapshot()
            );
            ServerPlayNetworking.send(player, payload.id(), DesktopPackets.toBuffer(payload));
        }
    }

    public static boolean tryPurchase(ServerPlayer player) {
        if (!isGameplayEnabled(player)) {
            return false;
        }

        InventoryExpansionAccess access = access(player);
        int currentCount = access.salts_inventory_update$getExtraSlotCount();
        int cost = costForNextSlot(currentCount);
        if (cost == Integer.MAX_VALUE || player.experienceLevel < cost) {
            syncToClient(player);
            return false;
        }

        player.giveExperienceLevels(-cost);
        access.salts_inventory_update$setExtraSlotCount(currentCount + 1);
        syncToClient(player);
        player.inventoryMenu.broadcastFullState();
        return true;
    }

    public static void setTopologyEnabled(net.minecraft.world.entity.player.Player player, boolean enabled) {
        PlayerExtraInventory inventory = access(player).salts_inventory_update$getExtraInventory();
        inventory.topologyEnabled = enabled;
        if (!enabled) inventory.gameplayEnabled = false;
    }

    public static boolean isTopologyEnabled(net.minecraft.world.entity.player.Player player) {
        return player instanceof InventoryExpansionAccess access
            && access.salts_inventory_update$getExtraInventory().topologyEnabled;
    }

    public static void setGameplayEnabled(net.minecraft.world.entity.player.Player player, boolean enabled) {
        PlayerExtraInventory inventory = access(player).salts_inventory_update$getExtraInventory();
        inventory.gameplayEnabled = enabled;
        if (enabled) inventory.topologyEnabled = true;
    }

    public static boolean isGameplayEnabled(net.minecraft.world.entity.player.Player player) {
        return player instanceof InventoryExpansionAccess access
            && access.salts_inventory_update$getExtraInventory().gameplayEnabled;
    }
}
