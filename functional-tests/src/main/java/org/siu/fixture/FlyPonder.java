package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.List;

/** Create Fly addon scenes. Ponder polls its own hotkey in the hovered item's tooltip. */
public enum FlyPonder {
    DRAGONS("fly-breath", "minecraft:dragon_breath", "create_dragons_plus"),
    ENCHANTMENT("fly-grind", "create_enchantment_industry:mechanical_grindstone", "create_enchantment_industry");

    public static final int SLOT = 10;
    private static final String ROOT = "com.zurrtum.create.client.ponder.";
    public static int referenceHeldKey = -1;

    public final String label;
    public final String source;
    private final String namespace;

    FlyPonder(String label, String source, String namespace) {
        this.label = label;
        this.source = source;
        this.namespace = namespace;
    }

    public static boolean supported(String version) {
        return version.equals("1.21.11") || version.equals("26.1.2");
    }

    public static List<FlyPonder> scenes(String scenario) {
        return scenario.equals("flycolor") ? List.of(DRAGONS) : List.of(DRAGONS, ENCHANTMENT);
    }

    public static void seed(Player player, Item item) {
        player.getInventory().setItem(SLOT, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean retained(Player player, Item item) {
        var stack = player.getInventory().getItem(SLOT);
        return stack.is(item) && stack.getCount() == 1 && player.inventoryMenu.getCarried().isEmpty();
    }

    public static KeyMapping binding() {
        try {
            return (KeyMapping) Class.forName(ROOT + "enums.PonderKeybinds").getField("PONDER").get(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Ponder key", failure);
        }
    }

    public static int key() {
        return InputConstants.getKey(binding().saveString()).getValue();
    }

    public static boolean tracking(Item item) {
        try {
            var field = Class.forName(ROOT + "foundation.PonderTooltipHandler").getDeclaredField("trackingStack");
            field.setAccessible(true);
            return ((ItemStack) field.get(null)).is(item);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Ponder tooltip tracker", failure);
        }
    }

    public static void requireHeld(Minecraft mc, boolean held) {
        try {
            var window = mc.getWindow();
            var method = InputConstants.class.getMethod("isKeyDown", window.getClass(), int.class);
            if ((boolean) method.invoke(null, window, key()) != held)
                throw new IllegalStateException("Ponder key state did not reach the publisher's input polling path");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Ponder keyboard input path", failure);
        }
    }

    public static boolean open(Object screen) {
        return screen != null && screen.getClass().getName().equals(ROOT + "foundation.ui.PonderUI");
    }

    public boolean playing(Object screen, Item item) {
        if (!open(screen)) return false;
        try {
            var subject = (ItemStack) screen.getClass().getMethod("getSubject").invoke(screen);
            var scene = screen.getClass().getMethod("getActiveScene").invoke(screen);
            if (!subject.is(item) || !namespace.equals(scene.getClass().getMethod("getNamespace").invoke(scene)))
                throw new IllegalStateException("Unexpected Ponder scene for " + source);
            return (int) scene.getClass().getMethod("getCurrentTime").invoke(scene) >= 24;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot observe Ponder scene for " + source, failure);
        }
    }

    public static void back(Object screen) {
        // Backspace returns to the previous screen. Closing the guide clears its history.
        CreativeInput.tap((Screen) screen, InputConstants.KEY_BACKSPACE, false);
    }
}
