package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class GadgetFixture {
    private GadgetFixture() {}

    public static final String TEMPLATE = "gadget-template";
    public static final String TABLE = "gadget-table";
    public static final String COPY = "buildinggadgets2:gadget_copy_paste";
    public static final String LASER = "mininggadgets:mininggadget";
    public static final String CARD = "mininggadgets:upgrade_magnet";

    public static void place(Level level, BlockPos pos, ServerPlayer player, Block block, String name,
                             Function<String, Item> items) {
        player.getInventory().clearContent();
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos, block.defaultBlockState(), 3);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block));
        player.getInventory().setItem(9, new ItemStack(items.apply(name.equals(TABLE) ? LASER : COPY)));
        if (name.equals(TABLE)) player.getInventory().setItem(10, new ItemStack(items.apply(CARD)));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean materials(Object screen) {
        return (boolean) field(screen, "showMaterialList");
    }

    public static boolean hover(Object screen) {
        return field(field(screen, "scrollingUpgrades"), "upgrade") != null;
    }

    public static boolean upgraded(AbstractContainerMenu menu, boolean installed) {
        return menu.getSlot(0).hasItem() && ((List<?>) field(menu, "upgradesCache")).size() == (installed ? 1 : 0);
    }

    public static boolean retrieved(AbstractContainerMenu menu, ServerPlayer player, Item card) {
        return upgraded(menu, false) && player.getInventory().countItem(card) == 1;
    }

    private static Object field(Object object, String name) {
        try {
            var field = object.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(object);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(name, error);
        }
    }
}
