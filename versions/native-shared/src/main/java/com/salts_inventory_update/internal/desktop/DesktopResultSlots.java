package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.integration.DesktopSubscription;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Exact display rules. A client mirror alone never authorizes a server write. */
public final class DesktopResultSlots {
    private static final CopyOnWriteArrayList<Rule> RULES = new CopyOnWriteArrayList<>();

    private DesktopResultSlots() {}

    static DesktopSubscription display(Class<? extends Slot> type, int index) {
        Objects.requireNonNull(type, "type");
        if (type == Slot.class || index < 0) throw new IllegalArgumentException("Specify an exact result type and index");
        return register(new Rule(type, index, false));
    }

    public static DesktopSubscription crafting(Class<? extends ResultSlot> type) {
        Objects.requireNonNull(type, "type");
        if (type == ResultSlot.class || !ResultSlot.class.isAssignableFrom(type))
            throw new IllegalArgumentException("Specify an exact replacement crafting result slot");
        return register(new Rule(type, 0, true));
    }

    private static DesktopSubscription register(Rule rule) {
        RULES.add(rule);
        DesktopRegistrationScope.onRollback(rule::close);
        return rule;
    }

    static boolean empty() { return RULES.isEmpty(); }

    static void full(AbstractContainerMenu menu, List<ItemStack> items) {
        if (RULES.isEmpty()) return;
        for (var rule : RULES)
            if (rule.index < items.size()) rule.apply(menu, items.get(rule.index));
    }

    static void delta(AbstractContainerMenu menu, int index, ItemStack value) {
        if (RULES.isEmpty()) return;
        for (var rule : RULES)
            if (rule.index == index) rule.apply(menu, value);
    }

    /**
     * Only for a verified quick-transfer commit or its rollback. These slots
     * read the result container but ignore set(). Their native onTake still
     * consumes inputs, though it may defer updating the preview until the next tick.
     */
    public static boolean writeCraftingOutput(AbstractContainerMenu menu, Slot slot, ItemStack value) {
        var result = boundCraftingResult(menu, slot);
        if (result == null) return false;
        result.setItem(0, value.copy());
        return true;
    }

    /** Only bindings for the exact replacement slot authorize server-side result updates. */
    public static @Nullable ResultContainer boundCraftingResult(AbstractContainerMenu menu, Slot slot) {
        if (RULES.isEmpty() || slot.index != 0 || !(slot instanceof ResultSlot)
                || (menu.getClass() != CraftingMenu.class && menu.getClass() != InventoryMenu.class)
                || menu.slots.isEmpty() || menu.slots.get(0) != slot || slot.getContainerSlot() != 0
                || slot.container.getClass() != ResultContainer.class || slot.container.getContainerSize() != 1)
            return null;
        for (var rule : RULES) {
            if (rule.crafting && slot.getClass() == rule.type) return (ResultContainer) slot.container;
        }
        return null;
    }

    private static final class Rule implements DesktopSubscription {
        private final Class<? extends Slot> type;
        private final int index;
        private final boolean crafting;

        Rule(Class<? extends Slot> type, int index, boolean crafting) {
            this.type = type;
            this.index = index;
            this.crafting = crafting;
        }

        void apply(AbstractContainerMenu menu, ItemStack value) {
            if (index >= menu.slots.size()) return;
            var slot = menu.slots.get(index);
            if (slot.getClass() == type && slot.index == index && slot.getContainerSlot() == 0
                    && slot.container instanceof ResultContainer result && !ItemStack.matches(result.getItem(0), value))
                result.setItem(0, value.copy());
        }

        @Override public void close() { RULES.remove(this); }
    }
}
