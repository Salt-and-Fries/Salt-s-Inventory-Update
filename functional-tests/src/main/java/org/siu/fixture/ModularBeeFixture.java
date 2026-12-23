package org.siu.fixture;

import java.util.Collection;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Build the real controller shells and leave formation to the publisher's use handler. */
public final class ModularBeeFixture {
    private ModularBeeFixture() {}

    public static final String FILTER = "mb-me_beehive_export";

    public static boolean mode(AbstractContainerMenu menu, boolean enabled, boolean whitelist) {
        try {
            return (boolean) menu.getClass().getMethod("isEnableFilter").invoke(menu) == enabled
                    && (boolean) menu.getClass().getMethod("isWhitelist").invoke(menu) == whitelist;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Modular Bees ME filter", failure);
        }
    }

    public static boolean sampled(AbstractContainerMenu menu) {
        var cell = menu.getSlot(0);
        return cell.getClass().getSimpleName().equals("DisplaySlot") && cell.getItem().is(Items.HONEYCOMB)
                && cell.getItem().getCount() == 1;
    }

    public static boolean conserved(ServerPlayer player, AbstractContainerMenu menu, ItemStack cursor) {
        var source = player.getInventory().getItem(9);
        return mode(menu, true, false) && !menu.getSlot(0).hasItem() && cursor.isEmpty()
                && source.is(Items.HONEYCOMB) && source.getCount() == 3;
    }

    public static void structure(ServerPlayer player, ServerLevel level, BlockPos origin, String block,
                                 Function<String, Block> lookup) {
        player.getInventory().clearContent();
        if (block.equals("modularbees:me_beehive_export"))
            player.getInventory().setItem(9, new ItemStack(Items.HONEYCOMB, 3));
        player.inventoryMenu.broadcastFullState();
        if (!block.equals("modularbees:modular_beehive_core") && !block.equals("modularbees:modular_centrifuge_core")) return;
        var part = lookup.apply(block.replace("_core", "_part"));
        var state = level.getBlockState(origin);
        try {
            state.getBlock().getClass().getMethod("setFacing", BlockState.class, Direction.class,
                    net.minecraft.world.level.Level.class, BlockPos.class)
                    .invoke(state.getBlock(), state, Direction.WEST, level, origin);
            var core = level.getBlockEntity(origin);
            var cells = (Collection<?>) core.getClass().getMethod("getPoses").invoke(core);
            if (cells.isEmpty()) throw new IllegalStateException("No Modular Bees engine positions");
            for (Object cell : cells) {
                var pos = (BlockPos) cell;
                if (!origin.equals(pos)) level.setBlockAndUpdate(pos, part.defaultBlockState());
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot assemble " + block, failure);
        }
    }
}
