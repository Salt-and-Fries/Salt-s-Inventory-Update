package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Use a powered grid and original booster slot on both the standalone and desktop clients. */
public final class AeNetworkFixture {
    private AeNetworkFixture() {}

    public static final String RADIO = "ae2:wireless_access_point";
    public static final String ANALYSER = "ae2netanalyser:network_analyser";
    public static final String PROFILER = "ae2netanalyser:tick_analyser";
    private static final String GUI = "com.glodblock.github.ae2netanalyser.client.gui.";

    public static final List<Card> CARDS = List.of(new Card("infinity_card", 9), new Card("dimension_card", 10));

    public static void prepare(MinecraftServer server, ServerPlayer player, BlockPos access, Function<String, Item> lookup,
                               String version) {
        WirelessTerminalFixture.createGrid(server, access, lookup);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        for (var card : CARDS) player.getInventory().setItem(card.index, new ItemStack(lookup.apply(card.id())));
        if (AeStickFixture.available(version))
            player.getInventory().setItem(AeStickFixture.SOURCE, new ItemStack(lookup.apply(AeStickFixture.ITEM)));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean nativeScreen(Object screen, String name) {
        String expected = switch (name) {
            case "ae2-analyser", "ae2-color-return" -> "GuiAnalyser";
            case "ae2-profiler" -> "GuiProfiler";
            case "ae2-color" -> "sub.GuiColorConfig";
            default -> throw new IllegalArgumentException(name);
        };
        return screen != null && screen.getClass().getName().equals(GUI + expected);
    }

    public static Slot booster(AbstractContainerMenu menu) {
        try {
            var field = menu.getClass().getDeclaredField("boosterSlot");
            field.setAccessible(true);
            return (Slot) field.get(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing radio booster slot", failure);
        }
    }

    public record Card(String item, int index) {
        public String id() { return "aeinfinitybooster:" + item; }
        public String label(boolean install) { return "ae2-radio-" + item + (install ? "-install" : "-remove"); }

        public boolean matches(AbstractContainerMenu menu, Item expected, boolean installed) {
            var stack = booster(menu).getItem();
            try {
                long range = (long) menu.getClass().getMethod("getRange").invoke(menu);
                long drain = (long) menu.getClass().getMethod("getDrain").invoke(menu);
                return drain > 0 && (installed
                        ? stack.is(expected) && stack.getCount() == 1 && range == Long.MAX_VALUE
                        : stack.isEmpty() && range > 0 && range < Long.MAX_VALUE);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read wireless range and drain", failure);
            }
        }
    }
}
