package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class MahouFixture {
    public static final String MENU = "mahoutsukai:mystic_code_inventory";
    public static final String CODE = "mahoutsukai:mystic_code";
    public static final String SPECIAL = "mahoutsukai:mystic_code_first_sorcery";
    public static final String SCROLL = "mahoutsukai:scroll_ascension";
    public static final String SCREEN = "stepsword.mahoutsukai.render.gui.MysticCodeInventoryGui";
    public static final List<String> EFFECTS = List.of("effect give @a minecraft:speed 120",
        "effect give @a mahoutsukai:ba_cooldown 120");

    private MahouFixture() {}

    public static void seed(ServerPlayer player, Function<String, Item> item) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item.apply(CODE)));
        player.getInventory().setItem(9, new ItemStack(Items.DIRT, 3));
        player.getInventory().setItem(10, new ItemStack(item.apply(SCROLL)));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean effects(Player player) {
        var active = player.getActiveEffects().stream().map(effect -> effect.getDescriptionId()).toList();
        return active.contains("effect.minecraft.speed") && active.contains("effect.mahoutsukai.ba_cooldown");
    }

    /** Forge copies the scroll capability through NBT when publishing both inventories. */
    public static boolean stableCopies(ItemStack source) {
        try {
            var scroll = Class.forName("stepsword.mahoutsukai.util.Utils").getMethod("getScrollMahou", ItemStack.class);
            var type = Class.forName("stepsword.mahoutsukai.capability.scrollmahou.IScrollMahou");
            var get = type.getMethod("getCasterName");
            var set = type.getMethod("setCasterName", String.class);
            if (source.isEmpty() || !ItemStack.matches(source, source.copy())) return false;
            for (String expected : new String[] { null, "", "Test Mage" }) {
                var stack = new ItemStack(source.getItem());
                if (expected != null) set.invoke(scroll.invoke(null, stack), expected);
                var copy = stack.copy();
                if (!ItemStack.matches(stack, copy)
                    || !java.util.Objects.equals(expected, get.invoke(scroll.invoke(null, copy)))) return false;
            }
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Mahou Tsukai scroll capability", failure);
        }
    }

    public static boolean dirt(Player player, AbstractContainerMenu menu, ItemStack carried, boolean held) {
        var source = player.getInventory().getItem(9);
        var stack = held ? carried : source;
        return stack.is(Items.DIRT) && stack.getCount() == 3 && (held ? source : carried).isEmpty()
            && !menu.getSlot(0).hasItem();
    }

    public static boolean balanced(AbstractContainerMenu menu, Player player, Item scroll, boolean inserted) {
        return menu.slots.size() == 39 && menu.getSlot(0).getItem().isEmpty() && menu.getSlot(1).getItem().isEmpty()
            && player.getInventory().getItem(9).is(Items.DIRT) && player.getInventory().getItem(9).getCount() == 3
            && player.getInventory().getItem(10).isEmpty()
            && (inserted ? menu.getSlot(2).getItem().is(scroll) && menu.getSlot(2).getItem().getCount() == 1
                         : menu.getSlot(2).getItem().isEmpty());
    }
}
