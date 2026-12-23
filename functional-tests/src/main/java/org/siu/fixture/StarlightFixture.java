package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** A real storage slot for each of the original machine and storage configurations. */
public enum StarlightFixture {
    CRATE("crate", "golem_steel_crate", "crate", 36, 0),
    CATALYST("catalyst", "crystalborn_catalyst", "crystalborn_catalyst", 15, 1),
    FURNACE("alloy", "alloy_furnace", "alloy_furnace", 14, 0),
    WAXED("waxed", "waxed_alloy_furnace", "alloy_furnace", 14, 0),
    OXIDIZED("oxidized", "oxidized_alloy_furnace", "alloy_furnace", 14, 0);

    public final String label;
    public final String block;
    public final String menu;
    public final int owned;
    public final int cell;

    StarlightFixture(String label, String block, String menu, int owned, int cell) {
        this.label = "starlight-" + label;
        this.block = "eternal_starlight:" + block;
        this.menu = "eternal_starlight:" + menu;
        this.owned = owned;
        this.cell = cell;
    }

    public static StarlightFixture find(String id) {
        for (var fixture : values()) if (fixture.block.equals(id)) return fixture;
        throw new IllegalArgumentException("Unexpected Starlight block " + id);
    }

    public void seed(Container container) {
        container.setItem(cell, new ItemStack(Items.RAW_IRON, 7));
    }

    public void check(AbstractContainerMenu current, ItemStack cursor, boolean held) {
        var stack = current.getSlot(cell).getItem();
        var sample = held ? cursor : stack;
        if (current.slots.size() != owned + 36 || !sample.is(Items.RAW_IRON) || sample.getCount() != 7
                || !(held ? stack : cursor).isEmpty()) throw new IllegalStateException("Starlight balance failed " + label);
    }

    public static int openers(Level level, BlockPos pos) {
        var crate = level.getBlockEntity(pos);
        try {
            var field = crate.getClass().getDeclaredField("openersCounter");
            field.setAccessible(true);
            return (int) field.getType().getMethod("getOpenerCount").invoke(field.get(crate));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read physical crate opener count", failure);
        }
    }
}
