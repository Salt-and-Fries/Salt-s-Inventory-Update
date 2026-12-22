package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A small powered network for the pack's wireless items and screens. */
public final class WirelessTerminalFixture {
    public static final String CRAFTING = "ae2:wireless_crafting_terminal";
    public static final String ENCODING = "ae2wtlib:wireless_pattern_encoding_terminal";
    public static final String ACCESS = "ae2wtlib:wireless_pattern_access_terminal";
    public static final String QUANTUM = "advanced_ae:wireless_quantum_crafter_terminal";
    public static final String EXTENDED = "extendedae:wireless_ex_pat";
    public static final String EXPANDED = "expandedae:wireless_exp_encoding_terminal";
    public static final List<String> ITEMS = List.of(CRAFTING, ENCODING, ACCESS, QUANTUM, EXTENDED, EXPANDED);
    public static final int STOCK = 17;
    private static final String RETURN = "item.ae2.wireless_crafting_terminal";

    private WirelessTerminalFixture() {}

    public static String menu(String item) {
        return switch (item) {
            case CRAFTING -> "ae2wtlib:wireless_crafting_terminal";
            case EXTENDED -> "extendedae:u_wireless_ex_pattern_access_terminal";
            default -> item;
        };
    }

    public static void prepare(MinecraftServer server, ServerPlayer player, BlockPos access,
                               String item, Function<String, Item> lookup) {
        var commands = server.getCommands();
        var source = server.createCommandSourceStack().withSuppressedOutput();
        int x = access.getX(), y = access.getY(), z = access.getZ();
        if (CRAFTING.equals(item)) {
            // The access point only connects on its back. Turn the drive's
            // nonconducting front out of line with the power source and radio.
            commands.performPrefixedCommand(source, "setblock " + x + " " + y + " " + z + " ae2:wireless_access_point[facing=north]");
            commands.performPrefixedCommand(source, "setblock " + x + " " + y + " " + (z + 1) + " ae2:drive[facing=east]");
            commands.performPrefixedCommand(source, "setblock " + x + " " + y + " " + (z + 2) + " ae2:creative_energy_cell");
            loadDrive(server, access, lookup.apply("ae2:item_storage_cell_1k"));
        }
        commands.performPrefixedCommand(source, "item replace entity @a weapon.mainhand with " + item
                + "[ae2:stored_energy=1000000.0d,ae2:wireless_link_target={dimension:\"minecraft:overworld\",pos:[I;"
                + x + "," + y + "," + z + "]}]");
        ItemStack terminal = player.getMainHandItem();
        if (!terminal.is(lookup.apply(item))) throw new IllegalStateException("Missing linked " + item);
        if (CRAFTING.equals(item)) {
            try {
                var upgrades = terminal.getItem().getClass().getMethod("getUpgrades", ItemStack.class)
                        .invoke(terminal.getItem(), terminal);
                var inventory = Class.forName("appeng.api.inventories.InternalInventory");
                var remaining = (ItemStack) inventory.getMethod("addItems", ItemStack.class)
                        .invoke(upgrades, new ItemStack(lookup.apply("ae2wtlib:magnet_card")));
                if (!remaining.isEmpty()) throw new IllegalStateException("Magnet upgrade was rejected");
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Couldn't install the wireless magnet upgrade", failure);
            }
        }
        player.inventoryMenu.broadcastFullState();
    }

    private static Object key() throws ReflectiveOperationException {
        return Class.forName("appeng.api.stacks.AEItemKey").getMethod("of", ItemStack.class)
                .invoke(null, new ItemStack(Items.IRON_INGOT));
    }

    private static void loadDrive(MinecraftServer server, BlockPos access, Item item) {
        // Populate a real cell before mounting it so the first network update
        // advertises its stock. All subsequent changes must come from clicks.
        var stack = new ItemStack(item);
        try {
            var cell = Class.forName("appeng.api.storage.StorageCells").getMethod("getCellInventory",
                    ItemStack.class, Class.forName("appeng.api.storage.cells.ISaveProvider")).invoke(null, stack, null);
            var mode = Class.forName("appeng.api.config.Actionable");
            var source = Class.forName("appeng.api.networking.security.IActionSource");
            var type = Class.forName("appeng.api.storage.cells.StorageCell");
            var insert = type.getMethod("insert", Class.forName("appeng.api.stacks.AEKey"), long.class, mode, source);
            if ((long) insert.invoke(cell, key(), (long) STOCK, mode.getField("MODULATE").get(null),
                    source.getMethod("empty").invoke(null)) != STOCK)
                throw new IllegalStateException("Could not stock the ME cell");
            type.getMethod("persist").invoke(cell);
            var drive = server.overworld().getBlockEntity(access.south());
            var inventory = drive.getClass().getMethod("getInternalInventory").invoke(drive);
            Class.forName("appeng.api.inventories.InternalInventory")
                    .getMethod("setItemDirect", int.class, ItemStack.class).invoke(inventory, 0, stack);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare AE2 drive", failure);
        }
    }

    public static boolean serverStock(MinecraftServer server, BlockPos access, int expected) {
        try {
            var drive = server.overworld().getBlockEntity(access.south());
            var storage = drive.getClass().getMethod("getCellInventory", int.class).invoke(drive, 0);
            var items = Class.forName("appeng.api.storage.MEStorage").getMethod("getAvailableStacks").invoke(storage);
            var count = items.getClass().getMethod("get", Class.forName("appeng.api.stacks.AEKey"));
            return (long) count.invoke(items, key()) == expected;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read AE2 drive contents", failure);
        }
    }

    public static Slot firstCell(List<?> slots) {
        return slots.stream().filter(s -> s.getClass().getName().equals("appeng.client.gui.me.common.RepoSlot"))
                .map(Slot.class::cast).findFirst().orElseThrow();
    }

    public static boolean transferState(Slot cell, ItemStack carried, boolean withdrawn) {
        try {
            long count = (long) cell.getClass().getMethod("getStoredAmount").invoke(cell);
            return withdrawn ? count == 0 && carried.is(Items.IRON_INGOT) && carried.getCount() == STOCK
                    : count == STOCK && cell.getItem().is(Items.IRON_INGOT) && carried.isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read terminal catalog", failure);
        }
    }

    public record Action(String label, String key, String screen, String mode) {
        public void press(Screen source, BiConsumer<Integer, Integer> click) {
            String label = Component.translatable(key).getString();
            var button = source.children().stream().filter(AbstractWidget.class::isInstance)
                    .map(AbstractWidget.class::cast).filter(w -> w.visible && w.active
                            && w.getMessage().getString().lines().findFirst().orElse("").equals(label))
                    .findFirst().orElseThrow(() -> new IllegalStateException("No wireless action " + label));
            click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
        }

        public boolean ready(Screen view, Object menu) {
            if (!view.getClass().getSimpleName().equals(screen)) return false;
            if (screen.equals("WirelessTerminalSettingsScreen")) {
                return view.children().stream().filter(w -> w.getClass().getSimpleName().equals("AECheckbox")).count() == 5;
            }
            if (screen.equals("ExpWETScreen")) {
                long modifiers = view.children().stream().filter(w -> w instanceof AbstractWidget widget
                        && widget.visible && widget.active && w.getClass().getSimpleName().equals("ModifyIconButton")).count();
                if (modifiers != ("PROCESSING".equals(mode) ? 6 : 0)) return false;
            }
            if (mode == null) return true;
            try {
                return ((Enum<?>) menu.getClass().getMethod("getMode").invoke(menu)).name().equals(mode);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing wireless encoding mode", failure);
            }
        }
    }

    public static List<Action> actions(String item) {
        return switch (item) {
            case CRAFTING -> List.of(
                    new Action("ae2-wt-settings", "gui.ae2wtlib.wireless_terminal_settings_title", "WirelessTerminalSettingsScreen", null),
                    new Action("ae2-wt-settings-return", RETURN, "WCTScreen", null),
                    new Action("ae2-wt-magnet", "gui.ae2wtlib.Magnet", "MagnetScreen", null),
                    new Action("ae2-wt-magnet-return", RETURN, "WCTScreen", null),
                    new Action("ae2-wt-trash", "gui.ae2wtlib.trash", "TrashScreen", null),
                    new Action("ae2-wt-trash-return", RETURN, "WCTScreen", null));
            case ENCODING -> List.of(
                    new Action("ae2-wt-processing", "gui.ae2.ProcessingPattern", "WETScreen", "PROCESSING"),
                    new Action("ae2-wt-smithing", "gui.ae2.SmithingTablePattern", "WETScreen", "SMITHING_TABLE"),
                    new Action("ae2-wt-stonecutting", "gui.ae2.StonecuttingPattern", "WETScreen", "STONECUTTING"),
                    new Action("ae2-wt-crafting", "gui.ae2.CraftingPattern", "WETScreen", "CRAFTING"));
            case EXPANDED -> List.of(
                    new Action("ae2-expanded-processing", "gui.ae2.ProcessingPattern", "ExpWETScreen", "PROCESSING"),
                    new Action("ae2-expanded-crafting", "gui.ae2.CraftingPattern", "ExpWETScreen", "CRAFTING"));
            default -> List.of();
        };
    }
}
