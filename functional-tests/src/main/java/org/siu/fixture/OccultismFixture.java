package org.siu.fixture;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Exercise real machine output slots and Occultism's custom server-side repair recipes. */
public enum OccultismFixture {
    MINER("miner", "dimensional_mineshaft", "occultism:otherworld_miner", "common.container.DimensionalMineshaftContainer", 10),
    BATTLE("battle", "dimensional_battlefield", "occultism:otherworld_butcher", "common.container.DimensionalBattlefieldContainer", 28),
    ANVIL("anvil", "iesnium_anvil", "minecraft:anvil", "client.gui.IesniumAnvilMenu", 3),
    GRIND("grind", "spirit_grindstone", "minecraft:grindstone", "client.gui.SpiritGrindstoneMenu", 3);

    public final String label, block, menu, owner;
    public final int slots, output;
    public final boolean machine;

    OccultismFixture(String label, String block, String menu, String owner, int slots) {
        this.label = "occult-" + label;
        this.block = "occultism:" + block;
        this.menu = menu;
        this.owner = "com.klikli_dev.occultism." + owner;
        this.slots = slots;
        this.machine = slots > 3;
        this.output = machine ? 0 : 2;
    }

    public static OccultismFixture find(String id) {
        for (var fixture : values()) if (fixture.block.equals(id)) return fixture;
        throw new IllegalArgumentException(id);
    }

    private static ItemStack tool() {
        var pick = new ItemStack(Items.IRON_PICKAXE);
        pick.setDamageValue(150);
        return pick;
    }

    public void seed(ServerPlayer player, AbstractContainerMenu menu) {
        if (!menu.getClass().getName().equals(owner)) throw new IllegalStateException("Missing native owner " + owner);
        if (machine) {
            menu.getSlot(0).set(new ItemStack(Items.EMERALD, 7));
        } else {
            if (this == ANVIL) player.giveExperienceLevels(20);
            menu.getSlot(0).set(tool());
            menu.getSlot(1).set(this == ANVIL ? new ItemStack(Items.IRON_INGOT) : tool());
        }
        menu.broadcastChanges();
        if (!ready(menu)) throw new IllegalStateException("Missing native " + label + " output " + menu.getSlot(output).getItem());
    }

    public boolean matches(ItemStack item) {
        if (machine) return item.is(Items.EMERALD) && item.getCount() == 7;
        return item.is(Items.IRON_PICKAXE) && item.getCount() == 1 && item.getDamageValue() < 150;
    }

    public boolean ready(AbstractContainerMenu menu) {
        return matches(menu.getSlot(output).getItem());
    }

    public boolean transferred(ServerPlayer player, AbstractContainerMenu menu) {
        if (!player.inventoryMenu.getCarried().isEmpty() || !menu.getCarried().isEmpty()
                || menu.getSlot(output).hasItem() || (!machine && (menu.getSlot(0).hasItem() || menu.getSlot(1).hasItem())))
            return false;
        int count = 0;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (!stack.isEmpty()) {
                if (!matches(stack)) return false;
                count++;
            }
        }
        return count == 1;
    }

    public boolean consumed(AbstractContainerMenu menu, ItemStack carried) {
        return matches(carried) && !menu.getSlot(output).hasItem()
            && (machine || (!menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem()));
    }
}
