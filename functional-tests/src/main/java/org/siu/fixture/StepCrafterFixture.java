package org.siu.fixture;

import java.util.function.BiConsumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;

/** Both devices share an untyped local editor. Crafter patterns are real items,
 * requester templates are ghosts and add a batch-size field. */
public final class StepCrafterFixture {
    private static final String BASE = "com.ultramega.stepcrafter.common.";
    private static final String EDITOR = BASE + "resourceconfiguration.ResourceConfigurationScreen";
    private static final String NAME = "Copper line";
    private StepCrafterFixture() {}

    public enum Device {
        CRAFTER("rs-step-pattern", 1),
        REQUESTER("rs-step", 32);

        public final String prefix;
        public final int count;

        Device(String prefix, int count) {
            this.prefix = prefix;
            this.count = count;
        }

        public void open(Runnable press) {
            if (this == CRAFTER) HostedInput.modified("SHIFT", press::run);
            else press.run();
        }

        public int remaining() { return this == CRAFTER ? 0 : count; }
    }

    public static int index(AbstractContainerMenu menu) {
        for (var slot : menu.slots) {
            if (!slot.isActive()) continue;
            String type = slot.getClass().getName();
            if (type.equals(BASE + "support.patternresource.PatternResourceSlot")
                    || type.equals(BASE + "stepmanager.StepManagerSlot")) return slot.index;
        }
        throw new IllegalStateException("Step machine has no active template");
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

    public static boolean template(AbstractContainerMenu menu, Device device) {
        if (device == Device.REQUESTER) return RefinedFixture.filter(menu, index(menu), true);
        var stack = menu.getSlot(index(menu)).getItem();
        return stack.getCount() == 1 && net.minecraft.core.registries.BuiltInRegistries.ITEM
                .getKey(stack.getItem()).toString().equals("refinedstorage:pattern");
    }

    public static boolean configured(AbstractContainerMenu menu, Device device) {
        if (!template(menu, device)) return false;
        var slot = menu.getSlot(index(menu));
        try {
            return (long) slot.getClass().getMethod("getMinAmount").invoke(slot) == 11
                    && (long) slot.getClass().getMethod("getMaxAmount").invoke(slot) == 48
                    && (device == Device.CRAFTER || (long) slot.getClass().getMethod("getBatchSize").invoke(slot) == 7);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Step settings", failure);
        }
    }

    public static boolean stored(ServerPlayer player, AbstractContainerMenu menu, Device device) {
        var stack = player.getInventory().getItem(9);
        return configured(menu, device) && (device == Device.CRAFTER ? stack.isEmpty() :
                stack.is(Items.STONE) && stack.getCount() == device.count)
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

    public static void edit(Object dialog, String version, Device device, BiConsumer<Integer, Integer> click) {
        var screen = (Screen) dialog;
        boolean classic = version.equals("1.21.1");
        try {
            CreativeInput.replace(screen, (EditBox) press(screen, "minAmountField", click), "11", classic);
            CreativeInput.replace(screen, (EditBox) press(screen, "maxAmountField", click), "48", classic);
            if (device == Device.REQUESTER)
                CreativeInput.replace(screen, (EditBox) press(screen, "batchSizeField", click), "7", classic);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot edit Step thresholds", failure);
        }
    }

    public static void confirm(Object screen, BiConsumer<Integer, Integer> click) {
        try {
            press(screen, "confirmButton", click);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot confirm Step thresholds", failure);
        }
    }
}
