package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/** A small powered network for the pack's wireless items and screens. */
public final class WirelessTerminalFixture {
    public static final String CRAFTING = "ae2:wireless_crafting_terminal";
    public static final String ENCODING = "ae2wtlib:wireless_pattern_encoding_terminal";
    public static final String ACCESS = "ae2wtlib:wireless_pattern_access_terminal";
    public static final String QUANTUM = "advanced_ae:wireless_quantum_crafter_terminal";
    public static final String EXTENDED = "extendedae:wireless_ex_pat";
    public static final String EXPANDED = "expandedae:wireless_exp_encoding_terminal";
    public static final String OMNI = "ae2omnicells:portable_omni_cell_1k";
    public static final String OMNI_LARGE = "ae2omnicells:portable_omni_cell_256k";
    private static final String LEGACY_EXTENDED = "expatternprovider:wireless_ex_pat";
    private static final String LEGACY_CRAFTING = "expatternprovider:wireless_ex_ct";
    private static final String LEGACY_PART = "expatternprovider:ex_crafting_terminal";
    public static final int STOCK = 17;
    private static final String RETURN = "item.ae2.wireless_crafting_terminal";

    private WirelessTerminalFixture() {}

    public static boolean portableOnly(String version) {
        return version.equals("26.2") || version.equals("26.3");
    }

    public static boolean hasCraftingTree(String version) {
        return version.equals("1.20.1") || version.equals("1.21.1");
    }

    public static List<String> items(String version, boolean fabric) {
        String universal = UniversalTerminalFixture.ITEM;
        if (fabric) return List.of(CRAFTING, ENCODING, ACCESS, EXTENDED, universal);
        return switch (version) {
            case "1.20.1" -> List.of(CRAFTING, ENCODING, ACCESS, QUANTUM, LEGACY_EXTENDED, LEGACY_CRAFTING, universal, AeCardFixture.ITEM, OMNI, OMNI_LARGE);
            case "1.21.1" -> List.of(CRAFTING, ENCODING, ACCESS, QUANTUM, EXTENDED, EXPANDED, universal, AeCardFixture.ITEM, OMNI, OMNI_LARGE);
            case "26.1.2" -> List.of(CRAFTING, ENCODING, ACCESS, QUANTUM, EXTENDED, universal, AeCardFixture.ITEM, OMNI, OMNI_LARGE);
            default -> List.of(CRAFTING, ENCODING, ACCESS, universal, OMNI, OMNI_LARGE);
        };
    }

    public static String menu(String item, String version) {
        if (AeFluxFixture.PORTABLE.equals(item))
            return version.equals("1.20.1") ? "ae2:portable_fe_cell" : "appflux:portable_fe_cell";
        if (AeCardFixture.ITEM.equals(item)) return "ae2:wirelessterm";
        if (OMNI.equals(item) || OMNI_LARGE.equals(item)) return "ae2:portable_universal_cell";
        if (UniversalTerminalFixture.ITEM.equals(item)) item = CRAFTING;
        if (version.equals("1.20.1") && !item.startsWith("advanced_ae:")) {
            return "ae2:" + (item.equals(LEGACY_EXTENDED) || item.equals(EXTENDED) ? "u_wireless_ex_pattern_access_terminal"
                    : item.substring(item.indexOf(':') + 1));
        }
        return switch (item) {
            case CRAFTING -> "ae2wtlib:wireless_crafting_terminal";
            case EXTENDED -> "extendedae:u_wireless_ex_pattern_access_terminal";
            default -> item;
        };
    }

    public static void prepare(MinecraftServer server, ServerPlayer player, BlockPos access,
                               String item, String label, String version, boolean integrated, Function<String, Item> lookup) {
        prepare(server, player, access, item, label, version, integrated, true, lookup);
    }

    static void prepare(MinecraftServer server, ServerPlayer player, BlockPos access,
                        String item, String label, String version, boolean integrated, boolean magnet, Function<String, Item> lookup) {
        if (AeKeyFixture.ARCANE_WT.equals(item)) {
            ScanFixture.seed(player, lookup.apply(ScanFixture.TOOL));
            AeArcaneRail.prepare(player);
            createGrid(server, access, lookup, Items.CLAY_BALL);
        } else if (CRAFTING.equals(item)) createGrid(server, access, lookup);
        else if (AeRequesterFixture.WIRELESS.equals(item)) access = AeRequesterFixture.radio(server, access);
        // Use the public linking and charging APIs. These work with both the
        // Forge release's tags and the newer AE2 data components.
        var terminal = new ItemStack(lookup.apply(item));
        try {
            if (OMNI.equals(item) || OMNI_LARGE.equals(item)) {
                stockCell(terminal, key());
                if (OMNI_LARGE.equals(item)) player.getInventory().setItem(9, new ItemStack(Items.WATER_BUCKET));
            } else if (AeKeyFixture.portable(item)) {
                stockCell(terminal, AeKeyFixture.key(item));
                if (item.equals(AeKeyFixture.SOURCE) || item.equals(AeKeyFixture.CHEMICAL) || item.equals(AeKeyFixture.GAS))
                    player.getInventory().setItem(9, new ItemStack(lookup.apply(AeKeyFixture.Carrier.forKey(item, version).item)));
            } else {
                if (UniversalTerminalFixture.ITEM.equals(item))
                    UniversalTerminalFixture.install(terminal, integrated && version.equals("26.1.2"));
                if (AeCardFixture.ITEM.equals(item)) {
                    AeCardFixture.install(terminal, label, version, lookup);
                    if (!label.equals(AeCardFixture.PICKER) && !version.equals("1.20.1")) {
                        for (int i = 9; i < 12; i++)
                            player.getInventory().setItem(i, new ItemStack(lookup.apply(AeCardFixture.CAPACITY)));
                    }
                }
                link(server, access, terminal);
            }
            charge(terminal);
            if (magnet && CRAFTING.equals(item)) {
                var upgrades = terminal.getItem().getClass().getMethod("getUpgrades", ItemStack.class)
                        .invoke(terminal.getItem(), terminal);
                var inventory = Class.forName("appeng.api.inventories.InternalInventory");
                var remaining = (ItemStack) inventory.getMethod("addItems", ItemStack.class)
                        .invoke(upgrades, new ItemStack(lookup.apply("ae2wtlib:magnet_card")));
                if (!remaining.isEmpty()) throw new IllegalStateException("Magnet upgrade was rejected");
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare wireless terminal " + item, failure);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, terminal);
        player.inventoryMenu.broadcastFullState();
    }

    static void link(MinecraftServer server, BlockPos access, ItemStack terminal) throws ReflectiveOperationException {
        var registry = Class.forName("appeng.api.features.GridLinkables");
        var handler = registry.getMethod("get", ItemLike.class).invoke(null, terminal.getItem());
        var link = Class.forName("appeng.api.features.IGridLinkableHandler");
        if (handler == null || !(boolean) link.getMethod("canLink", ItemStack.class).invoke(handler, terminal))
            throw new IllegalStateException("Cannot link " + terminal.getItem());
        link.getMethod("link", ItemStack.class, GlobalPos.class)
                .invoke(handler, terminal, GlobalPos.of(server.overworld().dimension(), access));
    }

    static void charge(ItemStack terminal) throws ReflectiveOperationException {
        var mode = Class.forName("appeng.api.config.Actionable");
        var power = Class.forName("appeng.api.implementations.items.IAEItemPowerStorage");
        power.getMethod("injectAEPower", ItemStack.class, double.class, mode)
                .invoke(terminal.getItem(), terminal, 1_000_000d, mode.getField("MODULATE").get(null));
    }

    public static boolean startsGrid(String item) {
        return CRAFTING.equals(item) || AeKeyFixture.ARCANE_WT.equals(item) || AeRequesterFixture.WIRELESS.equals(item);
    }

    static void createGrid(MinecraftServer server, BlockPos access, Function<String, Item> lookup) {
        createGrid(server, access, lookup, Items.IRON_INGOT);
    }

    private static void createGrid(MinecraftServer server, BlockPos access, Function<String, Item> lookup, Item contents) {
        var commands = server.getCommands();
        var source = server.createCommandSourceStack().withSuppressedOutput();
        int x = access.getX(), y = access.getY(), z = access.getZ();
        // The access point only connects on its back. Turn the drive's
        // nonconducting front out of line with the power source and radio.
        commands.performPrefixedCommand(source, "setblock " + x + " " + y + " " + z + " ae2:wireless_access_point[facing=north]");
        commands.performPrefixedCommand(source, "setblock " + x + " " + y + " " + (z + 1) + " ae2:drive[facing=east]");
        commands.performPrefixedCommand(source, "setblock " + x + " " + y + " " + (z + 2) + " ae2:creative_energy_cell");
        loadDrive(server, access, lookup.apply("ae2:item_storage_cell_1k"), contents);
    }

    static Object key() throws ReflectiveOperationException {
        return key(Items.IRON_INGOT);
    }

    private static Object key(Item item) throws ReflectiveOperationException {
        return Class.forName("appeng.api.stacks.AEItemKey").getMethod("of", ItemStack.class)
                .invoke(null, new ItemStack(item));
    }

    static Object storage(ItemStack stack) throws ReflectiveOperationException {
        return Class.forName("appeng.api.storage.StorageCells").getMethod("getCellInventory",
                ItemStack.class, Class.forName("appeng.api.storage.cells.ISaveProvider")).invoke(null, stack, null);
    }

    static void stockCell(ItemStack stack, Object resource) throws ReflectiveOperationException {
        var cell = storage(stack);
        var mode = Class.forName("appeng.api.config.Actionable");
        var source = Class.forName("appeng.api.networking.security.IActionSource");
        var type = Class.forName("appeng.api.storage.cells.StorageCell");
        var insert = type.getMethod("insert", Class.forName("appeng.api.stacks.AEKey"), long.class, mode, source);
        if ((long) insert.invoke(cell, resource, (long) STOCK, mode.getField("MODULATE").get(null),
                source.getMethod("empty").invoke(null)) != STOCK)
            throw new IllegalStateException("Could not stock the ME cell");
        type.getMethod("persist").invoke(cell);
    }

    static void loadDrive(MinecraftServer server, BlockPos access, Item item, Item contents) {
        // Populate a real cell before mounting it so the first network update
        // advertises its stock. All subsequent changes must come from clicks.
        var stack = new ItemStack(item);
        try {
            stockCell(stack, key(contents));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot populate the ME cell", failure);
        }
        setDriveCell(server, access, stack);
    }

    static void setDriveCell(MinecraftServer server, BlockPos access, ItemStack stack) {
        try {
            var drive = server.overworld().getBlockEntity(access.south());
            var inventory = drive.getClass().getMethod("getInternalInventory").invoke(drive);
            Class.forName("appeng.api.inventories.InternalInventory")
                    .getMethod("setItemDirect", int.class, ItemStack.class).invoke(inventory, 0, stack);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare AE2 drive", failure);
        }
    }

    public static boolean serverStock(MinecraftServer server, BlockPos access, int expected) {
        return serverStock(server, access, Items.IRON_INGOT, expected);
    }

    public static boolean serverStock(MinecraftServer server, BlockPos access, Item item, int expected) {
        try {
            var drive = server.overworld().getBlockEntity(access.south());
            return hasStock(drive.getClass().getMethod("getCellInventory", int.class).invoke(drive, 0), key(item), expected);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read AE2 drive contents", failure);
        }
    }

    public static boolean portableStock(ItemStack stack, int expected) {
        try {
            return !stack.isEmpty() && hasStock(storage(stack), key(), expected);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read handheld cell contents", failure);
        }
    }

    static boolean hasStock(Object inventory, Object resource, int expected) throws ReflectiveOperationException {
        var items = Class.forName("appeng.api.storage.MEStorage").getMethod("getAvailableStacks").invoke(inventory);
        var count = items.getClass().getMethod("get", Class.forName("appeng.api.stacks.AEKey"));
        return (long) count.invoke(items, resource) == expected;
    }

    public static Slot firstCell(List<?> slots) {
        return slots.stream().filter(s -> s.getClass().getName().equals("appeng.client.gui.me.common.RepoSlot"))
                .map(Slot.class::cast).findFirst().orElseThrow();
    }

    /** Right-click to drain a water bucket, then left-click water to refill that same bucket. */
    public enum OmniFluid {
        DEPOSIT("ae2-omni-drain", Items.BUCKET), WITHDRAW("ae2-omni-fill", Items.WATER_BUCKET);

        public final String label;
        private final Item result;

        OmniFluid(String label, Item result) {
            this.label = label;
            this.result = result;
        }

        private static Object water() throws ReflectiveOperationException {
            return Class.forName("appeng.api.stacks.AEFluidKey").getMethod("of", net.minecraft.world.level.material.Fluid.class)
                    .invoke(null, net.minecraft.world.level.material.Fluids.WATER);
        }

        private static Slot waterCell(List<?> slots) {
            try {
                Object water = water();
                for (Object slot : slots) {
                    if (!slot.getClass().getName().equals("appeng.client.gui.me.common.RepoSlot")) continue;
                    var entry = slot.getClass().getMethod("getEntry").invoke(slot);
                    if (entry != null && water.equals(entry.getClass().getMethod("getWhat").invoke(entry))
                            && (long) slot.getClass().getMethod("getStoredAmount").invoke(slot) > 0)
                        return (Slot) slot;
                }
                return null;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect stored water", failure);
            }
        }

        public Slot target(List<?> slots) {
            return this == DEPOSIT ? firstCell(slots) : java.util.Objects.requireNonNull(waterCell(slots), "No stored water");
        }

        public boolean applied(List<?> slots, ItemStack held) {
            return held.is(result) && held.getCount() == 1 && (waterCell(slots) != null) == (this == DEPOSIT);
        }

        public boolean stored(ServerPlayer player, ItemStack held) {
            try {
                Object fluid = water();
                int amount = this == DEPOSIT ? fluid.getClass().getField("AMOUNT_BUCKET").getInt(null) : 0;
                Object inventory = storage(player.getMainHandItem());
                return held.is(result) && held.getCount() == 1 && player.getInventory().getItem(9).isEmpty()
                        && hasStock(inventory, key(), STOCK) && hasStock(inventory, fluid, amount);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect portable cell inventory", failure);
            }
        }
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
        public boolean expandedProcessing(boolean forge15) {
            return "PROCESSING".equals(mode) && (screen.equals("ExpWETScreen") || forge15 && screen.equals("WETScreen"));
        }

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
            return mode == null || selected(menu);
        }

        public boolean extendedCrafting() {
            return screen.equals("GuiExCraftingTerminal") || screen.equals("GuiWirelessExCT");
        }

        public boolean selected(Object menu) {
            try {
                String getter = extendedCrafting() ? "getCurrentMode" : "getMode";
                return ((Enum<?>) menu.getClass().getMethod(getter).invoke(menu)).name().equals(mode);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing terminal mode at " + label, failure);
            }
        }
    }

    /** The same non-empty processing pattern and buttons on native and hosted screens. */
    public enum PatternAmount {
        DOUBLE("ae2-expanded-double", "mult", 2),
        HALVE("ae2-expanded-halve", "div", 1);

        public final String label;
        private final String key;
        private final int factor;

        PatternAmount(String label, String operation, int factor) {
            this.label = label;
            this.key = "gui.expandedae.buttons.pattern." + operation;
            this.factor = factor;
        }

        public void press(Screen view, BiConsumer<Integer, Integer> click) {
            String tooltip = Component.translatable(view.getClass().getSimpleName().equals("WETScreen")
                    ? key.replace("gui.expandedae.", "gui.") : key, 2).getString();
            for (var child : view.children()) {
                if (!(child instanceof AbstractWidget button) || !button.visible || !button.active
                        || !button.getClass().getSimpleName().equals("ModifyIconButton")) continue;
                try {
                    var lines = (List<?>) button.getClass().getMethod("getTooltipMessage").invoke(button);
                    if (!((Component) lines.get(0)).getString().lines().findFirst().orElse("").equals(tooltip)) continue;
                    click.accept(button.getX() + 4, button.getY() + 4);
                    return;
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot identify Expanded AE quantity buttons", failure);
                }
            }
            throw new IllegalStateException("No Expanded AE quantity button " + tooltip);
        }

        public static void seed(Object serverMenu) {
            pattern(serverMenu, 1, true);
        }

        public static boolean initial(Object menu) {
            return pattern(menu, 1, false);
        }

        public boolean matches(Object menu) {
            return pattern(menu, factor, false);
        }

        private static boolean pattern(Object menu, int factor, boolean prepare) {
            try {
                var stack = Class.forName("appeng.api.stacks.GenericStack");
                var inventory = Class.forName("appeng.util.ConfigInventory");
                for (boolean input : List.of(true, false)) {
                    Object contents;
                    if (menu.getClass().getSimpleName().equals("WETMenu")) {
                        // AE2 15 has no public accessors for these ConfigInventory instances.
                        var field = Class.forName("appeng.menu.me.items.PatternEncodingTermMenu")
                                .getDeclaredField(input ? "encodedInputsInv" : "encodedOutputsInv");
                        field.setAccessible(true);
                        contents = field.get(menu);
                    } else {
                        var accessor = input ? "getEncodedInputsInv" : "getEncodedOutputsInv";
                        contents = menu.getClass().getMethod(accessor).invoke(menu);
                    }
                    var item = input ? new ItemStack(Items.RAW_IRON, 3 * factor) : new ItemStack(Items.IRON_INGOT, 2 * factor);
                    var expected = stack.getMethod("fromItemStack", ItemStack.class).invoke(null, item);
                    if (prepare) inventory.getMethod("setStack", int.class, stack).invoke(contents, 0, expected);
                    else if (!expected.equals(inventory.getMethod("getStack", int.class).invoke(contents, 0))) return false;
                }
                return true;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect Expanded AE processing inventory", failure);
            }
        }
    }

    public static List<Action> actions(String item, boolean fabric) {
        return switch (item) {
            case LEGACY_PART, LEGACY_CRAFTING -> {
                boolean part = item.equals(LEGACY_PART);
                String prefix = part ? "ae2-part-exct-" : "ae2-wireless-exct-";
                String target = part ? "GuiExCraftingTerminal" : "GuiWirelessExCT";
                yield List.of("stonecutter", "smithing", "anvil", "crafting").stream().map(mode ->
                        new Action(prefix + mode, "gui.expatternprovider.mode." + mode, target,
                                mode.toUpperCase(java.util.Locale.ROOT))).toList();
            }
            case CRAFTING -> {
                var buttons = new java.util.ArrayList<Action>();
                // WTLib 15.2.1 retains the toolbar. The settings screen arrived later.
                if (!fabric) {
                    buttons.add(new Action("ae2-wt-settings", "gui.ae2wtlib.wireless_terminal_settings_title", "WirelessTerminalSettingsScreen", null));
                    buttons.add(new Action("ae2-wt-settings-return", RETURN, "WCTScreen", null));
                }
                buttons.addAll(List.of(
                    new Action("ae2-wt-magnet", "gui.ae2wtlib.Magnet", "MagnetScreen", null),
                    new Action("ae2-wt-magnet-return", RETURN, "WCTScreen", null),
                    new Action("ae2-wt-trash", "gui.ae2wtlib.trash", "TrashScreen", null),
                    new Action("ae2-wt-trash-return", RETURN, "WCTScreen", null)));
                yield buttons;
            }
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
