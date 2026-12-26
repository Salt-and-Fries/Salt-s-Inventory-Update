package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Real pack block uses. Each block must support pickup and return in the same menu. */
public enum FurnitureFixture {
    // Both packs use the vanilla chest. Fabric's FurniturekEntity creates
    // mcwfurnitures:furnitures, a separate menu with the same 27 cells.
    MACAW("macaw", "mcwfurnitures:oak_drawer_counter", "minecraft:generic_9x3"),
    DRAWER("handcrafted", "handcrafted:oak_drawer", "minecraft:generic_9x3"),
    OVEN("oven", "handcrafted:oven", "minecraft:smoker"),
    CABINET("cabinet", "storagedelight:glass_oak_cabinet", "minecraft:generic_9x3"),
    DELIGHT("delight", "storagedelight:oak_drawer", "minecraft:generic_9x3"),
    MAILBOX("oak_mail_box", 1),
    DESK("oak_drawer", 1),
    KITCHEN_DRAWER("oak_kitchen_drawer", 1),
    COOLER("red_cooler", 1),
    CRATE("oak_crate", 3),
    FRIDGE("light_fridge", 3),
    STORAGE_CABINET("oak_storage_cabinet", 3),
    KITCHEN_CABINET("oak_kitchen_storage_cabinet", 3);

    public final String label;
    public final String block;
    public final String menu;

    FurnitureFixture(String name, String block, String menu) {
        this.label = "furniture-" + name;
        this.block = block;
        this.menu = menu;
    }

    FurnitureFixture(String block, int rows) {
        this(block, WorkshopFixture.MOD + block, "minecraft:generic_9x" + rows);
    }

    public boolean refurbished() {
        return block.startsWith(WorkshopFixture.MOD);
    }

    public int count() {
        return this == MAILBOX ? 1 : 32;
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

    public static boolean door(Level level, BlockPos pos, boolean open) {
        return level.getBlockState(pos).getValue(BlockStateProperties.OPEN) == open;
    }

    public static boolean cabinet(Level level, BlockPos pos, boolean open, boolean emptied) {
        return door(level, pos, open) && StorageOpeners.count(level, pos) == (open ? 1 : 0)
                && level.getBlockEntity(pos) instanceof Container container
                && container.getContainerSize() == 27
                && (emptied ? container.isEmpty() : DELIGHT.matches(container.getItem(0)));
    }

    public boolean matches(ItemStack stack) {
        if (stack.getCount() != count()) return false;
        if (this == MAILBOX) return stack.getItem().getClass().getName()
            .equals("com.mrcrayfish.furniture.refurbished.item.PackageItem");
        return stack.is(this == OVEN ? Items.BEEF : Items.DIRT);
    }

    public void assertServer(AbstractContainerMenu menu, ItemStack cursor, boolean held) {
        var slot = menu.getSlot(0).getItem();
        int expected = this == OVEN ? 39 : this.menu.equals("minecraft:generic_9x1") ? 45 : 63;
        if (menu.slots.size() != expected
                || !(held ? matches(cursor) && slot.isEmpty() : matches(slot) && cursor.isEmpty()))
            throw new IllegalStateException("Incorrect menu size or stack balance at " + block);
    }
}
