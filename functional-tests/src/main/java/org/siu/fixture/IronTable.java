package org.siu.fixture;

import static org.siu.fixture.ConfiguredMenu.field;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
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
                                IntConsumer wheel, Consumer<EditBox> type, Consumer<String> capture,
                                BiConsumer<String, Predicate<AbstractContainerMenu>> verify) {
        int from = BAG;
        for (int to : new int[]{INPUT, HEAD, BAG}) {
            String name = to == INPUT ? "iron-input" : to == HEAD ? "iron-worn" : "iron-returned";
            int source = from;
            steps.add(name + "-pick", () -> click.accept(source), () -> cursor.getAsInt() == 1, () -> {}, 6);
            steps.add(name, () -> click.accept(to), () -> cursor.getAsInt() == 0 && at(menu.get(), to),
                    () -> capture.accept(name), 9);
            verify.accept(name + "-server", live -> live.getCarried().isEmpty() && at(live, to));
            if (to == INPUT) styles(steps, menu, screen, point, wheel, type, capture, verify);
            from = to;
        }
    }

    private static void styles(HostedSteps steps, Supplier<AbstractContainerMenu> menu, Supplier<?> screen,
                               BiConsumer<Integer, Integer> point, IntConsumer wheel, Consumer<EditBox> type, Consumer<String> capture,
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
        steps.add("iron-hex-focus", () -> point.accept(-94, 31), () -> hex(screen.get()).isFocused(), () -> {}, 6);
        steps.add("iron-hex", () -> type.accept(hex(screen.get())),
                () -> color(screen.get(), false) && hex(screen.get()).getValue().equals("#2ea47c")
                        && (int) field(screen.get(), "dyeColor") == 0x2ea47c,
                () -> capture.accept("iron-hex"), 8);
        steps.add("iron-reset", () -> point.accept(-61, 31),
                () -> color(screen.get(), true) && !hex(screen.get()).isFocused(),
                () -> capture.accept("iron-reset"), 7);
        steps.add("iron-recolor", () -> point.accept(-64, 78), () -> color(screen.get(), false), () -> {}, 5);
        var expected = new int[1];
        steps.add("iron-apply", () -> {
            expected[0] = (int) field(screen.get(), "dyeColor");
            apply(screen.get(), point);
        }, () -> applied(menu.get(), expected[0]), () -> capture.accept("iron-apply"), 10);
        verify.accept("iron-apply-server", live -> applied(live, expected[0]));
        steps.add("iron-clear", () -> point.accept(130, 24),
                () -> selected(menu.get(), 0) && field(screen.get(), "popupScreen") == null,
                () -> capture.accept("iron-clear"), 8);
        verify.accept("iron-clear-server", live -> selected(live, 0) && applied(live, expected[0]));
        steps.add("iron-remove", () -> apply(screen.get(), point), () -> removed(menu.get()),
                () -> capture.accept("iron-remove"), 10);
        verify.accept("iron-remove-server", IronTable::removed);
    }

    private static EditBox hex(Object screen) {
        return (EditBox) field(field(screen, "popupScreen"), "hexTextInput");
    }

    public static void editHex(Screen keyboard, String version, EditBox box) {
        boolean classic = CreativeInput.classic(version);
        int length = box.getValue().length();
        CreativeInput.tap(keyboard, InputConstants.KEY_END, classic);
        for (int i = 1; i < length; i++) CreativeInput.tap(keyboard, InputConstants.KEY_BACKSPACE, classic);
        CreativeInput.type(keyboard, "2", classic);
        // A real key event for E must stay with the editor instead of toggling Inventory.
        CreativeInput.tap(keyboard, InputConstants.KEY_E, classic);
        CreativeInput.type(keyboard, "ea47c", classic);
    }

    private static void apply(Object screen, BiConsumer<Integer, Integer> point) {
        if (!((Button) field(screen, "transmogForgeButton")).active)
            throw new IllegalStateException("Publisher disallowed applying the selected style");
        point.accept(41, 87);
    }

    private static boolean applied(AbstractContainerMenu menu, int dye) {
        if (!at(menu, INPUT)) return false;
        Object data = transmog(menu);
        var actions = (java.util.List<?>) field(menu, "transmogActions");
        return data != null && field(data, "transmog").equals(field(actions.get(1), "holder"))
                && ((int) field(data, "dyeColor") & 0xffffff) == (dye & 0xffffff);
    }

    private static boolean removed(AbstractContainerMenu menu) {
        return at(menu, INPUT) && transmog(menu) == null;
    }

    private static Object transmog(AbstractContainerMenu menu) {
        var stack = menu.getSlot(INPUT).getItem();
        try {
            var type = Class.forName("io.redspace.ironslib.transmog.TransmogItemData");
            return (boolean) type.getMethod("has", ItemStack.class).invoke(null, stack)
                    ? type.getMethod("get", ItemStack.class).invoke(null, stack) : null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect transmog component", failure);
        }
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
