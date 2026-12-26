package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/** Let Lootr generate its own player-specific inventory from an unopened world container. */
public final class LootrFixture {
    private final List<ItemStack> contents = new ArrayList<>();
    private int first = -1;

    public static void place(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos, block.defaultBlockState(), 3);
        var owner = level.getBlockEntity(pos);
        if (owner == null || !owner.getClass().getName().contains(".lootr."))
            throw new IllegalStateException("Missing Lootr block entity");
        try {
            var table = BuiltInLootTables.SIMPLE_DUNGEON;
            if (legacy(owner)) {
                owner.getClass().getMethod("setLootTable", table.getClass(), long.class).invoke(owner, table, 456123L);
            } else {
                owner.getClass().getMethod("setLootTable", table.getClass()).invoke(owner, table);
                owner.getClass().getMethod("setLootTableSeed", long.class).invoke(owner, 456123L);
            }
            owner.setChanged();
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    private static boolean legacy(Object owner) {
        return owner.getClass().getPackageName().endsWith(".lootr.block.entities");
    }

    private static Object read(Level level, BlockPos pos, String name, String field) {
        var owner = level.getBlockEntity(pos);
        if (owner == null) throw new IllegalStateException("Lost Lootr container at " + pos);
        try {
            if (!legacy(owner)) return owner.getClass().getMethod(name).invoke(owner);
            var value = owner.getClass().getDeclaredField(field);
            value.setAccessible(true);
            return value.get(owner);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static int openers(Level level, BlockPos pos) {
        var result = read(level, pos, "getPhysicalOpenerCount", "openersCounter");
        return result instanceof net.minecraft.world.level.block.entity.ContainerOpenersCounter counter
                ? counter.getOpenerCount() : (int) result;
    }

    public static boolean marked(Level level, BlockPos pos, java.util.UUID player) {
        if ((boolean) read(level, pos, "isClientOpened", "opened")) return true;
        // Legacy Lootr also selects the opened texture when this client
        // is in the synced opener set. Other players' UUIDs do not count.
        var owner = level.getBlockEntity(pos);
        if (!legacy(owner)) return false;
        try {
            return ((java.util.Set<?>) owner.getClass().getMethod("getOpeners").invoke(owner)).contains(player);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean real(AbstractContainerMenu menu) {
        if (!(menu instanceof ChestMenu chest) || chest.getContainer().getContainerSize() != 27) return false;
        return switch (chest.getContainer().getClass().getName()) {
            case "noobanidus.mods.lootr.common.data.LootrInventory",
                 "noobanidus.mods.lootr.data.SpecialChestInventory",
                 "net.zestyblaze.lootr.data.SpecialChestInventory" -> true;
            default -> false;
        };
    }

    public void remember(AbstractContainerMenu menu) {
        for (int i = 0; i < 27; i++) {
            var stack = menu.getSlot(i).getItem();
            contents.add(stack.copy());
            if (first == -1 && !stack.isEmpty()) first = i;
        }
        if (first == -1) throw new IllegalStateException("Loot table was empty");
    }

    public int first() { return first; }
    public boolean matches(ItemStack stack) { return ItemStack.matches(stack, contents.get(first)); }
    public boolean persisted(AbstractContainerMenu menu) {
        return mismatch(menu).isEmpty();
    }

    public String mismatch(AbstractContainerMenu menu) {
        for (int i = 0; i < 27; i++) {
            var expected = i == first ? ItemStack.EMPTY : contents.get(i);
            var actual = menu.getSlot(i).getItem();
            if (!ItemStack.matches(actual, expected))
                return "Container slot " + i + " expected " + expected + ", got " + actual;
        }
        return "";
    }
}
