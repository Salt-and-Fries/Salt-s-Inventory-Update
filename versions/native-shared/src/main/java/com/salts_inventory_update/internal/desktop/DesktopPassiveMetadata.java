package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.integration.DesktopSubscription;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiPredicate;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Only the exact item owner may describe its periodic bookkeeping change. */
public final class DesktopPassiveMetadata {
    private static final ConcurrentHashMap<Item, Rule> RULES = new ConcurrentHashMap<>();

    private DesktopPassiveMetadata() {}

    public static DesktopSubscription register(Item item, BiPredicate<ItemStack, ItemStack> predicate) {
        var rule = new Rule(Objects.requireNonNull(item), Objects.requireNonNull(predicate));
        if (RULES.putIfAbsent(item, rule) != null)
            throw new IllegalStateException("Duplicate passive inventory rule for " + item);
        DesktopRegistrationScope.onRollback(rule::close);
        return rule;
    }

    public static boolean applicable(List<Slot> slots) {
        if (RULES.isEmpty()) return false;
        for (int i = 0; i < slots.size(); i++) {
            var stack = slots.get(i).getItem();
            if (!stack.isEmpty() && RULES.containsKey(stack.getItem())) return true;
        }
        return false;
    }

    public static boolean matches(ItemStack before, ItemStack current) {
        var rule = RULES.get(before.getItem());
        return rule != null && rule.item == before.getItem() && rule.predicate.test(before.copy(), current.copy());
    }

    private static final class Rule implements DesktopSubscription {
        final Item item;
        final BiPredicate<ItemStack, ItemStack> predicate;

        Rule(Item item, BiPredicate<ItemStack, ItemStack> predicate) {
            this.item = item;
            this.predicate = predicate;
        }

        @Override public void close() { RULES.remove(item, this); }
    }
}
