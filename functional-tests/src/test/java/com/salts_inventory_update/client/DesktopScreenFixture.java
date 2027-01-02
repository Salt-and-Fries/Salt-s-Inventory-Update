package com.salts_inventory_update.client;

import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import java.util.ArrayList;
import java.util.HashSet;
import net.minecraft.world.item.ItemStack;

/** Constructor-free desktop with the ordinary empty input, shelf and workspace state. */
final class DesktopScreenFixture {
    private DesktopScreenFixture() {}

    static InventoryDesktopScreen create() throws ReflectiveOperationException {
        var screen = HeadlessFixtures.uninitialized(InventoryDesktopScreen.class);
        set(screen, "shelves", new RecipeShelves());
        set(screen, "recipePin", new RecipeOptionPin<>());
        set(screen, "workspaceProtectedWindows", new HashSet<>());
        if (com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1")) {
            set(screen, "linkGroup", java.util.Set.of());
            set(screen, "popupPointerButtons", new HashSet<>());
            set(screen, "worldPointerButtons", new HashSet<>());
            set(screen, "suppressedPointerButtons", new HashSet<>());
            set(screen, "pressedCloseTargets", java.util.List.of());
        }
        set(screen, "windows", new ArrayList<>());
        set(screen, "sessions", new ArrayList<>());
        set(screen, "sharedCarried", ItemStack.EMPTY);
        return screen;
    }

    private static void set(InventoryDesktopScreen screen, String name, Object value) throws ReflectiveOperationException {
        var field = InventoryDesktopScreen.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(screen, value);
    }
}
