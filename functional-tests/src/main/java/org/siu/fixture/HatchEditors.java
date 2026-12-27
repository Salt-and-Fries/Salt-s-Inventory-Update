package org.siu.fixture;

import static org.siu.fixture.IndustrialRoute.field;

import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Overdrive opens a second AE2 menu, then returns to the hatch at the same position. */
public final class HatchEditors {
    private static final String VERSION = "1.21.1";

    private HatchEditors() {}

    public static boolean supports(String label) {
        return label.equals("mi-item-input") || label.equals("mi-fluid-input") || label.equals("mi-item-output");
    }

    public static void visit(IndustrialRoute route, String label, Supplier<Screen> editor, Supplier<Screen> input,
                             Function<Slot, double[]> point, Consumer<String> capture) {
        var game = Minecraft.getInstance();
        boolean priority = label.endsWith("-output");
        boolean fluid = label.equals("mi-fluid-input");
        var sample = fluid ? Items.WATER_BUCKET : Items.IRON_INGOT;
        int count = fluid ? 1 : 3;
        long initial = priority ? 0 : fluid ? 1000 : count;
        long incremented = initial + (fluid ? 1000 : 1);
        int typed = priority ? 12 : fluid ? 5 : 17;
        long edited = typed * (fluid ? 1000 : 1);
        String key = label + (priority ? "-priority-editor" : "-amount-editor");
        String type = priority ? "PriorityMenu" : "MEHatchAmountMenu";
        AbstractContainerMenu[] previous = new AbstractContainerMenu[1];
        if (!priority) {
            route.playerInventory(key);
            route.step(key + "-seed", () -> route.server(p -> {
                p.getInventory().setItem(9, new ItemStack(sample, count));
                p.inventoryMenu.broadcastFullState();
            }), () -> route.done() && game.player.getInventory().getItem(9).is(sample), () -> {});
            route.step(key + "-take", route::sample,
                    () -> route.active().getCarried().getCount() == count, () -> {});
            route.step(key + "-assign", () -> {
                var slot = channel(route.active(), fluid);
                route.click(slot.x + 8, slot.y + 8, false);
            }, () -> amount(route.active(), fluid) == initial
                    && route.active().getCarried().getCount() == count, () -> {});
            route.step(key + "-return", route::sample, () -> route.active().getCarried().isEmpty()
                    && game.player.getInventory().getItem(9).getCount() == count, () -> {});
            // The standalone NeoForge pre-event reads the previously rendered hovered slot.
            route.step(key + "-hover", () -> {
                var xy = point.apply(channel(route.active(), fluid));
                HostedInput.moveWindow(game, VERSION, xy[0], xy[1]);
            }, () -> true, () -> {});
        }
        route.step(key + "-open", () -> {
            previous[0] = route.active();
            if (priority) {
                route.header(5, false);
            } else {
                var xy = point.apply(channel(previous[0], fluid));
                try {
                    int pick = HostedInput.key((net.minecraft.client.KeyMapping) field(game.options, "keyPickItem")).getValue();
                    HostedInput.windowButton(game, VERSION, xy[0], xy[1], pick);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException("Missing pick binding", e);
                }
            }
        }, () -> {
            var menu = route.active();
            return menu != null && menu.getClass().getSimpleName().equals(type) && editor.get() != null;
        }, () -> {});
        route.step(key + "-initialized", () -> route.server(player -> {
            var menu = route.authoritative(player);
            if (!menu.getClass().getSimpleName().equals(type) || !menu.getCarried().isEmpty())
                throw new IllegalStateException("Expected empty cursor on " + type + ", got " + menu);
            if (!priority) {
                long actual = (long) field(menu, "initialAmount");
                if (actual != initial || (long) field(menu, "maxAmount") < edited
                        || (int) field(menu, "channel") != 0 || (boolean) field(menu, "fluid") != fluid
                        || field(menu, "configured") == null || !((Slot) field(menu, "shownResource")).hasItem())
                    throw new IllegalStateException("Incomplete ME channel 0, expected " + initial + ", got " + actual);
            }
        }), route::done, () -> {});
        route.step(key, () -> {}, () -> number(editor.get(), priority) == initial
                && route.active().getCarried().isEmpty(), () -> capture.accept(key));
        route.step(key + "-increment", () -> {
            var buttons = (List<?>) field(entry(editor.get(), priority), "buttons");
            press(game, (AbstractWidget) buttons.get(0));
        }, () -> number(editor.get(), priority) == incremented
                && (!priority || (int) field(route.active(), "priorityValue") == incremented),
                () -> capture.accept(key + "-incremented"));
        route.step(key + "-focus", () -> press(game, textField(editor.get(), priority)),
                () -> textField(editor.get(), priority).isFocused(), () -> {});
        route.step(key + "-replace", () -> {
            try {
                CreativeInput.replace(input.get(), textField(editor.get(), priority), Integer.toString(typed), true);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot replace the hatch editor value", e);
            }
        }, () -> number(editor.get(), priority) == edited
                && (!priority || (int) field(route.active(), "priorityValue") == edited),
                () -> capture.accept(key + "-typed"));
        route.step(key + "-apply", () -> {
            var controls = (Map<?, ?>) field(field(editor.get(), "widgets"), "widgets");
            press(game, (AbstractWidget) controls.get(priority ? "back" : "save"));
        }, () -> {
            var menu = route.active();
            return menu != null && menu != previous[0] && menu.getType() == previous[0].getType()
                    && menu.getCarried().isEmpty() && (priority || amount(menu, fluid) == edited);
        }, () -> capture.accept(key + "-restored"));
        route.step(key + "-server", () -> route.server(player -> {
            var menu = route.authoritative(player);
            var hatch = field(menu, "blockEntity");
            try {
                if (priority) {
                    if ((int) hatch.getClass().getMethod("getPriority").invoke(hatch) != edited)
                        throw new IllegalStateException("Wrong ME priority after returning");
                } else {
                    var stored = hatch.getClass().getMethod("getConfig", boolean.class, int.class).invoke(hatch, fluid, 0);
                    var stack = player.getInventory().getItem(9);
                    if (stored == null || (long) field(stored, "amount") != edited
                            || !stack.is(sample) || stack.getCount() != count)
                        throw new IllegalStateException("ME resource or amount changed on returning");
                }
                if (!menu.getCarried().isEmpty()) throw new IllegalStateException("Carried resource after editor");
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Missing Overdrive hatch settings", e);
            }
        }), route::done, () -> {});
    }

    private static Slot channel(AbstractContainerMenu menu, boolean fluid) {
        return menu.slots.stream().filter(slot -> slot.getClass().getSimpleName().equals("MEHatchConfigSlot")
                && (boolean) field(slot, "fluid") == fluid && (int) field(slot, "channel") == 0)
                .findFirst().orElseThrow();
    }

    private static long amount(AbstractContainerMenu menu, boolean fluid) {
        var slot = channel(menu, fluid);
        try {
            var stack = slot.getClass().getMethod("displayedConfig").invoke(slot);
            return stack == null ? 0 : (long) field(stack, "amount");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Overdrive channel", e);
        }
    }

    private static Object entry(Screen editor, boolean priority) {
        return field(editor, priority ? "priority" : "amount");
    }

    private static EditBox textField(Screen editor, boolean priority) {
        return (EditBox) field(entry(editor, priority), "textField");
    }

    private static long number(Screen editor, boolean priority) {
        var entry = entry(editor, priority);
        try {
            return ((OptionalLong) entry.getClass().getMethod("getLongValue").invoke(entry)).orElse(-1);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing AE2 number field", e);
        }
    }

    private static void press(Minecraft game, AbstractWidget button) {
        if (!button.visible || !button.active) throw new IllegalStateException("Unavailable AE2 editor control");
        HostedInput.clickWindow(game, VERSION, button.getX() + button.getWidth() / 2.,
                button.getY() + button.getHeight() / 2.);
    }
}
