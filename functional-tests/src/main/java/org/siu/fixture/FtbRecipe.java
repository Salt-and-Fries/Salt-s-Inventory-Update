package org.siu.fixture;

import java.util.Locale;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Look up real rewards through XMod Compat's dynamic JEI categories. */
public enum FtbRecipe {
    LOOT_CRATE("ftb-crate", "LootCrateCategory", Items.ECHO_SHARD),
    QUEST("ftb-reward", "QuestCategory", Items.HEART_OF_THE_SEA);

    private static final String PACKAGE = "dev.ftb.mods.ftbxmodcompat.ftbquests.jei.";
    public static final int SLOT = 10;
    public final String label;
    public final String category;
    public final String owner;
    private final Item item;

    FtbRecipe(String label, String page, Item item) {
        this.label = label;
        this.item = item;
        owner = PACKAGE + page;
        category = "ftbquests:" + name().toLowerCase(Locale.ROOT);
    }

    public void seed(Player player) {
        player.getInventory().setItem(SLOT, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
    }

    public boolean retained(Player player) {
        var stack = player.getInventory().getItem(SLOT);
        return player.containerMenu == player.inventoryMenu && stack.is(item) && stack.getCount() == 1
                && player.inventoryMenu.getCarried().isEmpty();
    }

    public void select(Screen screen) {
        JeiLookup.select(screen, PACKAGE + "JEIRecipeTypes", name());
    }

    public static boolean viewed(Object screen) {
        if (!PackOverlays.questScreen(screen)) return false;
        try {
            var gui = screen.getClass().getMethod("getGui").invoke(screen);
            var quest = gui.getClass().getMethod("getViewedQuest").invoke(gui);
            return quest != null && quest.getClass().getField("id").getLong(quest) == 0x6156500000000002L;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the open FTB quest", failure);
        }
    }

    public static void closeQuest(Screen screen, String version) {
        try {
            var gui = screen.getClass().getMethod("getGui").invoke(screen);
            gui.getClass().getMethod("closeQuest").invoke(gui);
            CreativeInput.tap(screen, 256, CreativeInput.classic(version));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot leave the FTB reward quest", failure);
        }
    }
}
