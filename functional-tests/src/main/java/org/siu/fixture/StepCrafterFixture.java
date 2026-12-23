package org.siu.fixture;

import java.util.function.BiConsumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;

/** Step Requester uses a ghost resource and an untyped local screen for the three amount fields. */
public final class StepCrafterFixture {
    private static final String BASE = "com.ultramega.stepcrafter.common.";
    private static final String EDITOR = BASE + "resourceconfiguration.ResourceConfigurationScreen";
    private StepCrafterFixture() {}

    public static int index(AbstractContainerMenu menu) {
        for (var slot : menu.slots) {
            if (slot.isActive() && slot.getClass().getName().equals(BASE + "support.patternresource.PatternResourceSlot"))
                return slot.index;
        }
        throw new IllegalStateException("Step Requester has no active filter");
    }

    public static boolean editor(Object screen) {
        return screen != null && screen.getClass().getName().equals(EDITOR);
    }

    public static boolean template(AbstractContainerMenu menu) {
        return RefinedFixture.filter(menu, index(menu), true);
    }

    public static boolean configured(AbstractContainerMenu menu) {
        if (!template(menu)) return false;
        var slot = menu.getSlot(index(menu));
        try {
            return (long) slot.getClass().getMethod("getMinAmount").invoke(slot) == 11
                    && (long) slot.getClass().getMethod("getMaxAmount").invoke(slot) == 48
                    && (long) slot.getClass().getMethod("getBatchSize").invoke(slot) == 7;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Step Requester settings", failure);
        }
    }

    public static boolean stored(ServerPlayer player, AbstractContainerMenu menu) {
        var stack = player.getInventory().getItem(9);
        return configured(menu) && stack.is(Items.STONE) && stack.getCount() == 32
                && player.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
    }

    private static AbstractWidget press(Object screen, String name, BiConsumer<Integer, Integer> click)
            throws ReflectiveOperationException {
        var field = screen.getClass().getDeclaredField(name);
        field.setAccessible(true);
        var widget = (AbstractWidget) field.get(screen);
        if (!widget.active || !widget.visible) throw new IllegalStateException("Inactive " + name);
        click.accept(widget.getX() + widget.getWidth() / 2, widget.getY() + widget.getHeight() / 2);
        return widget;
    }

    public static void edit(Object dialog, String version, BiConsumer<Integer, Integer> click) {
        var screen = (Screen) dialog;
        boolean classic = version.equals("1.21.1");
        try {
            CreativeInput.replace(screen, (EditBox) press(screen, "minAmountField", click), "11", classic);
            CreativeInput.replace(screen, (EditBox) press(screen, "maxAmountField", click), "48", classic);
            CreativeInput.replace(screen, (EditBox) press(screen, "batchSizeField", click), "7", classic);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot edit Step Requester thresholds", failure);
        }
    }

    public static void confirm(Object screen, BiConsumer<Integer, Integer> click) {
        try {
            press(screen, "confirmButton", click);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot confirm Step Requester thresholds", failure);
        }
    }
}
