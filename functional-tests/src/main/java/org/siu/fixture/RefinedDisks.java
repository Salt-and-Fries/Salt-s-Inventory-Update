package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Empty disks travel from the Elite machine's input to its output before Shift returns them. */
public final class RefinedDisks {
    public static boolean applies(String label) {
        return label.equals("rs-cable-elite_disk_interface") || label.equals("rs-classic-cable-elite_disk_manipulator");
    }

    private final List<Item> disks;
    private List<ItemStack> originals;

    public RefinedDisks(String version, boolean extras, Function<String, Item> lookup) {
        var basic = lookup.apply("refinedstorage:1k_storage_disk");
        disks = extras ? List.of(basic,
                lookup.apply(version.equals("1.20.1") ? "extradisks:256k_storage_disk" : "extradisks:256k_item_storage_disk"),
                lookup.apply(version.equals("26.1.2") ? "extrastorage:256k_item_storage_disk" : "extrastorage:disk_256k"))
                : List.of(basic);
    }

    public int size() { return disks.size(); }

    public void equip(ServerPlayer player) {
        for (int i = 0; i < size(); i++) {
            if (!player.getInventory().getItem(9 + i).isEmpty()) throw new IllegalStateException("Occupied disk source");
            player.getInventory().setItem(9 + i, new ItemStack(disks.get(i)));
        }
        player.inventoryMenu.broadcastChanges();
    }

    public boolean ready(Player player) {
        for (int i = 0; i < size(); i++)
            if (!player.getInventory().getItem(9 + i).is(disks.get(i))) return false;
        return true;
    }

    public boolean holding(ItemStack stack, int i) {
        return stack.is(disks.get(i)) && stack.getCount() == 1;
    }

    public static Slot input(AbstractContainerMenu menu, ItemStack disk) {
        // The left column shares x=44 with player slots, hidden when Inventory detaches.
        return menu.slots.stream().filter(s -> !(s.container instanceof Inventory))
                .filter(s -> s.x == 44 && s.y >= 57 && !s.hasItem() && s.mayPlace(disk)).findFirst().orElseThrow();
    }

    public Slot output(AbstractContainerMenu menu, int i) {
        return menu.slots.stream().filter(s -> !(s.container instanceof Inventory))
                .filter(s -> s.x >= 116 && holding(s.getItem(), i)).findFirst().orElseThrow();
    }

    public boolean moved(Player player, AbstractContainerMenu menu, int i, boolean returned) {
        int count = 0;
        for (var slot : menu.slots) {
            if (slot.container == player.getInventory() || !slot.getItem().is(disks.get(i))) continue;
            if (slot.x < 116) return false;
            count += slot.getItem().getCount();
        }
        return count == (returned ? 0 : 1) && player.getInventory().countItem(disks.get(i)) == (returned ? 1 : 0);
    }

    public boolean verify(ServerPlayer player, AbstractContainerMenu menu, boolean returned) {
        if (!menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()) return false;
        for (int i = 0; i < size(); i++) if (!moved(player, menu, i, returned)) return false;
        if (!returned) {
            originals = java.util.stream.IntStream.range(0, size()).mapToObj(i -> output(menu, i).getItem().copy()).toList();
        } else {
            for (var disk : originals) {
                boolean found = false;
                for (int slot = 0; slot < 36; slot++)
                    if (ItemStack.matches(disk, player.getInventory().getItem(slot))) found = true;
                if (!found) return false;
            }
        }
        return true;
    }
}
