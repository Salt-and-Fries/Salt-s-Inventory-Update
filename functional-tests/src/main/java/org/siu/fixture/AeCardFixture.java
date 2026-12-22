package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The basic wireless terminal has two sockets. Exercise the third upgrade
 * on a separately linked terminal without altering the crafting terminal. */
public final class AeCardFixture {
    public static final String ITEM = "ae2:wireless_terminal";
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

    public static List<Step> steps(String label) {
        return label.equals(PICKER) ? List.of(Step.PICK_AMOUNT, Step.PICKER_BACK)
                : List.of(Step.IMPORT, Step.IMPORT_BACK, Step.EXPORT, Step.EXPORT_BACK);
    }
}
