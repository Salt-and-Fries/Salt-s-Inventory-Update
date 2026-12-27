package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Four sets of ingredients for the first entry in the publisher's recipe list. */
public record SolderingStock(Item plate, Item gate, int cost, boolean search) {
    public static SolderingStock first(String version, Function<String, Item> item) {
        // More Red 4.0.0.4 lists the two-input gate first.
        boolean old = version.equals("1.20.1");
        return new SolderingStock(item.apply("morered:stone_plate"),
                item.apply(old ? "morered:and_2_gate" : "morered:and_gate"), old ? 4 : 5,
                !old && !version.equals("1.21.1"));
    }

    public int row() { return search ? 39 : 27; }

    public void supply(Player player) {
        player.getInventory().setItem(9, new ItemStack(plate, 4));
        player.getInventory().setItem(10, new ItemStack(Items.REDSTONE, 20));
        player.containerMenu.broadcastChanges();
    }

    public boolean payment(Player player, int crafted) {
        var plates = player.getInventory().getItem(9);
        var dust = player.getInventory().getItem(10);
        return (crafted == 4 ? plates.isEmpty() : plates.is(plate) && plates.getCount() == 4 - crafted)
                && (cost * crafted == 20 ? dust.isEmpty() : dust.is(Items.REDSTONE) && dust.getCount() == 20 - cost * crafted);
    }

    public boolean complete(Player player, AbstractContainerMenu menu, ItemStack cursor) {
        return payment(player, 4) && player.getInventory().countItem(gate) == 4
                && cursor.isEmpty() && !menu.getSlot(0).hasItem();
    }
}
