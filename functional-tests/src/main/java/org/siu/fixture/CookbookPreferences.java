package org.siu.fixture;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Inspect the publisher's own client preference and the server attachment behind it. */
public final class CookbookPreferences {
    private static final String PACKAGE = "net.blay09.mods.cookingforblockheads.";

    private CookbookPreferences() {}

    public static boolean applies(String label, String version) {
        return KitchenFixture.crafts(label) && (version.equals("1.21.1") || version.equals("26.1.2"));
    }

    public static boolean sorted(AbstractContainerMenu menu, boolean hunger) {
        try {
            var field = menu.getClass().getDeclaredField("currentSorting");
            field.setAccessible(true);
            var comparator = field.get(menu);
            var fallback = comparator.getClass().getDeclaredField("fallback");
            fallback.setAccessible(true);
            return fallback.get(comparator).getClass().getSimpleName().equals(hunger ? "ComparatorHunger" : "ComparatorName");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read active Cooking sort", failure);
        }
    }

    public static boolean starred(Player player, AbstractContainerMenu menu, boolean expected) {
        try {
            var client = Class.forName(PACKAGE + "client.CookingForBlockheadsClient");
            boolean favorite = (boolean) client.getMethod("isFavoriteItem", ItemStack.class)
                    .invoke(null, new ItemStack(Items.BREAD));
            return favorite == expected && !KitchenFixture.selected(menu, "cookbook-table")
                    && untouched(player) && menu.getCarried().isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read favorite bread", failure);
        }
    }

    private static boolean untouched(Player player) {
        return player.getInventory().countItem(Items.WHEAT) == 6 && player.getInventory().countItem(Items.BREAD) == 0
                && player.inventoryMenu.getCarried().isEmpty() && player.containerMenu.getCarried().isEmpty();
    }

    public static boolean saved(ServerPlayer player, String version, boolean favorite) {
        try {
            boolean classic = version.equals("1.21.1");
            var balm = Class.forName(classic ? "net.blay09.mods.balm.api.Balm" : "net.blay09.mods.balm.Balm");
            var hooks = balm.getMethod("hooks");
            var data = hooks.getReturnType().getMethod("getPersistentData", Player.class).invoke(hooks.invoke(null), player);
            var compound = data.getClass().getMethod(classic ? "getCompound" : "getCompoundOrEmpty", String.class);
            var favorites = compound.invoke(compound.invoke(data, "CookingForBlockheads"), "FavoriteItemIds");
            boolean bread = (boolean) favorites.getClass().getMethod("contains", String.class).invoke(favorites, "minecraft:bread");
            if (bread != favorite || !untouched(player)) return false;
            // 1.21.1 keeps the selected comparator only for the life of the current screen.
            if (classic) return true;
            var field = Class.forName(PACKAGE + "platform.attachment.ModDataAttachments").getField("preferences");
            var preferences = field.getType().getMethod("get", Player.class).invoke(field.get(null), player);
            return preferences != null && preferences.getClass().getMethod("kitchenSortOrder").invoke(preferences)
                    .toString().equals("cookingforblockheads:" + (favorite ? "hunger" : "name"));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect saved Cooking preferences", failure);
        }
    }
}
