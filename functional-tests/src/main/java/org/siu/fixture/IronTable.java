package org.siu.fixture;

import static org.siu.fixture.ConfiguredMenu.field;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;

/** The first 36 slots are ordinary player storage. The next four are functional armor slots. */
public final class IronTable {
    public static final String TABLE = "iron-table";
    public static final String MENU = "irons_lib:transmog_menu";
    private static final int BAG = 0, HEAD = 36, INPUT = 40;

    private IronTable() {}

    private static boolean at(AbstractContainerMenu menu, int position) {
        if (menu.slots.size() != 41) return false;
        for (int i = 0; i < menu.slots.size(); ++i) {
            var stack = menu.getSlot(i).getItem();
            if (i == position ? !stack.is(Items.IRON_HELMET) || stack.getCount() != 1 : !stack.isEmpty()) return false;
        }
        return true;
    }

    public static void schedule(HostedSteps steps, Supplier<AbstractContainerMenu> menu, IntSupplier cursor,
                                IntConsumer click, Supplier<?> screen, BiConsumer<Integer, Integer> point,
                                IntConsumer wheel, Consumer<String> capture,
                                BiConsumer<String, Predicate<AbstractContainerMenu>> verify) {
        int from = BAG;
        for (int to : new int[]{INPUT, HEAD, BAG}) {
            String name = to == INPUT ? "iron-input" : to == HEAD ? "iron-worn" : "iron-returned";
            int source = from;
            steps.add(name + "-pick", () -> click.accept(source), () -> cursor.getAsInt() == 1, () -> {}, 6);
            steps.add(name, () -> click.accept(to), () -> cursor.getAsInt() == 0 && at(menu.get(), to),
                    () -> capture.accept(name), 9);
            verify.accept(name + "-server", live -> live.getCarried().isEmpty() && at(live, to));
            if (to == INPUT) styles(steps, menu, screen, point, wheel, capture, verify);
            from = to;
        }
    }

    private static void styles(HostedSteps steps, Supplier<AbstractContainerMenu> menu, Supplier<?> screen,
                               BiConsumer<Integer, Integer> point, IntConsumer wheel, Consumer<String> capture,
                               BiConsumer<String, Predicate<AbstractContainerMenu>> verify) {
        steps.add("iron-scroll", () -> wheel.accept(-1), () -> offset(screen.get()) == 12,
                () -> capture.accept("iron-scroll"), 6);
        steps.add("iron-top", () -> wheel.accept(1), () -> offset(screen.get()) == 0, () -> {}, 5);
        // First palette-marked option after Remove in the pinned standalone catalogue.
        steps.add("iron-style", () -> point.accept(154, 24),
                () -> selected(menu.get(), 1) && field(screen.get(), "popupScreen") != null && color(screen.get(), true),
                () -> capture.accept("iron-style"), 8);
        verify.accept("iron-style-server", live -> selected(live, 1));
        steps.add("iron-dye", () -> point.accept(-64, 78), () -> color(screen.get(), false),
                () -> capture.accept("iron-dye"), 7);
        steps.add("iron-reset", () -> point.accept(-61, 31), () -> color(screen.get(), true),
                () -> capture.accept("iron-reset"), 7);
        steps.add("iron-clear", () -> point.accept(130, 24),
                () -> selected(menu.get(), 0) && field(screen.get(), "popupScreen") == null,
                () -> capture.accept("iron-clear"), 8);
        verify.accept("iron-clear-server", live -> selected(live, 0));
    }

    private static boolean selected(AbstractContainerMenu menu, int index) {
        return at(menu, INPUT) && (int) field(menu, "selectedTransmogIndex") == index;
    }

    private static int offset(Object screen) {
        return (int) field(field(screen, "scroll"), "offset");
    }

    private static boolean color(Object screen, boolean initial) {
        var picker = field(screen, "popupScreen");
        var dye = field(screen, "dyeColor");
        return picker != null && dye.equals(field(picker, "currentColor"))
                && dye.equals(field(picker, "initialColor")) == initial;
    }
}
