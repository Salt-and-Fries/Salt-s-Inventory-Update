package org.siu.fixture;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;

/** Check published block state and the rod's real accessory inventory. */
public final class EquipmentFixture {
    public static final String TACKLE = "aquaculture:tackle_box";
    public static final String HOOK = "aquaculture:iron_hook";
    public static final String TANK = "dimstorage:dimensional_tank";
    public static final String CHEST = "dimstorage:dimensional_chest";
    public static final String TABLET = "dimstorage:dimensional_tablet";

    private EquipmentFixture() {}

    public static boolean attached(AbstractContainerMenu menu, Player player, Item item) {
        return menu.getSlot(0).hasItem() && menu.getSlot(1).isActive() && menu.getSlot(1).getItem().is(item)
                && menu.getSlot(1).getItem().getCount() == 1 && player.getInventory().getItem(10).isEmpty()
                && menu.getCarried().isEmpty();
    }

    public static boolean configured(AbstractContainerMenu menu, boolean tank) {
        try {
            var owner = menu.getClass().getField("owner").get(menu);
            if (tank) return owner.getClass().getField("autoEject").getBoolean(owner);
            var frequency = owner.getClass().getMethod("getFrequency").invoke(owner);
            return (boolean) frequency.getClass().getMethod("hasOwner").invoke(frequency);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read dimensional device settings", failure);
        }
    }
}
