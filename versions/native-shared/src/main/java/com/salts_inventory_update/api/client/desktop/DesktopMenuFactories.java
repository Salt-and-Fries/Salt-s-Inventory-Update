package com.salts_inventory_update.api.client.desktop;

import com.salts_inventory_update.api.integration.DesktopSubscription;
import com.salts_inventory_update.internal.desktop.DesktopResultSnapshots;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Client reconstruction for menus that require opening data. Register from a client integration provider. */
public final class DesktopMenuFactories {
    private static final Map<MenuType<?>, TransitionFactory> FACTORIES = new LinkedHashMap<>();

    private DesktopMenuFactories() {
    }

    public static void register(MenuType<?> menuType, Factory factory) {
        Objects.requireNonNull(factory, "factory");
        registerTransition(menuType, (minecraft, player, id, data, previous) -> factory.create(minecraft, player, id, data));
    }

    /**
     * Preserve the server's displayed result in client menus whose output slot ignores ordinary
     * writes. Only the exact slot class and menu index over a single ResultContainer cell match.
     * Does not change predictions, slot permissions, recipes, or any server mutation. Closing the
     * subscription or rolling back the integration removes this rule.
     */
    public static DesktopSubscription synchronizeResult(Class<? extends Slot> slotType, int menuIndex) {
        return DesktopResultSnapshots.register(slotType, menuIndex);
    }

    /**
     * Mirror authoritative phantom cells whose native slots reject normal writes.
     * Only an exact menu class and slots already declared virtual by its desktop
     * binding qualify. Invoked on the client after a full snapshot or delta when
     * the native value still differs. Closing the subscription or rolling back
     * the integration removes the rule. Each menu class may have one writer.
     */
    public static <M extends AbstractContainerMenu> DesktopSubscription synchronizeVirtualSlots(
            Class<M> menuClass, VirtualSlotWriter<M> writer) {
        return DesktopResultSnapshots.registerVirtual(menuClass, writer);
    }

    @FunctionalInterface
    public interface VirtualSlotWriter<M extends AbstractContainerMenu> {
        /** Update only the indicated client display entry using the supplied copy. Never send a packet. */
        void write(M menu, Slot slot, ItemStack value);
    }

    /** Opt in when native reconstruction relies on a menu being replaced. */
    public static synchronized void registerTransition(MenuType<?> menuType, TransitionFactory factory) {
        Objects.requireNonNull(menuType, "menuType");
        Objects.requireNonNull(factory, "factory");
        if (FACTORIES.putIfAbsent(menuType, factory) != null) {
            throw com.salts_inventory_update.integration.DesktopRegistrationScope.conflict("Menu factory already registered for " + menuType);
        }
        com.salts_inventory_update.integration.DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopMenuFactories.class) { FACTORIES.remove(menuType, factory); }
        });
    }

    public static @Nullable AbstractContainerMenu create(
        MenuType<?> menuType,
        Minecraft minecraft,
        LocalPlayer player,
        int containerId,
        byte[] openingData,
        @Nullable AbstractContainerMenu previous
    ) {
        TransitionFactory factory;
        synchronized (DesktopMenuFactories.class) { factory = FACTORIES.get(menuType); }
        return factory == null ? null : factory.create(minecraft, player, containerId, openingData.clone(), previous);
    }

    public static synchronized boolean hasFactory(MenuType<?> menuType) {
        return FACTORIES.containsKey(menuType);
    }

    @FunctionalInterface
    public interface Factory {
        AbstractContainerMenu create(Minecraft minecraft, LocalPlayer player, int containerId, byte[] openingData);
    }

    /** The previous menu is available only while replacing a live session with the same source.
     * Check its type before use and do not retain the menu after creation. */
    @FunctionalInterface
    public interface TransitionFactory {
        AbstractContainerMenu create(Minecraft minecraft, LocalPlayer player, int containerId, byte[] openingData,
                                    @Nullable AbstractContainerMenu previous);
    }
}
