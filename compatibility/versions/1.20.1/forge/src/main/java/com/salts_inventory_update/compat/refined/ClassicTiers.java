package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.blockentity.grid.WirelessGrid;
import com.refinedmods.refinedstorage.container.BaseContainerMenu;
import com.refinedmods.refinedstorage.container.GridContainerMenu;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.refined.ClassicPackets.Packet;
import com.ultramega.cabletiers.container.TieredContainerMenu;
import com.ultramega.cabletiers.container.slot.TieredFilterSlot;
import com.ultramega.cabletiers.network.TieredSetFilterSlotMessage;
import com.ultramega.rsinsertexportupgrade.container.UpgradeContainerMenu;
import com.ultramega.rsinsertexportupgrade.container.UpgradePlayerSlot;
import com.ultramega.rsinsertexportupgrade.network.LockSlotUpdateMessage;
import com.ultramega.rsinsertexportupgrade.network.OpenUpgradeUpdateMessage;
import com.ultramega.rsinsertexportupgrade.network.UpgradeUpdateMessage;
import com.ultramega.rsinsertexportupgrade.registry.ModItems;
import com.ultramega.rsinsertexportupgrade.util.IGridUpgrade;
import com.ultramega.universalgrid.apiiml.network.grid.WirelessUniversalGridRemoveTagMessage;
import com.ultramega.universalgrid.apiiml.network.grid.WirelessUniversalGridSettingsUpdateMessage;
import com.ultramega.universalgrid.item.WirelessUniversalGrid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

/** Forge 1.20.1 add-ons use their own channels. Link each publisher's packet
 * classes only when that publisher is present, with stable IDs across loadouts. */
public final class ClassicTiers {
    private ClassicTiers() {}

    static List<String> menus(List<String> base) {
        var menus = new ArrayList<String>();
        for (var key : base) menus.add("refinedstorage:" + key);
        menus.add("creativewirelesstransmitter:creative_wireless_transmitter");
        for (var tier : List.of("elite", "ultra", "mega"))
            for (var name : List.of("importer", "exporter", "constructor", "destructor",
                    "interface", "disk_manipulator", "requester"))
                menus.add("cabletiers:" + tier + "_" + name);
        for (var name : List.of("advanced_importer", "advanced_exporter", "iron_crafter",
                "gold_crafter", "diamond_crafter", "netherite_crafter"))
            menus.add("extrastorage:" + name);
        for (int size : List.of(256, 1024, 4096, 16384)) {
            menus.add("extrastorage:block_" + size + "k");
            menus.add("extrastorage:block_" + (size * 64) + "k_fluid");
        }
        for (var size : List.of("256k", "1024k", "4096k", "16384k", "65536k", "262144k", "1048576k", "infinite"))
            menus.add("extradisks:" + size + "_storage_block");
        for (var size : List.of("16384k", "65536k", "262144k", "1048576k", "infinite"))
            menus.add("extradisks:" + size + "_fluid_storage_block");
        menus.add("rsinsertexportupgrade:insert_upgrade");
        menus.add("rsinsertexportupgrade:export_upgrade");
        return List.copyOf(menus);
    }

    public static ItemStack upgradeSource(BaseContainerMenu menu) {
        return DesktopEnvironment.isModLoaded("rsinsertexportupgrade") ? Upgrades.source(menu) : ItemStack.EMPTY;
    }

    static void addActions(Map<Integer, Packet<?>> actions) {
        if (DesktopEnvironment.isModLoaded("cabletiers")) Cables.register(actions);
        if (DesktopEnvironment.isModLoaded("universalgrid")) Universal.register(actions);
        if (DesktopEnvironment.isModLoaded("rsinsertexportupgrade")) Upgrades.register(actions);
    }

    private static final class Cables {
        static void register(Map<Integer, Packet<?>> actions) {
            actions.put(64, new Packet<>(TieredContainerMenu.class, TieredSetFilterSlotMessage.class,
                    TieredSetFilterSlotMessage::encode, TieredSetFilterSlotMessage::decode,
                    TieredSetFilterSlotMessage::handle, Cables::filter));
        }

        private static boolean filter(BaseContainerMenu menu, FriendlyByteBuf data) {
            int multiplier = data.readInt();
            int index = data.readInt();
            return menu instanceof TieredContainerMenu<?, ?> tiers && tiers.getTier().getSlotsMultiplier() == multiplier
                    && index >= 0 && index < menu.slots.size() && menu.getSlot(index) instanceof TieredFilterSlot;
        }
    }

    private static final class Universal {
        static void register(Map<Integer, Packet<?>> actions) {
            actions.put(65, new Packet<>(GridContainerMenu.class, WirelessUniversalGridSettingsUpdateMessage.class,
                    WirelessUniversalGridSettingsUpdateMessage::encode, WirelessUniversalGridSettingsUpdateMessage::decode,
                    WirelessUniversalGridSettingsUpdateMessage::handle, (menu, data) -> {
                        int mode = data.readInt();
                        return owns(menu) && mode >= 0 && mode <= 2;
                    }));
            actions.put(66, new Packet<>(GridContainerMenu.class, WirelessUniversalGridRemoveTagMessage.class,
                    WirelessUniversalGridRemoveTagMessage::encode, WirelessUniversalGridRemoveTagMessage::decode,
                    WirelessUniversalGridRemoveTagMessage::handle, (menu, data) -> owns(menu)));
        }

        private static boolean owns(BaseContainerMenu menu) {
            if (!(menu instanceof GridContainerMenu grid) || !(grid.getGrid() instanceof WirelessUniversalGrid owner))
                return false;
            int index = grid.getDisabledSlotNumber();
            return index < 0 || grid.getPlayer().getInventory().getItem(index) == owner.getStack();
        }
    }

    private static final class Upgrades {
        static void register(Map<Integer, Packet<?>> actions) {
            actions.put(67, new Packet<>(GridContainerMenu.class, OpenUpgradeUpdateMessage.class,
                    OpenUpgradeUpdateMessage::encode, OpenUpgradeUpdateMessage::decode, OpenUpgradeUpdateMessage::handle,
                    Upgrades::open));
            actions.put(68, new Packet<>(UpgradeContainerMenu.class, LockSlotUpdateMessage.class,
                    LockSlotUpdateMessage::encode, LockSlotUpdateMessage::decode, LockSlotUpdateMessage::handle,
                    (menu, data) -> {
                        int id = data.readInt();
                        return id >= 0 && id < menu.slots.size() && menu.getSlot(id) instanceof UpgradePlayerSlot;
                    }));
            actions.put(69, new Packet<>(UpgradeContainerMenu.class, UpgradeUpdateMessage.class,
                    UpgradeUpdateMessage::encode, UpgradeUpdateMessage::decode, UpgradeUpdateMessage::handle,
                    Upgrades::edit));
        }

        static ItemStack source(BaseContainerMenu menu) {
            // The installed editor owns the grid, the standalone one owns the upgrade itself.
            return menu instanceof UpgradeContainerMenu editor ? editor.getGridItem() : ItemStack.EMPTY;
        }

        private static boolean matches(ItemStack stack, int type) {
            return type == 0 ? stack.is(ModItems.INSERT_UPGRADE.get())
                    : type == 1 && stack.is(ModItems.EXPORT_UPGRADE.get());
        }

        private static boolean open(BaseContainerMenu menu, FriendlyByteBuf data) {
            if (!(menu instanceof GridContainerMenu grid && grid.getGrid() instanceof WirelessGrid wireless
                    && wireless instanceof IGridUpgrade owner)) return false;
            int type = data.readInt();
            int index = data.readInt();
            var slots = owner.rsInsertExportUpgrade$getUpgrade();
            return index >= 0 && index < slots.getSlots() && matches(slots.getStackInSlot(index), type);
        }

        private static boolean edit(BaseContainerMenu menu, FriendlyByteBuf data) {
            int type = data.readInt();
            return menu instanceof UpgradeContainerMenu editor && matches(editor.getUpgradeItem(), type)
                    && selections(data.readInt(), data.readInt(), data.readVarIntArray(36), type)
                    && data.readInt() == editor.selectedSideButton;
        }
    }

    static boolean selections(int compare, int mode, int[] selected, int type) {
        if (type < 0 || type > 1 || compare < 0 || compare > 1 || mode < 0 || mode > 1 || selected.length != 36)
            return false;
        int limit = type == 0 ? 1 : 18;
        for (int value : selected) if (value < 0 || value > limit) return false;
        return true;
    }
}
