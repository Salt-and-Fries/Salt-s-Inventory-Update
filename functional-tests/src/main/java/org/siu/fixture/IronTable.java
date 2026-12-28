package org.siu.fixture;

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
                                IntConsumer click, Consumer<String> capture,
                                BiConsumer<String, Predicate<AbstractContainerMenu>> verify) {
        int from = BAG;
        for (int to : new int[]{INPUT, HEAD, BAG}) {
            String name = to == INPUT ? "iron-input" : to == HEAD ? "iron-worn" : "iron-returned";
            int source = from;
            steps.add(name + "-pick", () -> click.accept(source), () -> cursor.getAsInt() == 1, () -> {}, 6);
            steps.add(name, () -> click.accept(to), () -> cursor.getAsInt() == 0 && at(menu.get(), to),
                    () -> capture.accept(name), 9);
            verify.accept(name + "-server", live -> live.getCarried().isEmpty() && at(live, to));
            from = to;
        }
    }
}
