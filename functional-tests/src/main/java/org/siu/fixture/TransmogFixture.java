package org.siu.fixture;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Both observers craft the identical appearance through the upstream menu. */
public final class TransmogFixture {
    private TransmogFixture() {}

    public static void seed(Player player) {
        var inventory = player.getInventory();
        inventory.setItem(9, new ItemStack(Items.DIAMOND_HELMET));
        inventory.setItem(10, new ItemStack(Items.GOLDEN_HELMET));
        inventory.setItem(11, new ItemStack(Items.AMETHYST_SHARD));
        player.inventoryMenu.broadcastChanges();
    }

    public static boolean transformed(ItemStack stack) {
        if (!stack.is(Items.DIAMOND_HELMET) || stack.getCount() != 1) return false;
        try {
            var type = Class.forName("com.hidoni.transmog.TransmogUtils");
            var appearance = (ItemStack) type.getMethod("getAppearanceItemStack", ItemStack.class, boolean.class)
                .invoke(null, stack, false);
            return appearance.is(Items.GOLDEN_HELMET);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Transmog appearance", failure);
        }
    }

    private static int fuel(AbstractContainerMenu menu) {
        try {
            return (int) menu.getClass().getMethod("getFuel").invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Transmog fuel", failure);
        }
    }

    public static boolean state(AbstractContainerMenu menu, Player owner, boolean crafted, boolean returned) {
        return fuel(menu) == (crafted ? 2 : 3) && menu.getCarried().isEmpty()
            && menu.getSlot(0).hasItem() == !crafted && !menu.getSlot(2).hasItem()
            && menu.getSlot(1).getItem().is(Items.GOLDEN_HELMET) == !returned
            && owner.getInventory().getItem(10).is(Items.GOLDEN_HELMET) == returned
            && owner.getInventory().getItem(11).isEmpty() && menu.getSlot(3).hasItem() == !crafted
            && transformed(crafted ? owner.getInventory().getItem(9) : menu.getSlot(3).getItem());
    }

    private static boolean original(ItemStack stack) {
        if (!stack.is(Items.DIAMOND_HELMET) || stack.getCount() != 1) return false;
        try {
            var type = Class.forName("com.hidoni.transmog.TransmogUtils");
            return !(boolean) type.getMethod("isItemStackTransmogged", ItemStack.class).invoke(null, stack);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect removed appearance", failure);
        }
    }

    /** An empty appearance slot removes the transformation using one remaining charge. */
    public static boolean removal(AbstractContainerMenu menu, Player owner, boolean delivered) {
        if (fuel(menu) != (delivered ? 1 : 2) || !menu.getCarried().isEmpty()
                || !owner.inventoryMenu.getCarried().isEmpty() || owner.inventoryMenu.getSlot(5).hasItem()
                || menu.getSlot(1).hasItem() || menu.getSlot(2).hasItem()) return false;
        int diamond = 0, gold = 0;
        for (int i = 0; i < 36; i++) {
            var stack = owner.getInventory().getItem(i);
            if (stack.is(Items.GOLDEN_HELMET)) gold += stack.getCount();
            if (stack.is(Items.DIAMOND_HELMET)) {
                if (!original(stack)) return false;
                diamond++;
            }
        }
        if (gold != 1 || diamond != (delivered ? 1 : 0)) return false;
        return delivered ? !menu.getSlot(0).hasItem() && !menu.getSlot(3).hasItem()
                : transformed(menu.getSlot(0).getItem()) && original(menu.getSlot(3).getItem());
    }

    public static boolean equipped(Player owner, boolean worn) {
        var inventory = owner.inventoryMenu;
        return inventory.getCarried().isEmpty() && transformed(inventory.getSlot(worn ? 5 : 9).getItem())
            && !inventory.getSlot(worn ? 9 : 5).hasItem() && inventory.getSlot(10).getItem().is(Items.GOLDEN_HELMET);
    }

    public static void mode(String name) {
        try {
            var setting = Class.forName("com.hidoni.transmog.config.Config").getField("renderOption");
            setting.set(null, setting.getType().getField(name).get(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot change Transmog render mode", failure);
        }
    }
}
