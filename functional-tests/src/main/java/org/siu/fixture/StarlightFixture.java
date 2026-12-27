package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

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

    public boolean process() { return this == CATALYST || this == FURNACE; }

    /** Leave the fuel in the player inventory. The only trigger is a real quick transfer. */
    public void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, AbstractContainerMenu menu,
                        Function<String, Item> item) {
        check(menu, menu.getCarried(), false);
        player.getInventory().clearContent();
        if (this == CATALYST) {
            player.getInventory().setItem(9, new ItemStack(item.apply("eternal_starlight:red_starlight_crystal_shard"), 3));
            level.setBlockAndUpdate(pos.east(), Block.byItem(item.apply("minecraft:redstone_block")).defaultBlockState());
        } else {
            // iron_from_raw_materials consumes one of the seven original ore items and one in another slot.
            menu.getSlot(1).set(new ItemStack(Items.RAW_IRON));
            menu.getSlot(2).set(new ItemStack(item.apply("eternal_starlight:saltpeter_powder")));
            player.getInventory().setItem(10, new ItemStack(item.apply("minecraft:blue_ice")));
            player.getInventory().setItem(9, new ItemStack(Items.COAL));
        }
        player.inventoryMenu.broadcastFullState();
    }

    private static boolean blueIce(ItemStack stack) {
        return !stack.isEmpty() && "minecraft:blue_ice".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    public static boolean cooled(AbstractContainerMenu menu) {
        var ice = menu.getSlot(10).getItem();
        return ice.getCount() == 1 && blueIce(ice)
                && !menu.getSlot(9).hasItem() && !menu.getSlot(3).hasItem() && menu.getCarried().isEmpty();
    }

    private static float progress(AbstractContainerMenu menu, String method) {
        try {
            return (float) menu.getClass().getMethod(method).invoke(menu);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Starlight progress " + method, e);
        }
    }

    public boolean running(AbstractContainerMenu menu) {
        return this == CATALYST
                ? progress(menu, "getChargeProgress") > 0 && menu.getSlot(0).hasItem()
                : progress(menu, "getBurnProgress") >= 0.25f && progress(menu, "getLitProgress") > 0
                    && progress(menu, "getCoolingProgress") > 0 && progress(menu, "getOverheatProgress") > 0;
    }

    public boolean complete(AbstractContainerMenu menu) {
        if (this == CATALYST) return !menu.getSlot(0).hasItem() && progress(menu, "getChargeProgress") == 0;
        var result = menu.getSlot(11).getItem();
        return result.is(Items.IRON_INGOT) && result.getCount() == 3;
    }

    public void verify(ServerPlayer player, ServerLevel level, BlockPos pos, AbstractContainerMenu menu, ItemStack cursor) {
        if (!cursor.isEmpty() || menu.getSlot(0).container != level.getBlockEntity(pos))
            throw new IllegalStateException("Lost Starlight host or fuel transfer " + label);
        if (this == CATALYST) {
            if (!complete(menu) || !level.hasNeighborSignal(pos) || !player.getInventory().getItem(9).isEmpty())
                throw new IllegalStateException("Powered catalyst did not consume all three shards");
            level.setBlockAndUpdate(pos.east(), Blocks.AIR.defaultBlockState());
            return;
        }
        var raw = menu.getSlot(0).getItem();
        if (!raw.is(Items.RAW_IRON) || raw.getCount() != 6 || menu.getSlot(1).hasItem() || menu.getSlot(2).hasItem()
                || menu.getSlot(9).hasItem() || menu.getSlot(10).hasItem() || menu.getSlot(11).hasItem()
                || player.getInventory().countItem(Items.COAL) != 0
                || player.getInventory().countItem(Items.IRON_INGOT) != 3)
            throw new IllegalStateException("Unexpected alloy ingredient, fuel, coolant or result balance");
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (blueIce(inventory.getItem(i))) throw new IllegalStateException("Unconsumed blue ice in player inventory");
        }
        // The recipe rolls the amount of each secondary result independently.
        for (int index : new int[]{12, 13}) {
            var slag = menu.getSlot(index).getItem();
            if (!slag.isEmpty() && (slag.getCount() > 2 ||
                    !"eternal_starlight:dimslag".equals(BuiltInRegistries.ITEM.getKey(slag.getItem()).toString())))
                throw new IllegalStateException("Unexpected alloy byproduct " + slag);
        }
    }
}
