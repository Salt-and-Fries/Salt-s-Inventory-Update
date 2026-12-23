package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories.VirtualSlotWriter;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopSubscription;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import com.salts_inventory_update.client.DesktopContainerClient;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Client only, after the underlying menu has consumed its authoritative snapshot or delta. */
public final class DesktopResultSnapshots {
    private static final CopyOnWriteArrayList<Rule> RULES = new CopyOnWriteArrayList<>();

    private static final ConcurrentHashMap<Class<?>, VirtualRule<?>> VIRTUAL = new ConcurrentHashMap<>();

    private DesktopResultSnapshots() {}

    public static <M extends AbstractContainerMenu> DesktopSubscription registerVirtual(
            Class<M> menuClass, VirtualSlotWriter<M> writer) {
        Objects.requireNonNull(menuClass, "menuClass");
        Objects.requireNonNull(writer, "writer");
        if (menuClass == AbstractContainerMenu.class || InventoryMenu.class.isAssignableFrom(menuClass)) {
            throw new IllegalArgumentException("Specify a non-player menu class");
        }
        var rule = new VirtualRule<>(menuClass, writer);
        if (VIRTUAL.putIfAbsent(menuClass, rule) != null) {
            throw DesktopRegistrationScope.conflict("Virtual slot writer already registered for " + menuClass);
        }
        DesktopRegistrationScope.onRollback(rule::close);
        return rule;
    }

    public static DesktopSubscription register(Class<? extends Slot> type, int index) {
        Objects.requireNonNull(type, "type");
        if (type == Slot.class || index < 0) throw new IllegalArgumentException("Specify an exact result type and index");
        var rule = new Rule(type, index);
        RULES.add(rule);
        DesktopRegistrationScope.onRollback(rule::close);
        return rule;
    }

    /** Vanilla player packets have no desktop token. Never apply these to another menu or screen. */
    public static @Nullable AbstractContainerMenu desktopPlayerMenu(Object listener) {
        if (RULES.isEmpty()) return null;
        Minecraft client = Minecraft.getInstance();
        return client.isSameThread() && client.getConnection() == listener
            && DesktopContainerClient.isDesktopVisible(client) && DesktopContainerClient.canUseServerSessions()
            && client.player != null && client.player.containerMenu == client.player.inventoryMenu
            ? client.player.inventoryMenu : null;
    }

    public static void full(AbstractContainerMenu menu, List<ItemStack> items) {
        var virtual = VIRTUAL.get(menu.getClass());
        if (virtual != null) {
            int size = Math.min(items.size(), menu.slots.size());
            for (int i = 0; i < size; i++) virtual.apply(menu, i, items.get(i));
        }
        if (RULES.isEmpty()) return;
        for (var rule : RULES)
            if (rule.index < items.size()) rule.apply(menu, items.get(rule.index));
    }

    public static void delta(AbstractContainerMenu menu, int index, ItemStack value) {
        var virtual = VIRTUAL.get(menu.getClass());
        if (virtual != null && index >= 0 && index < menu.slots.size()) virtual.apply(menu, index, value);
        if (RULES.isEmpty()) return;
        for (var rule : RULES)
            if (rule.index == index) rule.apply(menu, value);
    }

    private static final class VirtualRule<M extends AbstractContainerMenu> implements DesktopSubscription {
        private final Class<M> type;
        private final VirtualSlotWriter<M> writer;

        VirtualRule(Class<M> type, VirtualSlotWriter<M> writer) {
            this.type = type;
            this.writer = writer;
        }

        void apply(AbstractContainerMenu menu, int index, ItemStack value) {
            var slot = menu.slots.get(index);
            if (slot.index == index && !(slot.container instanceof Inventory)
                    && DesktopMenuBindings.isVirtualSlot(menu, slot) && DesktopMenuBindings.slot(menu, index) == slot
                    && !ItemStack.matches(slot.getItem(), value)) {
                writer.write(type.cast(menu), slot, value.copy());
            }
        }

        @Override public void close() { VIRTUAL.remove(type, this); }
    }

    private static final class Rule implements DesktopSubscription {
        private final Class<? extends Slot> type;
        private final int index;

        Rule(Class<? extends Slot> type, int index) {
            this.type = type;
            this.index = index;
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
