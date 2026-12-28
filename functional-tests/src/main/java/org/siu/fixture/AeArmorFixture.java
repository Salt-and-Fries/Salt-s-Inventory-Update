package org.siu.fixture;

import java.util.function.BiConsumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Dispatch Advanced AE's own registered hotkeys against an equipped upgrade. */
public final class AeArmorFixture {
    public static final String HELMET = "advanced_ae:quantum_helmet";
    public static final String CONFIG = "quantum_armor_config";
    public static final String WORKBENCH = "portable_workbench";
    public static final String STYLE = "quantum_armor_style_config";

    private AeArmorFixture() {}

    public static void equip(ServerPlayer player, Item item) {
        var stack = new ItemStack(item);
        try {
            var upgrade = Class.forName("net.pedroksl.advanced_ae.common.items.upgrades.UpgradeType");
            if (!(boolean) item.getClass().getMethod("applyUpgrade", ItemStack.class, upgrade)
                    .invoke(item, stack, upgrade.getField("WORKBENCH").get(null))) {
                throw new IllegalStateException("Quantum Helmet rejected Portable Workbench");
            }
            var mode = Class.forName("appeng.api.config.Actionable");
            item.getClass().getMethod("injectAEPower", ItemStack.class, double.class, mode)
                    .invoke(item, stack, 100_000d, mode.getField("MODULATE").get(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot install Portable Workbench", failure);
        }
        player.setItemSlot(EquipmentSlot.HEAD, stack);
        player.inventoryMenu.broadcastFullState();
    }

    public static void open(String name) {
        try {
            var keys = Class.forName("net.pedroksl.advanced_ae.client.AAEHotkeys").getField("INSTANCE").get(null);
            var key = keys.getClass().getMethod("getHotkeyMapping", String.class).invoke(keys, name);
            if (key == null) throw new IllegalStateException("Missing Advanced AE hotkey " + name);
            var mapping = (KeyMapping) key.getClass().getMethod("mapping").invoke(key);
            // Both commands are unbound by default. Bind F23 for this one
            // click and let the addon's handler issue the real server packet.
            HostedInput.click(mapping, () -> key.getClass().getMethod("check").invoke(key));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot activate Advanced AE hotkey " + name, failure);
        }
    }

    public static void palette(Screen source, BiConsumer<Integer, Integer> click) {
        var button = button(source, "PaletteButton");
        click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }

    public static void confirm(Screen source, BiConsumer<Integer, Integer> click) {
        var button = button(source, "ConfirmButton");
        click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }

    /** 26.1.2 starts with zero brightness. A hue change alone can still look black. */
    public static void previewGreen(BiConsumer<Integer, Integer> clickRelative) {
        clickRelative.accept(37, 28);
        clickRelative.accept(76, 41);
    }

    public static void previewBlue(BiConsumer<Integer, Integer> clickRelative) {
        clickRelative.accept(65, 28);
        clickRelative.accept(76, 41);
    }

    public static boolean bluePreview(Screen screen, Player player, int committed) {
        int color = pickerColor(screen);
        int blue = color & 255;
        return helmetColor(player) == committed && blue > 100 && blue > ((color >>> 16) & 255)
                && blue > ((color >>> 8) & 255);
    }

    public static boolean changedToGreen(Screen source, int before) {
        int color = pickerColor(source);
        int green = (color >>> 8) & 255;
        return color != before && green > 100 && green > ((color >>> 16) & 255) && green > (color & 255);
    }

    public static void checkRestored(Screen screen, Player player, int committed) {
        int displayed = pickerColor(screen);
        int equipped = helmetColor(player);
        if (displayed == committed && equipped == committed) return;
        try {
            var field = screen.getClass().getDeclaredField("selectedIndex");
            field.setAccessible(true);
            var menu = ((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) screen).getMenu();
            throw new IllegalStateException("Armor reopened with picker %08x, equipped %08x, committed %08x, selected %d, menu %d"
                    .formatted(displayed, equipped, committed, field.getInt(screen),
                            menu.getClass().getField("slotIndex").getInt(menu)));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read selection after palette mismatch", failure);
        }
    }

    public static int pickerColor(Screen source) {
        try {
            var field = source.getClass().getDeclaredField("colorPicker");
            field.setAccessible(true);
            var picker = field.get(source);
            var color = picker.getClass().getMethod("color").invoke(picker);
            return (int) color.getClass().getMethod("argb").invoke(color);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the palette preview", failure);
        }
    }

    public static int helmetColor(Player player) {
        var helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        try {
            var item = helmet.getItem();
            return (int) item.getClass().getMethod("getTintColor", ItemStack.class).invoke(item, helmet);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the equipped helmet tint", failure);
        }
    }

    public static void toggle(Screen source, BiConsumer<Integer, Integer> click) {
        var button = button(source, "AECheckbox");
        click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }

    private static java.util.stream.Stream<AbstractWidget> controls(Screen source, String name) {
        return source.children().stream().filter(AbstractWidget.class::isInstance)
                .map(AbstractWidget.class::cast).filter(w -> w.visible && w.active
                        && w.getClass().getSimpleName().equals(name));
    }

    // The server can open the config menu before its equipped upgrades populate the panel.
    public static boolean checkboxReady(Screen source) {
        return controls(source, "AECheckbox").findAny().isPresent();
    }

    private static AbstractWidget button(Screen source, String name) {
        var buttons = controls(source, name).toList();
        if (buttons.size() != 1) throw new IllegalStateException("Expected one visible armor " + name);
        return buttons.get(0);
    }

    public static boolean selected(Screen view) {
        try {
            var button = button(view, "AECheckbox");
            return (boolean) button.getClass().getMethod("isSelected").invoke(button);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the Portable Workbench checkbox", failure);
        }
    }

    public static boolean enabled(ServerPlayer player) {
        var stack = player.getItemBySlot(EquipmentSlot.HEAD);
        var item = stack.getItem();
        try {
            var upgrade = Class.forName("net.pedroksl.advanced_ae.common.items.upgrades.UpgradeType");
            return (boolean) item.getClass().getMethod("isUpgradeEnabled", ItemStack.class, upgrade)
                    .invoke(item, stack, upgrade.getField("WORKBENCH").get(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the equipped Portable Workbench upgrade", failure);
        }
    }
}
