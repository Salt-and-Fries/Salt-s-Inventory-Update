package org.siu.fixture;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Only the equipped station is available when V is pressed. */
public final class PortableCrafting {
    public static final String ID = "crafting_on_a_stick:crafting_table";
    public static final CurioGear GEAR = new CurioGear("crafting_on_a_stick", 0);

    private PortableCrafting() {}

    public static void equip(ServerPlayer player, Item item) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE, 7));
        GEAR.exchange(player);
    }

    public static boolean ready(Player player, Item item) {
        return player.getMainHandItem().isEmpty() && player.getInventory().getItem(9).getCount() == 7
                && GEAR.equipped(player).is(item);
    }

    public static void unequip(ServerPlayer player) {
        // The Forge grid returns loose ingredients to the first empty hotbar cell on close.
        var held = player.getMainHandItem();
        if (!held.isEmpty()) {
            if (!held.is(Items.COBBLESTONE) || held.getCount() != 7 || !player.getInventory().getItem(9).isEmpty())
                throw new IllegalStateException("Unexpected hand contents after closing portable crafting");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.getInventory().setItem(9, held);
        }
        GEAR.exchange(player);
    }

    public static boolean filled(AbstractContainerMenu menu) {
        var stack = menu.getSlot(5).getItem();
        return stack.is(Items.COBBLESTONE) && stack.getCount() == 7 && menu.getCarried().isEmpty();
    }

    public static boolean saved(Player player, Item item, boolean legacy) {
        var equipped = GEAR.equipped(player);
        return equipped.is(item) && ItemStack.matches(equipped, new ItemStack(item)) == legacy
                && player.getInventory().countItem(Items.COBBLESTONE) == (legacy ? 7 : 0);
    }

    public static void anvil(ServerPlayer player, Item station) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(station));
        player.getInventory().setItem(9, new ItemStack(Items.IRON_SWORD));
        player.giveExperienceLevels(10 - player.experienceLevel);
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean renamed(ItemStack stack) {
        return stack.is(Items.IRON_SWORD) && stack.getHoverName().getString().contains("x");
    }

    /** Keep the seed and native result take in the same task so unrelated player ticks cannot use the draw. */
    public static void wear(ServerPlayer player, AbstractContainerMenu menu) {
        if (!(menu instanceof AnvilMenu anvil) || !anvil.stillValid(player)
                || !renamed(menu.getSlot(2).getItem()) || !menu.getSlot(2).mayPickup(player))
            throw new IllegalStateException("Portable anvil output was not authorized");
        player.getRandom().setSeed(4096L);
        if (!renamed(anvil.quickMoveStack(player, 2))) throw new IllegalStateException("Missing renamed output");
        anvil.broadcastChanges();
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean anvilResult(Player player, Item undamaged, Item chipped, boolean lastUse) {
        var held = player.getMainHandItem();
        return (lastUse ? held.isEmpty() : held.is(undamaged) || held.is(chipped)) && paid(player);
    }

    public static boolean paid(Player player) {
        if (player.experienceLevel != 9 || !player.inventoryMenu.getCarried().isEmpty()) return false;
        var inventory = player.getInventory();
        if (inventory.countItem(Items.IRON_SWORD) != 1) return false;
        for (int i = 0; i < inventory.getContainerSize(); ++i)
            if (renamed(inventory.getItem(i))) return true;
        return false;
    }
}
