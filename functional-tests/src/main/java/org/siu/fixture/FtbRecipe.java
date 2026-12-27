package org.siu.fixture;

import java.util.Locale;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Dynamic FTB Quests rewards and JEI Extras' replacement ExtendedAE categories. */
public enum FtbRecipe {
    LOOT_CRATE("ftb-crate", "LootCrateCategory", "minecraft:echo_shard"),
    QUEST("ftb-reward", "QuestCategory", "minecraft:heart_of_the_sea"),
    CRYSTAL_FIXER("ae2-jei-fixer", "CrystalFixerRecipeCategory", "ae2:flawless_budding_quartz", 97, 19),
    CIRCUIT_CUTTER("ae2-jei-cutter", "CircuitCutterRecipeCategory", "ae2:printed_logic_processor", 66, 5),
    CRYSTAL_ASSEMBLER("ae2-jei-assembler", "AssemblerRecipeCategory", "extendedae:active_formation_plane", 107, 21);

    private static final String PACKAGE = "dev.ftb.mods.ftbxmodcompat.ftbquests.jei.";
    public static final List<FtbRecipe> REWARDS = List.of(LOOT_CRATE, QUEST);
    public static final List<FtbRecipe> EXTENDED = List.of(CRYSTAL_FIXER, CIRCUIT_CUTTER, CRYSTAL_ASSEMBLER);
    public static final int SLOT = 10;
    static final long EXPEDITION = 0x6156500000000002L;
    public final String label;
    public final String category;
    public final String owner;
    public final String source;
    private final int outputX, outputY;

    FtbRecipe(String label, String page, String source) {
        this(label, page, source, -1, -1);
    }

    FtbRecipe(String label, String page, String source, int x, int y) {
        this.label = label;
        this.source = source;
        outputX = x;
        outputY = y;
        owner = (output() ? "dev.ftb.mods.ftbjeiextras.extendedae." : PACKAGE) + page;
        category = (output() ? "extendedae:" : "ftbquests:") + name().toLowerCase(Locale.ROOT);
    }

    public boolean output() { return outputX >= 0; }
    public int x(int width) { return output() ? outputX + 8 : width / 2; }
    public int y() { return output() ? outputY + 8 : 10; }

    public static final class Sample {
        private final Item item;
        private ItemStack previous;

        public Sample(Item item) { this.item = item; }

        public void seed(Player player) {
            previous = player.getInventory().getItem(SLOT);
            player.getInventory().setItem(SLOT, new ItemStack(item));
            player.inventoryMenu.broadcastFullState();
        }

        public boolean retained(Player player) {
            var stack = player.getInventory().getItem(SLOT);
            return player.containerMenu == player.inventoryMenu && stack.is(item) && stack.getCount() == 1
                    && player.inventoryMenu.getCarried().isEmpty();
        }

        public boolean restore(Player player) {
            if (!retained(player)) return false;
            player.getInventory().setItem(SLOT, previous);
            player.inventoryMenu.broadcastFullState();
            return true;
        }
    }

    public void select(Screen screen) {
        if (output()) JeiLookup.select(screen, owner, "TYPE");
        else JeiLookup.select(screen, PACKAGE + "JEIRecipeTypes", name());
    }

    public static boolean viewed(Object screen, String version) {
        if (!PackOverlays.questScreen(screen, version)) return false;
        try {
            var gui = screen.getClass().getMethod("getGui").invoke(screen);
            var quest = gui.getClass().getMethod("getViewedQuest").invoke(gui);
            return quest != null && quest.getClass().getField("id").getLong(quest) == EXPEDITION;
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
