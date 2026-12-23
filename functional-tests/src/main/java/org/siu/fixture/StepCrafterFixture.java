package org.siu.fixture;

import java.util.function.BiConsumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;

/** Step Requester uses a ghost resource and an untyped local screen for the three amount fields. */
public final class StepCrafterFixture {
    private static final String BASE = "com.ultramega.stepcrafter.common.";
    private static final String EDITOR = BASE + "resourceconfiguration.ResourceConfigurationScreen";
    private static final String NAME = "Copper line";
    private StepCrafterFixture() {}

    public static int index(AbstractContainerMenu menu) {
        for (var slot : menu.slots) {
            if (!slot.isActive()) continue;
            String type = slot.getClass().getName();
            if (type.equals(BASE + "support.patternresource.PatternResourceSlot")
                    || type.equals(BASE + "stepmanager.StepManagerSlot")) return slot.index;
        }
        throw new IllegalStateException("Step Requester has no active filter");
    }

    private static Object field(Object owner, String declaringType, String name) {
        try {
            var base = Class.forName(BASE + declaringType);
            var field = base.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("No Step Crafter " + name, failure);
        }
    }

    private static Object namedField(Object owner, String name) {
        return field(owner, "support.AbstractEditableNameScreen", name);
    }

    public static EditBox searchField(Object owner) {
        return (EditBox) field(owner, "stepmanager.AbstractStepManagerScreen", "searchField");
    }

    public static boolean group(AbstractContainerMenu menu, boolean visible) {
        return menu.slots.stream().anyMatch(slot -> slot.isActive()
                && slot.getClass().getName().equals(BASE + "stepmanager.StepManagerSlot")) == visible;
    }

    public static void search(Object owner, Screen input, String version, boolean clear) {
        try {
            CreativeInput.replace(input, searchField(owner), clear ? "" : "noresult", version.equals("1.21.1"));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot filter Step manager", failure);
        }
    }

    public static AbstractWidget editButton(Object owner) {
        return (AbstractWidget) namedField(owner, "editButton");
    }

    public static boolean editing(Object owner) {
        var field = (EditBox) namedField(owner, "nameField");
        return field.visible && field.isFocused() && !editButton(owner).visible;
    }

    public static void rename(Object owner, Screen input, String version) {
        try {
            boolean classic = version.equals("1.21.1");
            CreativeInput.replace(input, (EditBox) namedField(owner, "nameField"), NAME, classic);
            CreativeInput.key(input, 257, classic);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot rename the Step Crafter", failure);
        }
    }

    public static boolean renamed(Object owner) {
        return editButton(owner).visible && NAME.equals(((EditBox) namedField(owner, "nameField")).getValue());
    }

    public static boolean savedName(Object block) {
        try {
            return NAME.equals(((Component) block.getClass().getMethod("getDisplayName").invoke(block)).getString());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect saved Step Crafter name", failure);
        }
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
