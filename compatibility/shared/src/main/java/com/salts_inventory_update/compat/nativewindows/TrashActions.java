package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** TrashSlot owns its persistent trash stack, permission checks, cancellation and item events. */
final class TrashActions {
    static final String ROOT = "net.blay09.mods.trashslot.";
    enum Release { LEGACY, COMPONENTS, INPUT, LAYOUT }
    static final int STORE = 1, STORE_ONE = 2, UNDO = 3, UNDO_ONE = 4, EMPTY = 5, DELETE = 6, DELETE_ALL = 7;

    static Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName(ROOT + name, false, TrashActions.class.getClassLoader());
    }
    static Class<?> config(Release release) throws ClassNotFoundException {
        return type(release == Release.LEGACY || release == Release.COMPONENTS ? "config.TrashSlotConfig" : "TrashSlotConfig");
    }
    static byte[] command(int action, int slot) {
        return ByteBuffer.allocate(5).put((byte) action).putInt(slot).array();
    }

    private final Constructor<?> click, content, emptied;
    private final Method submit, delete, stored, set, networking, send, active, events, fire;
    private final Field instant, creativeKeys, event;
    private final BiPredicate<ItemStack, ItemStack> same;

    static TrashActions bind(Release release, BiPredicate<ItemStack, ItemStack> same) {
        try {
            return new TrashActions(release, same);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unsupported TrashSlot server actions", failure);
        }
    }

    private TrashActions(Release release, BiPredicate<ItemStack, ItemStack> same) throws ReflectiveOperationException {
        this.same = same;
        Class<?> clickType = type("network.MessageTrashSlotClick");
        click = clickType.getConstructor(ItemStack.class, boolean.class);
        submit = clickType.getMethod("handle", ServerPlayer.class, clickType);
        // The outer delete packet replies through Balm's own receiver scope. Invoke its checked
        // per-slot operation and publish the final state explicitly on this desktop transport.
        delete = type("network.MessageDeleteFromSlot").getDeclaredMethod("attemptDeleteFromSlot",
            Player.class, AbstractContainerMenu.class, int.class);
        delete.setAccessible(true);
        var helper = type("TrashHelper");
        stored = helper.getMethod("getTrashItem", Player.class);
        set = helper.getMethod("setTrashItem", Player.class, ItemStack.class);
        active = config(release).getMethod("getActive");
        instant = active.getReturnType().getField("instantDeletion");
        creativeKeys = active.getReturnType().getField("enableDeleteKeysInCreative");

        boolean oldBalm = release == Release.LEGACY || release == Release.COMPONENTS;
        var balm = Class.forName("net.blay09.mods.balm." + (oldBalm ? "api.Balm" : "Balm"));
        networking = balm.getMethod(oldBalm ? "getNetworking" : "networking");
        var packet = type("network.MessageTrashSlotContent");
        content = packet.getConstructor(ItemStack.class);
        send = java.util.Arrays.stream(networking.getReturnType().getMethods())
            .filter(m -> m.getName().equals("sendTo") && m.getParameterCount() == 2
                && m.getParameterTypes()[0] == Player.class && m.getParameterTypes()[1].isAssignableFrom(packet))
            .findFirst().orElseThrow(() -> new NoSuchMethodException("BalmNetworking.sendTo"));

        var eventType = release == Release.LEGACY ? null : type(
            release == Release.LAYOUT ? "api.event.TrashSlotEmptiedEvent" : "api.TrashSlotEmptiedEvent");
        emptied = eventType == null ? null : eventType.getConstructor(Player.class, ItemStack.class);
        events = release == Release.COMPONENTS ? balm.getMethod("getEvents") : null;
        event = oldBalm ? null : eventType.getField("EVENT");
        fire = event != null ? event.getType().getMethod("invoker") :
            events == null ? null : events.getReturnType().getMethod("fireEvent", Object.class);
    }

    void handle(ServerPlayer player, byte[] payload) {
        if (payload.length != 5 || player.isSpectator() || player.containerMenu != player.inventoryMenu) return;
        ByteBuffer data = ByteBuffer.wrap(payload);
        int op = data.get() & 255, slot = data.getInt();
        if (op < STORE || op > DELETE_ALL || (op < DELETE ? slot != -1 : slot < 0)) return;
        try {
            var menu = player.inventoryMenu;
            var cursor = menu.getCarried().copy();
            Object options = active.invoke(null);
            boolean permanent = instant.getBoolean(options) || player.isCreative();
            if (op >= DELETE) {
                if (!cursor.isEmpty() || player.isCreative() && !creativeKeys.getBoolean(options)
                        || !allowed(player, slot)) return;
                var exemplar = menu.getSlot(slot).getItem().copy();
                boolean changed = (boolean) delete.invoke(null, player, menu, slot);
                if (!changed) permanent = false;
                if (changed && op == DELETE_ALL) {
                    for (int i = 0; i < menu.slots.size(); i++) {
                        if (i != slot && allowed(player, i) && same.test(exemplar, menu.getSlot(i).getItem())
                                && !(boolean) delete.invoke(null, player, menu, i)) break;
                    }
                }
            } else {
                if (player.isCreative()) return;
                boolean storing = op == STORE || op == STORE_ONE;
                if (storing == cursor.isEmpty() || permanent && !storing) return;
                if (op != EMPTY) {
                    Object request = click.newInstance(cursor.copy(), op == STORE_ONE || op == UNDO_ONE);
                    submit.invoke(null, player, request);
                    // A canceled native event must preserve the previously recoverable stack.
                    if (storing && menu.getCarried().getCount() == cursor.getCount()) permanent = false;
                }
            }
            ItemStack trash = (ItemStack) stored.invoke(null, player);
            if ((permanent || op == EMPTY) && !trash.isEmpty()) {
                empty(player, trash);
                trash = ItemStack.EMPTY;
            }
            send.invoke(networking.invoke(null), player, content.newInstance(trash.copy()));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot apply TrashSlot action", failure);
        }
    }

    private static boolean allowed(ServerPlayer player, int index) {
        if (index < 0 || index >= player.inventoryMenu.slots.size()) return false;
        var slot = player.inventoryMenu.getSlot(index);
        return slot.container == player.getInventory() && slot.isActive() && slot.hasItem() && slot.mayPickup(player)
            && !DesktopItemSources.isSlotLocked(player, slot);
    }

    @SuppressWarnings("unchecked")
    private void empty(ServerPlayer player, ItemStack previous) throws ReflectiveOperationException {
        set.invoke(null, player, ItemStack.EMPTY);
        if (emptied == null) return;
        Object notification = emptied.newInstance(player, previous);
        if (event != null) ((Consumer<Object>) fire.invoke(event.get(null))).accept(notification);
        else fire.invoke(events.invoke(null), notification);
    }
}
