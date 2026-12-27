package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories.VirtualSlotWriter;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopSubscription;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import com.salts_inventory_update.client.DesktopContainerClient;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Client only, after the underlying menu has consumed its authoritative snapshot or delta. */
public final class DesktopResultSnapshots {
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
        return DesktopResultSlots.display(type, index);
    }

    /** Vanilla player packets have no desktop token. Never apply these to another menu or screen. */
    public static @Nullable AbstractContainerMenu desktopPlayerMenu(Object listener) {
        if (DesktopResultSlots.empty()) return null;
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
        DesktopResultSlots.full(menu, items);
    }

    public static void delta(AbstractContainerMenu menu, int index, ItemStack value) {
        var virtual = VIRTUAL.get(menu.getClass());
        if (virtual != null && index >= 0 && index < menu.slots.size()) virtual.apply(menu, index, value);
        DesktopResultSlots.delta(menu, index, value);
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
}
