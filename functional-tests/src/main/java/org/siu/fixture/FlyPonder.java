package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.List;

/** Ponder polls its own hotkey in the hovered item's tooltip. */
public enum FlyPonder {
    SCRIPT("script-ponder", "minecraft:diamond", "kubejs"),
    LEGACY_SCRIPT("script-ponder", "minecraft:diamond", "kubejs"),
    FISSION("pack-fission", "mekanismgenerators:fission_reactor_casing", "kubejs"),
    PRESS("fly-press", "create:mechanical_press", "create"),
    ENGINE("technica-ponder", "ars_technica:source_engine", "ars_technica"),
    MOTOR("technica-ponder", "ars_technica:source_motor", "ars_technica"),
    TUBE("kinetic-ponder", "create_hypertube:hypertube", "create_hypertube"),
    BREATH("dragon-breath", "minecraft:dragon_breath", "create_dragons_plus"),
    BLAZE("dragon-guide", "create_enchantment_industry:enchanting_guide", "create_enchantment_industry"),
    GRINDSTONE("dragon-grind", "create_enchantment_industry:mechanical_grindstone", "create_enchantment_industry"),
    FLY_PRESS("fly-press", "create:mechanical_press", "create"),
    DRAGONS("fly-breath", "minecraft:dragon_breath", "create_dragons_plus"),
    ENCHANTMENT("fly-grind", "create_enchantment_industry:mechanical_grindstone", "create_enchantment_industry");

    public static final int SLOT = 10;
    public static int referenceHeldKey = -1;

    public final String label;
    public final String source;
    private final String namespace;

    FlyPonder(String label, String source, String namespace) {
        this.label = label;
        this.source = source;
        this.namespace = namespace;
    }

    private boolean classic() { return this != FLY_PRESS && this != DRAGONS && this != ENCHANTMENT; }

    public static List<FlyPonder> industries(boolean forge) {
        return List.of(BREATH, forge ? BLAZE : GRINDSTONE);
    }

    private String root() {
        return classic() ? "net.createmod.ponder." : "com.zurrtum.create.client.ponder.";
    }

    public static List<FlyPonder> scenes(String scenario, String version) {
        return switch (scenario) {
            case "create" -> List.of(PRESS);
            case "technica" -> List.of(version.equals("1.20.1") ? ENGINE : MOTOR);
            case "fly" -> version.equals("1.21.11") || version.equals("26.1.2")
                    ? List.of(FLY_PRESS, DRAGONS, ENCHANTMENT) : List.of(FLY_PRESS);
            case "flycolor" -> List.of(DRAGONS);
            case "flyjei" -> List.of(DRAGONS, ENCHANTMENT);
            default -> List.of();
        };
    }

    public static void seed(Player player, Item item) {
        player.getInventory().setItem(SLOT, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean retained(Player player, Item item) {
        var stack = player.getInventory().getItem(SLOT);
        return stack.is(item) && stack.getCount() == 1 && player.inventoryMenu.getCarried().isEmpty();
    }

    private String foundation() {
        return this == LEGACY_SCRIPT ? "com.simibubi.create.foundation.ponder." : root() + "foundation.";
    }

    private Object shortcut() throws ReflectiveOperationException {
        if (this == LEGACY_SCRIPT) {
            var key = Class.forName(foundation() + "PonderTooltipHandler").getDeclaredMethod("ponderKeybind");
            key.setAccessible(true);
            return key.invoke(null);
        }
        return Class.forName(root() + "enums.PonderKeybinds").getField("PONDER").get(null);
    }

    public KeyMapping binding() {
        try {
            Object shortcut = shortcut();
            if (shortcut instanceof KeyMapping key) return key;
            var mapping = shortcut.getClass().getDeclaredField("mapping");
            mapping.setAccessible(true);
            return (KeyMapping) mapping.get(shortcut);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Ponder key", failure);
        }
    }

    public int key() {
        return InputConstants.getKey(binding().saveString()).getValue();
    }

    public boolean tracking(Item item) {
        try {
            var field = Class.forName(foundation() + "PonderTooltipHandler").getDeclaredField("trackingStack");
            field.setAccessible(true);
            return ((ItemStack) field.get(null)).is(item);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Ponder tooltip tracker", failure);
        }
    }

    public void requireHeld(Minecraft mc, String version, boolean held) {
        try {
            boolean down;
            if (this == LEGACY_SCRIPT) {
                var window = mc.getWindow();
                long handle = (long) window.getClass().getMethod("getWindow").invoke(window);
                var method = InputConstants.class.getMethod("isKeyDown", long.class, int.class);
                down = (boolean) method.invoke(null, handle, key());
            } else if (classic()) {
                var key = shortcut();
                down = (boolean) key.getClass().getMethod("isDown").invoke(key);
            } else if (version.equals("26.3")) {
                down = (boolean) InputConstants.class.getMethod("isKeyDown", int.class).invoke(null, key());
            } else {
                var window = mc.getWindow();
                var method = InputConstants.class.getMethod("isKeyDown", window.getClass(), int.class);
                down = (boolean) method.invoke(null, window, key());
            }
            if (down != held)
                throw new IllegalStateException("Ponder key state did not reach the publisher's input polling path");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Ponder keyboard input path", failure);
        }
    }

    public boolean open(Object screen) {
        return screen != null && screen.getClass().getName().equals(foundation() + "ui.PonderUI");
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

    public void back(Object screen) {
        // Backspace returns to the previous screen. Closing the guide clears its history.
        CreativeInput.tap((Screen) screen, InputConstants.KEY_BACKSPACE, classic());
    }
}
