package org.siu.fixture;

import java.util.Map;
import java.util.TreeMap;
import java.util.function.IntFunction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Expected contents at each barrier, independent of the order the two server clicks arrive. */
public final class SharedMouse {
    public enum Step {
        OPEN, CLAIM, RETURN, LIFT, MERGE, REMAINDER, TAKE, DRAG, SPLIT, ONE, STOW, LEAVE, REJOIN, CLOSE;

        public boolean visible(boolean first) {
            return this != CLOSE && !(first && this == LEAVE);
        }

        public Map<Integer, String> storage() {
            var slots = new TreeMap<Integer, String>();
            if (this == OPEN) slots.put(0, "diamond:12");
            if (ordinal() >= RETURN.ordinal()) slots.put(4, "diamond:12");
            if (ordinal() < LIFT.ordinal()) {
                slots.put(12, "diamond:6");
                slots.put(13, "diamond:6");
            }
            slots.put(14, ordinal() < MERGE.ordinal() ? "diamond:56" : "diamond:64");
            if (ordinal() >= REMAINDER.ordinal()) slots.put(15, "diamond:4");
            if (ordinal() < TAKE.ordinal()) {
                slots.put(1, "emerald:8");
                slots.put(2, "gold:6");
            }
            if (ordinal() < LEAVE.ordinal()) slots.put(3, "iron:9");
            if (ordinal() >= REJOIN.ordinal()) slots.put(11, "iron:9");
            if (ordinal() >= DRAG.ordinal()) {
                slots.put(5, this == DRAG ? "emerald:4" : "emerald:2");
                slots.put(6, "emerald:4");
                slots.put(7, this == DRAG ? "gold:3" : "gold:1");
                slots.put(8, "gold:3");
            }
            if (ordinal() >= ONE.ordinal()) {
                slots.put(9, "emerald:1");
                slots.put(10, "gold:1");
            }
            return slots;
        }

        public Hand hand(boolean first, int round, boolean aWon) {
            var slots = new TreeMap<Integer, String>();
            String item = first ? "emerald:" : "gold:";
            if (round == 1) slots.put(9, item + 1);
            if (ordinal() >= STOW.ordinal()) slots.put(9 + round, item + 1);
            String cursor = switch (this) {
                case CLAIM -> first == aWon ? "diamond:12" : "";
                case LIFT -> "diamond:6";
                case MERGE -> first == aWon ? "" : "diamond:4";
                case TAKE -> item + (first ? 8 : 6);
                case SPLIT -> item + 2;
                case ONE -> item + 1;
                case LEAVE -> first ? "" : "iron:9";
                default -> "";
            };
            return new Hand(slots, cursor, visible(first));
        }

        public String label(int round) {
            return (round == 0 ? "chest-" : "barrel-") + name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public record Hand(Map<Integer, String> inventory, String cursor, boolean open) {}
    public record Ledger(Map<Integer, String> storage, Hand a, Hand b, boolean aWon) {}

    public static Hand observe(Container inventory, ItemStack cursor, boolean open) {
        return new Hand(contents(inventory.getContainerSize(), inventory::getItem), describe(cursor), open);
    }

    public static Map<Integer, String> contents(int size, IntFunction<ItemStack> source) {
        var slots = new TreeMap<Integer, String>();
        for (int i = 0; i < size; i++) {
            ItemStack stack = source.apply(i);
            if (!stack.isEmpty()) slots.put(i, describe(stack));
        }
        return slots;
    }

    private static String describe(ItemStack stack) {
        if (stack.isEmpty()) return "";
        return (stack.is(Items.DIAMOND) ? "diamond" : stack.is(Items.EMERALD) ? "emerald"
            : stack.is(Items.GOLD_INGOT) ? "gold" : stack.is(Items.IRON_INGOT) ? "iron"
            : "unexpected-" + stack.getItem()) + ":" + stack.getCount();
    }
}
