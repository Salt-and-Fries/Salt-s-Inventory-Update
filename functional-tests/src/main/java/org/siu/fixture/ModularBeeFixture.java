package org.siu.fixture;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Build the real controller shells and leave formation to the publisher's use handler. */
public final class ModularBeeFixture {
    private ModularBeeFixture() {}

    public static final String FILTER = "mb-me_beehive_export";

    private static final String FEED = "mb-modular_centrifuge_import";
    private static final String ME = "mb-me_centrifuge_import";

    public static boolean noAe() {
        return BuiltInRegistries.MENU.keySet().stream().noneMatch(id -> id.getNamespace().equals("ae2")
                || id.getNamespace().equals("modularbees") && id.getPath().startsWith("modular_me_"));
    }

    public enum Press { PLAYER, MACHINE, SHIFT_PLAYER, SHIFT_MACHINE }

    /** Ghost filters accept a sample without consuming it. The adjacent storage cells are real. */
    public record Move(String name, Press press, int slot, int cursor, boolean sample, boolean stored) {
        public boolean capture() { return stored || name.equals("mb-quick"); }

        public boolean matches(String label, AbstractContainerMenu menu, Player player, ItemStack held) {
            boolean export = FILTER.equals(label);
            if (export && !mode(menu, true, false)) return false;
            if (held.getCount() != cursor || cursor == 1 && !held.is(Items.STONE)
                    || cursor == 3 && !held.is(Items.HONEYCOMB)) return false;
            int ghost = export ? 0 : ME.equals(label) ? 8 : -1;
            int input = ME.equals(label) ? 17 : 8;
            for (int i = 0; i < menu.slots.size() - 36; i++) {
                var cell = menu.getSlot(i);
                if (sample && i == ghost) {
                    if (!cell.getClass().getSimpleName().equals("DisplaySlot")
                            || !cell.getItem().is(Items.HONEYCOMB) || cell.getItem().getCount() != 1) return false;
                } else if (stored && i == input) {
                    if (!cell.getItem().is(Items.HONEYCOMB) || cell.getItem().getCount() != 3) return false;
                } else if (cell.hasItem()) return false;
            }
            int combs = 0, stone = 0;
            for (int i = 0; i < 36; ++i) {
                var stack = player.getInventory().getItem(i);
                if (stack.isEmpty()) continue;
                if (stack.is(Items.HONEYCOMB)) combs += stack.getCount();
                else if (stack.is(Items.STONE)) stone += stack.getCount();
                else return false;
            }
            return combs == (cursor == 3 || stored ? 0 : 3) && stone == (export || cursor == 1 ? 0 : 1);
        }
    }

    public static List<Move> transfers(String label) {
        if (FILTER.equals(label)) return List.of(
                new Move("mb-quick", Press.SHIFT_PLAYER, 9, 0, true, false),
                new Move("mb-quick-repeat", Press.SHIFT_PLAYER, 9, 0, true, false),
                new Move("mb-quick-clear", Press.MACHINE, 0, 0, false, false));
        boolean me = ME.equals(label);
        if (!me && !FEED.equals(label)) return List.of();
        String prefix = me ? "mb-buffer-" : "mb-feed-";
        var moves = new ArrayList<Move>();
        moves.add(new Move(prefix + "stone", Press.PLAYER, 10, 1, false, false));
        moves.add(new Move(prefix + "reject", Press.MACHINE, 8, 1, false, false));
        moves.add(new Move(prefix + "return", Press.PLAYER, 10, 0, false, false));
        moves.add(new Move(prefix + "comb", Press.PLAYER, 9, 3, false, false));
        if (me) moves.add(new Move(prefix + "filter", Press.MACHINE, 8, 3, true, false));
        int input = me ? 17 : 8;
        moves.add(new Move(prefix + "filled", Press.MACHINE, input, 0, me, true));
        moves.add(new Move(prefix + "withdraw", Press.SHIFT_MACHINE, input, 0, me, false));
        if (me) moves.add(new Move(prefix + "clear", Press.MACHINE, 8, 0, false, false));
        return moves;
    }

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
        boolean input = block.equals("modularbees:modular_centrifuge_import") || block.equals("modularbees:me_centrifuge_import");
        if (block.equals("modularbees:me_beehive_export") || input)
            player.getInventory().setItem(9, new ItemStack(Items.HONEYCOMB, 3));
        if (input) player.getInventory().setItem(10, new ItemStack(Items.STONE));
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
