package org.siu.fixture;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** One real research entry is enough to distinguish a learned paper from ordinary storage. */
public final class AstralFixture {
    private static final String MOD = "hellfirepvp.astralsorcery.";
    public static final String TOME = "astralsorcery:tome";
    public static final String PAPER = "astralsorcery:constellation_paper";
    public static final String PAGES = "astralsorcery:tome_papers";
    public static final List<String> TIERS = List.of("illumination", "resonance", "luminance", "radiance");
    public static final int FIRST = 36;

    private AstralFixture() {}

    public static void learn(ServerPlayer player, Item tome) {
        try {
            var holder = Class.forName(MOD + "common.lib.ConstellationsAS").getField("AEVITAS").get(null);
            Class.forName(MOD + "common.research.ResearchHelper")
                .getMethod("memorizeConstellation", ServerPlayer.class,
                        Class.forName(MOD + "common.constellation.BaseConstellation"))
                .invoke(null, player, ((Supplier<?>) holder).get());
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot teach the Aevitas paper", error);
        }
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tome));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean reader(Object screen, boolean paper) {
        if (screen == null) return false;
        String root = MOD + "client.screen.";
        String name = screen.getClass().getName();
        return paper ? name.equals(root + "ScreenConstellationPaper") : name.startsWith(root + "tome.Tome");
    }

    public static boolean learned(AbstractContainerMenu menu, Item paper) {
        return menu.slots.size() == FIRST + 1 && menu.getSlot(FIRST).getItem().is(paper)
                && menu.getSlot(FIRST).getClass().getName().equals(MOD + "common.container.slot.ConstellationPaperSlot");
    }

    public static void holdPaper(ServerPlayer player, Item paper) {
        var inventory = player.getInventory();
        var sample = inventory.getItem(9);
        if (!sample.is(paper) || sample.getCount() != 1) throw new IllegalStateException("Missing learned paper");
        inventory.setItem(9, player.getMainHandItem());
        player.setItemInHand(InteractionHand.MAIN_HAND, sample);
        player.inventoryMenu.broadcastFullState();
    }

    public static void materials(ServerPlayer player) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.IRON_INGOT, 3));
        player.inventoryMenu.broadcastFullState();
    }

    public static int slots(String name) {
        return switch (name) {
            case "astral-illumination" -> 45;
            case "astral-resonance" -> 53;
            case "astral-luminance", "astral-radiance" -> 70;
            default -> throw new IllegalArgumentException(name);
        };
    }

    public static boolean three(ItemStack stack) {
        return stack.is(Items.IRON_INGOT) && stack.getCount() == 3;
    }

    public static boolean state(ServerPlayer player, AbstractContainerMenu menu, boolean inserted) {
        var inventory = player.getInventory().getItem(9);
        var grid = menu.getSlot(FIRST).getItem();
        return (inserted ? three(grid) && inventory.isEmpty() : three(inventory) && grid.isEmpty())
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }
}
