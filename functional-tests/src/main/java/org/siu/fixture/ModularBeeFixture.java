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

    public static final String CORE = "mb-modular_centrifuge_core";
    private static final String CENTRIFUGE = "modularbees:modular_centrifuge_core";

    public enum Press { PLAYER, MACHINE, SHIFT_PLAYER, SHIFT_MACHINE, WAIT }

    /** Ghost filters accept a sample without consuming it. The adjacent storage cells are real. */
    public record Move(String name, Press press, int slot, int cursor, boolean sample, boolean stored) {
        public boolean capture() {
            return stored || name.equals("mb-quick") || name.equals("mb-processing") || name.equals("mb-produced");
        }

        public boolean matches(String label, AbstractContainerMenu menu, Player player, ItemStack held) {
            if (CORE.equals(label)) return engine(name, menu, player, held);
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
        if (CORE.equals(label)) return List.of(
                new Move("mb-comb", Press.PLAYER, 9, 1, false, false),
                new Move("mb-processing", Press.MACHINE, 4, 0, false, false),
                new Move("mb-produced", Press.WAIT, -1, 0, false, false),
                new Move("mb-collected", Press.SHIFT_MACHINE, 7, 0, false, false));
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

    private static boolean engine(String name, AbstractContainerMenu menu, Player player, ItemStack held) {
        boolean source = name.equals("mb-comb");
        boolean processing = name.equals("mb-processing");
        boolean done = name.equals("mb-produced");
        if (source ? !held.is(Items.HONEYCOMB) || held.getCount() != 1 : !held.isEmpty()) return false;
        if (menu.slots.size() != 4 + 3 + 9 + 36) return false;
        for (int i = 0; i < 16; i++) {
            var stack = menu.getSlot(i).getItem();
            if (i == 4 && processing) {
                if (!stack.is(Items.HONEYCOMB) || stack.getCount() != 1) return false;
            } else if (i == 7 && done) {
                if (!wax(stack)) return false;
            } else if (!stack.isEmpty()) return false;
        }
        int collected = 0;
        for (int i = 0; i < 36; ++i) {
            var slot = player.getInventory().getItem(i);
            if (slot.isEmpty()) continue;
            if (!wax(slot)) return false;
            collected++;
        }
        if (collected != (name.equals("mb-collected") ? 1 : 0)) return false;
        try {
            var type = menu.getClass();
            var tile = type.getMethod("getHost").invoke(menu);
            if (processing && ((Number) tile.getClass().getMethod("getProcess").invoke(tile)).doubleValue() <= 0)
                return false;
            int honey = 0;
            for (int i = 0; i < 3; i++) {
                var fluid = type.getMethod("getTank", int.class).invoke(menu, i);
                int amount = (int) fluid.getClass().getMethod("getAmount").invoke(fluid);
                if (amount == 0) continue;
                var value = (net.minecraft.world.level.material.Fluid) fluid.getClass().getMethod("getFluid").invoke(fluid);
                if (!"productivebees:honey".equals(String.valueOf(BuiltInRegistries.FLUID.getKey(value)))) return false;
                honey += amount;
            }
            return honey == (source || processing ? 0 : 100);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the Modular Centrifuge process", failure);
        }
    }

    /** The small 100 mB yield is below a pixel of the gauge at normal scale. */
    public static int honeyX(AbstractContainerMenu menu) {
        try {
            var tank = menu.getClass().getMethod("getTank", int.class);
            for (int i = 0; i < 3; ++i) {
                var stack = tank.invoke(menu, i);
                if ((int) stack.getClass().getMethod("getAmount").invoke(stack) == 100) return 132 + i * 13;
            }
            throw new IllegalStateException("No 100 mB tank after the recipe");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate the honey gauge", failure);
        }
    }

    private static boolean wax(ItemStack stack) {
        return stack.getCount() == 1
                && "productivebees:wax".equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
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

    public static boolean catalog(AbstractContainerMenu menu) {
        var sample = menu.getSlot(11);
        return mode(menu, true, false) && sample.getClass().getSimpleName().equals("DisplaySlot")
                && sample.getItem().is(Items.CRAFTING_TABLE) && sample.getItem().getCount() == 1
                && menu.getCarried().isEmpty();
    }

    public static boolean conserved(ServerPlayer player, AbstractContainerMenu menu, ItemStack cursor) {
        var source = player.getInventory().getItem(9);
        for (int i = 0; i < 12; i++) if (menu.getSlot(i).hasItem()) return false;
        return mode(menu, true, false) && cursor.isEmpty() && menu.getCarried().isEmpty()
                && player.getInventory().countItem(Items.CRAFTING_TABLE) == 0 && player.getInventory().countItem(Items.HONEYCOMB) == 3
                && source.is(Items.HONEYCOMB) && source.getCount() == 3;
    }

    public static void structure(ServerPlayer player, ServerLevel level, BlockPos origin, String block,
                                 Function<String, Block> lookup) {
        player.getInventory().clearContent();
        boolean feed = block.equals("modularbees:modular_centrifuge_import");
        boolean input = feed || block.equals("modularbees:me_centrifuge_import");
        if (CENTRIFUGE.equals(block)) player.getInventory().setItem(9, new ItemStack(Items.HONEYCOMB));
        if (block.equals("modularbees:me_beehive_export") || input)
            player.getInventory().setItem(9, new ItemStack(Items.HONEYCOMB, 3));
        if (input) player.getInventory().setItem(10, new ItemStack(Items.STONE));
        player.inventoryMenu.broadcastFullState();
        if (!feed && !block.equals("modularbees:modular_beehive_core") && !block.equals(CENTRIFUGE)) return;
        // A detached import rejects all inputs. Install it on the front beside
        // the controller and use an unpowered heater to hold stock for withdrawal.
        var controller = feed ? origin.south() : origin;
        if (feed) level.setBlockAndUpdate(controller, lookup.apply(CENTRIFUGE).defaultBlockState());
        var part = lookup.apply((feed ? CENTRIFUGE : block).replace("_core", "_part"));
        var state = level.getBlockState(controller);
        try {
            state.getBlock().getClass().getMethod("setFacing", BlockState.class, Direction.class,
                    net.minecraft.world.level.Level.class, BlockPos.class)
                    .invoke(state.getBlock(), state, Direction.WEST, level, controller);
            var core = level.getBlockEntity(controller);
            var cells = (Collection<?>) core.getClass().getMethod("getPoses").invoke(core);
            if (cells.isEmpty()) throw new IllegalStateException("No Modular Bees engine positions");
            for (Object cell : cells) {
                var pos = (BlockPos) cell;
                if (origin.equals(pos) || controller.equals(pos)) continue;
                var section = feed && pos.equals(controller.above())
                        ? lookup.apply("modularbees:modular_centrifuge_heater") : part;
                level.setBlockAndUpdate(pos, section.defaultBlockState());
            }
            if (feed) {
                core.getClass().getMethod("formStructure").invoke(core);
                var hatch = level.getBlockEntity(origin);
                if (!(boolean) hatch.getClass().getMethod("isActive").invoke(hatch))
                    throw new IllegalStateException("Centrifuge import did not join a formed engine");
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot assemble " + block, failure);
        }
    }
}
