package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The basic wireless terminal has two sockets. Exercise the third upgrade
 * on a separately linked terminal without altering the crafting terminal. */
public final class AeCardFixture {
    public static final String ITEM = "ae2:wireless_terminal";
    public static final String CAPACITY = "ae2:capacity_card";
    public static final String PICKER = "ae2-block-picker-terminal";
    private AeCardFixture() {}

    public static boolean hasPicker(String version, boolean fabric) {
        return !fabric && (version.equals("1.21.1") || version.equals("26.1.2"));
    }

    public static void install(ItemStack stack, String name, String version, Function<String, Item> lookup)
            throws ReflectiveOperationException {
        var upgrades = stack.getItem().getClass().getMethod("getUpgrades", ItemStack.class).invoke(stack.getItem(), stack);
        var insert = Class.forName("appeng.api.inventories.InternalInventory").getMethod("addItems", ItemStack.class);
        var items = name.equals(PICKER) ? List.of("ae2importexportcard:block_picker_card")
                : version.equals("1.20.1") ? List.of("ae2insertexportcard:insert_card", "ae2insertexportcard:export_card")
                : List.of("ae2importexportcard:import_card", "ae2importexportcard:export_card");
        for (String id : items) {
            var remaining = (ItemStack) insert.invoke(upgrades, new ItemStack(lookup.apply(id)));
            if (!remaining.isEmpty()) throw new IllegalStateException("Terminal rejected " + id);
        }
    }

    public enum Step {
        IMPORT("import", "UpgradeScreen", 0),
        IMPORT_BACK("import-back", "MEStorageScreen", -1),
        EXPORT("export", "UpgradeScreen", 1),
        EXPORT_BACK("export-back", "MEStorageScreen", -1),
        REOPEN("export-reopen", "UpgradeScreen", 1),
        RETURN("export-return", "MEStorageScreen", -1),
        PICK_AMOUNT("picker", "BlockPickerAmountScreen", 0),
        PICKER_BACK("picker-back", "MEStorageScreen", -1);

        public final String label;
        private final String screen;
        private final int index;

        Step(String action, String screen, int index) {
            this.label = "ae2-card-" + action;
            this.screen = screen;
            this.index = index;
        }

        public boolean ready(Screen view) {
            return view.getClass().getSimpleName().equals(screen);
        }

        public void press(Screen source, BiConsumer<Integer, Integer> click) {
            String target = index < 0 ? "TabButton" : "UpgradeItemButton";
            var buttons = source.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                    .filter(w -> w.visible && w.active && w.getClass().getSimpleName().equals(target)).toList();
            int expected = index < 0 || this == PICK_AMOUNT ? 1 : 2;
            if (buttons.size() != expected)
                throw new IllegalStateException("Expected " + expected + " " + target + " buttons for " + label + ", saw " + buttons.size());
            var button = buttons.get(Math.max(0, index));
            click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
        }
    }

    public static List<Step> steps(String label, boolean legacy) {
        if (label.equals(PICKER)) return List.of(Step.PICK_AMOUNT, Step.PICKER_BACK);
        return legacy ? List.of(Step.IMPORT, Step.IMPORT_BACK, Step.EXPORT, Step.EXPORT_BACK)
                : List.of(Step.IMPORT, Step.IMPORT_BACK, Step.EXPORT, Step.EXPORT_BACK, Step.REOPEN, Step.RETURN);
    }

    /** Preparatory clicks before testing the final filter and the next transition.
     * Leave one tick between releases so each one takes the normal input path. */
    public enum Cycle {
        BASE(1, 0, 18, 0), EXPANDED(2, 1, 45, 3);
        public final int slot, initial, limit, rows;
        Cycle(int slot, int initial, int limit, int rows) {
            this.slot = slot;
            this.initial = initial;
            this.limit = limit;
            this.rows = rows;
        }

        public int x(boolean legacy) { return Edit.SECOND.x(legacy) + (slot - 1) * 18; }
        public int y(boolean legacy) { return Edit.SECOND.y(legacy) + rows * 18; }

        public boolean at(Screen screen, int number) {
            try {
                return ((int[]) Edit.get(screen, "selectedInventorySlots"))[slot] == number;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing displayed selection", failure);
            }
        }
    }

    /** Add 48 real Curios positions beside AdvancedAE's ordinary one. This leaves
     * a one-column last page whose back arrow extends past the item wells. */
    public static final class Accessories {
        public enum Action {
            NEXT("next"), SELECT("select"), CLEAR("clear"), BACK("back"), RETURN("return");
            public final String label;
            Action(String key) { label = "ae2-card-export-page-" + key; }
        }

        private CurioGear gear;
        private String last;

        public void identify(Screen view) {
            try {
                Object slot = slots(panel(view)).get(0);
                gear = new CurioGear((String) slot.getClass().getMethod("identifier").invoke(slot), 0);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot identify the visible accessory group", error);
            }
        }

        public void resize(net.minecraft.server.level.ServerPlayer player, String version, boolean expanded) {
            gear.extraSlots(player, version, expanded ? 48 : 0);
        }

        private static Object panel(Screen view) throws ReflectiveOperationException {
            return Edit.get(view, "curiosPanel");
        }

        private static List<?> slots(Object panel) throws ReflectiveOperationException {
            return (List<?>) Edit.get(panel, "slots");
        }

        public boolean sized(Screen view, boolean expanded) {
            try {
                Object panel = panel(view);
                return (boolean) Edit.get(panel, "open") && (int) Edit.get(panel, "page") == 0
                        && slots(panel).size() == (expanded ? 49 : 1)
                        && (int) Edit.get(panel, "visibleSlots") == (expanded ? 48 : 1)
                        && (int) Edit.get(panel, "slotTop") == (expanded ? 14 : 0);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect Curios paging", error);
            }
        }

        public record Click(int x, int y, int button) {}

        public Click point(Screen view, Action action) {
            try {
                Object panel = panel(view);
                int x = (int) Edit.get(panel, "x"), y = (int) Edit.get(panel, "y");
                int right = x + (int) Edit.get(panel, "panelWidth");
                return switch (action) {
                    case NEXT, RETURN -> new Click(right - 6, y + 7, 0);
                    case BACK -> new Click(right - 22, y + 7, 0);
                    case SELECT, CLEAR -> {
                        Object slot = slots(panel).get(48);
                        last = (String) slot.getClass().getMethod("key").invoke(slot);
                        yield new Click(x + 10, y + 24, action == Action.SELECT ? 0 : 1);
                    }
                };
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot position the Curios click", error);
            }
        }

        public boolean visible(Screen view, Action action) {
            if (action == Action.BACK) return sized(view, true);
            try {
                Object panel = panel(view);
                return (int) Edit.get(panel, "page") == 1 && (int) Edit.get(panel, "visibleSlots") == 1
                        && selected((java.util.Map<?, ?>) Edit.get(panel, "selected"), action);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect the last accessory page", error);
            }
        }

        public boolean stored(AbstractContainerMenu menu, Action action) {
            try {
                var host = menu.getClass().getMethod("getUpgradeHost").invoke(menu);
                return menu.getCarried().isEmpty() && selected((java.util.Map<?, ?>)
                        host.getClass().getMethod("getSelectedCurioSlots").invoke(host), action);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect the installed accessory selection", error);
            }
        }

        private boolean selected(java.util.Map<?, ?> choices, Action action) {
            return action == Action.SELECT ? choices.equals(java.util.Map.of(last, 1)) : choices.isEmpty();
        }
    }

    /** Grow three rows, keep the second hotbar slot on filter one and
     * choose filter 45 on the third. Shrinking clears only the third. */
    public enum Capacity {
        FIRST("one", 1, 9), SECOND("two", 2, 10), THIRD("three", 3, 11),
        SELECT("select", 3, -1), LAST("last", 3, -1), REMOVE("shrink", 2, -1);

        public final String label;
        public final int count, playerSlot;

        Capacity(String suffix, int count, int playerSlot) {
            this.label = "ae2-card-export-" + suffix;
            this.count = count;
            this.playerSlot = playerSlot;
        }

        public static int installedSlot(AbstractContainerMenu menu, Item card) {
            return menu.slots.stream().filter(slot -> slot.getItem().is(card)
                    && !(slot.container instanceof net.minecraft.world.entity.player.Inventory))
                    .mapToInt(slot -> slot.index).max().orElseThrow();
        }

        public boolean ready(Screen view, AbstractContainerMenu menu) {
            try {
                return (int) Edit.get(view, "displayedCapacityCardCount") == count && rows(menu);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read the displayed filter capacity", failure);
            }
        }

        public boolean visible(Screen view, AbstractContainerMenu menu) {
            try {
                return ready(view, menu) && selected((int[]) Edit.get(view, "selectedInventorySlots"));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read the displayed card selection", failure);
            }
        }

        public boolean stored(AbstractContainerMenu menu, net.minecraft.world.entity.player.Player player, Item card) {
            return inspect(menu, player, card).selected();
        }

        public record Inspection(boolean selected, String selection) {}

        public Inspection inspect(AbstractContainerMenu menu, net.minecraft.world.entity.player.Player player, Item card) {
            try {
                var host = menu.getClass().getMethod("getUpgradeHost").invoke(menu);
                int active = (int) host.getClass().getMethod("getActiveFilterSlotCount").invoke(host);
                int[] values = (int[]) host.getClass().getMethod("getSelectedInventorySlots").invoke(host);
                int free = player.getInventory().countItem(card);
                if (!rows(menu) || active != 18 + 9 * count || free != 3 - count
                        || !player.inventoryMenu.getCarried().isEmpty() || !menu.getCarried().isEmpty())
                    throw new IllegalStateException("Unbalanced card movement at " + label
                            + ", active filters " + active + ", spare cards " + free);
                return new Inspection(selected(values), java.util.Arrays.toString(values));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read the installed capacity cards", failure);
            }
        }

        private boolean rows(AbstractContainerMenu menu) throws ReflectiveOperationException {
            var enabled = menu.getClass().getMethod("isSlotEnabled", int.class);
            for (int row = 0; row < 3; row++)
                if ((boolean) enabled.invoke(menu, row) != (row < count)) return false;
            return true;
        }

        private boolean selected(int[] values) {
            if (this == LAST || this == REMOVE) {
                if (values.length != 40 || values[2] != (this == LAST ? 45 : 0)) return false;
                for (int i = 0; i < values.length; i++)
                    if (i != 2 && values[i] != (i < 9 ? 1 : 0)) return false;
                return true;
            }
            return (this == SELECT ? Edit.HOTBAR : Edit.RESET).expected(values);
        }
    }

    /** Original screen coordinates. Compare the projected map to the same native
     * target IDs and verify persistence through UpgradeHost on the server. */
    public enum Edit {
        SLOT("import-slot", 49, 87, 0),
        MAIN("import-bulk", 186, 79, 0),
        CLEAR("import-clear", 186, 79, 1),
        HELMET("import-helmet", 10, 78, 0),
        HOTBAR("export-hotbar", 186, 137, 0),
        SECOND("export-second", 49, 145, 0),
        RESET("export-reset", 49, 145, 1),
        LIMIT("export-limit", 49, 145, 0),
        WRAP("export-wrap", 49, 145, 0),
        // AdvancedAE supplies one visible Curios slot. The native panel uses
        // one column immediately left of the body on this reference viewport.
        OPEN("export-curios", 9, 62, 0),
        SELECT("export-accessory", -11, 122, 0),
        REMOVE("export-remove", -11, 122, 1),
        CLOSE("export-close", 9, 62, 0),
        ADD("picker-add", 87, 28, 0),
        SUBTRACT("picker-subtract", 33, 86, 0);

        public final String label;
        private final int x, y;
        public final int button;

        Edit(String label, int x, int y, int button) {
            this.label = "ae2-card-" + label;
            this.x = x;
            this.y = y;
            this.button = button;
        }

        public int x(boolean legacy) { return legacy ? x - 15 : x; }
        public int y(boolean legacy) { return legacy && x < 180 ? y + 2 : y; }

        public boolean visible(Screen view) {
            try {
                if (curios()) {
                    var panel = get(view, "curiosPanel");
                    return (boolean) get(panel, "open") == (this != CLOSE)
                            && !((List<?>) get(panel, "slots")).isEmpty()
                            && selected((java.util.Map<?, ?>) get(panel, "selected"));
                }
                boolean picker = this == ADD || this == SUBTRACT;
                var field = view.getClass().getDeclaredField(picker ? "amount" : "selectedInventorySlots");
                field.setAccessible(true);
                return picker ? field.getInt(view) == amount() : expected((int[]) field.get(view));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing card controls on " + view, failure);
            }
        }

        public boolean stored(AbstractContainerMenu menu) {
            try {
                if (this == ADD || this == SUBTRACT)
                    return (int) menu.getClass().getMethod("ae2ImportExportCard$getBlockPickerAmount").invoke(menu) == amount();
                var host = menu.getClass().getMethod("getUpgradeHost").invoke(menu);
                if (curios())
                    return selected((java.util.Map<?, ?>) host.getClass().getMethod("getSelectedCurioSlots").invoke(host));
                return expected((int[]) host.getClass().getMethod("getSelectedInventorySlots").invoke(host));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing card state on " + menu, failure);
            }
        }

        private int amount() { return this == ADD ? 17 : 16; }

        private boolean curios() { return this == OPEN || this == SELECT || this == REMOVE || this == CLOSE; }

        private boolean selected(java.util.Map<?, ?> slots) {
            return this == SELECT ? slots.size() == 1 && slots.containsValue(1) : slots.isEmpty();
        }

        private static Object get(Object target, String name) throws ReflectiveOperationException {
            var field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        }

        private boolean expected(int[] selection) {
            if (selection.length != 36 && selection.length != 40 || this == HELMET && selection.length != 40) return false;
            for (int i = 0; i < selection.length; i++) {
                int value = switch (this) {
                    case SLOT -> i == 10 ? 1 : 0;
                    case MAIN -> i >= 9 && i < 36 && i != 10 ? 1 : 0;
                    case CLEAR -> 0;
                    case HELMET -> i == 39 ? 1 : 0;
                    case HOTBAR -> i < 9 ? 1 : 0;
                    case SECOND -> i == 1 ? 2 : i < 9 ? 1 : 0;
                    case RESET, WRAP -> i < 9 && i != 1 ? 1 : 0;
                    case LIMIT -> i == 1 ? 18 : i < 9 ? 1 : 0;
                    default -> throw new IllegalStateException("Not a selector");
                };
                if (selection[i] != value) return false;
            }
            return true;
        }
    }

    public static List<Edit> edits(Step step, boolean legacy) {
        return switch (step) {
            case IMPORT -> legacy ? List.of(Edit.SLOT, Edit.MAIN, Edit.CLEAR)
                    : List.of(Edit.SLOT, Edit.MAIN, Edit.CLEAR, Edit.HELMET);
            case EXPORT -> legacy ? List.of(Edit.HOTBAR, Edit.SECOND, Edit.RESET, Edit.LIMIT, Edit.WRAP)
                    : List.of(Edit.HOTBAR, Edit.SECOND, Edit.RESET, Edit.LIMIT, Edit.WRAP, Edit.OPEN, Edit.SELECT, Edit.REMOVE, Edit.CLOSE);
            case PICK_AMOUNT -> List.of(Edit.ADD, Edit.SUBTRACT);
            default -> List.of();
        };
    }
}
