package org.siu.fixture;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

public final class StellarTablet {
    public static final String CARD = "stellaris:sd_card";
    public static final String READER = "stellaris:sd_card_reader";

    private StellarTablet() {}

    /** Applications come from an unordered registry. Use the actual icon, not an index. */
    public static AbstractWidget icon(Screen screen, String name) {
        for (var child : screen.children()) {
            if (!(child instanceof AbstractWidget button) || !button.getClass().getSimpleName().equals("TexturedButton"))
                continue;
            try {
                Object texture = button.getClass().getField("buttonTexture").get(button);
                if (("stellaris:icon/" + name + "_app").equals(String.valueOf(texture))) return button;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect Stellaris app icon", error);
            }
        }
        throw new IllegalStateException("Missing tablet app " + name);
    }

    public static Slot input(AbstractContainerMenu menu, Player player) {
        return menu.slots.stream().filter(slot -> slot.container != player.getInventory()).findFirst().orElseThrow();
    }

    public static void back(Screen page) {
        try {
            CreativeInput.key(page, 256, false);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot send Escape on the tablet", error);
        }
    }

    public static boolean selected(Screen screen) {
        return plan(screen) != null;
    }

    static Object plan(Screen screen) {
        try {
            var recipe = screen.getClass().getDeclaredField("selectedRecipe");
            recipe.setAccessible(true);
            return recipe.get(screen);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect selected station plan", error);
        }
    }
}
