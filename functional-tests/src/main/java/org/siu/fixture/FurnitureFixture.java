package org.siu.fixture;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Real pack block uses. Each block must support pickup and return in the same menu. */
public enum FurnitureFixture {
    // Both packs use the vanilla chest. Fabric's FurniturekEntity creates
    // mcwfurnitures:furnitures, a separate menu with the same 27 cells.
    MACAW("macaw", "mcwfurnitures:oak_drawer_counter", "minecraft:generic_9x3"),
    DRAWER("handcrafted", "handcrafted:oak_drawer", "minecraft:generic_9x3"),
    OVEN("oven", "handcrafted:oven", "minecraft:smoker"),
    CABINET("cabinet", "storagedelight:glass_oak_cabinet", "minecraft:generic_9x3"),
    DELIGHT("delight", "storagedelight:oak_drawer", "minecraft:generic_9x3");

    public final String label;
    public final String block;
    public final String menu;

    FurnitureFixture(String name, String block, String menu) {
        this.label = "furniture-" + name;
        this.block = block;
        this.menu = menu;
    }

    public static FurnitureFixture forLabel(String label) {
        if (label.equals("furniture-macaw-drawer") || label.equals("furniture-macaw-cupboard")) return MACAW;
        if (label.startsWith("furniture-delight-")) return DELIGHT;
        for (var fixture : values()) if (fixture.label.equals(label)) return fixture;
        throw new IllegalArgumentException(label);
    }

    public static ItemStack sample(String id) {
        return new ItemStack(OVEN.block.equals(id) ? Items.BEEF : Items.DIRT, 32);
    }

    public boolean matches(ItemStack stack) {
        return stack.getCount() == 32 && stack.is(this == OVEN ? Items.BEEF : Items.DIRT);
    }

    public void assertServer(AbstractContainerMenu menu, ItemStack cursor, boolean held) {
        var slot = menu.getSlot(0).getItem();
        if (menu.slots.size() != (this == OVEN ? 39 : 63)
                || !(held ? matches(cursor) && slot.isEmpty() : matches(slot) && cursor.isEmpty()))
            throw new IllegalStateException("Incorrect menu size or stack balance at " + block);
    }
}
