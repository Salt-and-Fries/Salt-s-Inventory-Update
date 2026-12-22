package com.salts_inventory_update.compat.nativewindows;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Bind the legacy layout and data-driven layout once. Defer reads of live settings to the client. */
final class TrashBindings {
    private final Method getLayout, context, availability, readSettings, save, enabled, setEnabled, locked, setLocked;
    private final Method active, allowed, original, update, draw, bounds, key, mouse;
    private final Field installed, left, dragging, hiddenKeys, creativeKeys, toggle, lock, delete, deleteAll;
    private final Constructor<?> create;
    private final boolean nativeEvents;

    static TrashBindings bind(TrashActions.Release release, Class<?> graphics, Class<?> input) {
        try {
            return new TrashBindings(release, graphics, input);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unsupported TrashSlot client controls", failure);
        }
    }

    private TrashBindings(TrashActions.Release release, Class<?> graphics, Class<?> input) throws ReflectiveOperationException {
        boolean data = release == TrashActions.Release.LAYOUT;
        installed = TrashActions.type("TrashSlot").getField("isServerSideInstalled");
        active = TrashActions.config(release).getMethod("getActive");
        hiddenKeys = active.getReturnType().getField("allowDeletionWhileTrashSlotIsInvisible");
        creativeKeys = active.getReturnType().getField("enableDeleteKeysInCreative");
        allowed = release == TrashActions.Release.LEGACY ? null :
            TrashActions.type("TrashHelper").getMethod("canDelete", ItemStack.class);

        var manager = TrashActions.type(data ? "client.TrashContainerLayoutManager" : "client.LayoutManager");
        getLayout = manager.getMethod("getLayout", AbstractContainerScreen.class);
        var layout = getLayout.getReturnType();
        context = data ? layout.getMethod("createContext", AbstractContainerScreen.class) : null;
        availability = data ? layout.getMethod("getAvailability") : null;
        var state = TrashActions.type("TrashSlotSaveState");
        readSettings = data ? state.getMethod("getSettings", context.getReturnType()) :
            state.getMethod("getSettings", AbstractContainerScreen.class, layout);
        save = state.getMethod("save");
        var settings = readSettings.getReturnType();
        enabled = settings.getMethod("isEnabled");
        setEnabled = settings.getMethod("setEnabled", boolean.class);
        locked = settings.getMethod("isLocked");
        setLocked = settings.getMethod("setLocked", boolean.class);

        var handler = TrashActions.type("client.TrashSlotGuiHandler");
        original = handler.getMethod("getTrashSlot");
        left = handler.getDeclaredField("isLeftMouseDown");
        left.setAccessible(true);
        var widget = TrashActions.type("client.gui.TrashSlotComponent");
        create = widget.getConstructor(AbstractContainerScreen.class, layout, settings, original.getReturnType());
        update = widget.getMethod("update", int.class, int.class);
        draw = widget.getMethod("drawBackground", graphics);
        bounds = widget.getMethod("getRectangle");
        dragging = widget.getDeclaredField("isDragging");
        dragging.setAccessible(true);

        var keys = TrashActions.type("client.ModKeyMappings");
        toggle = keys.getField("keyBindToggleSlot");
        lock = keys.getField("keyBindToggleSlotLock");
        delete = keys.getField("keyBindDelete");
        deleteAll = keys.getField("keyBindDeleteAll");
        nativeEvents = input != null;
        key = nativeEvents ? toggle.getType().getMethod("isActiveAndMatchesInput", input) :
            toggle.getType().getMethod("isActiveAndMatchesKey", int.class, int.class, int.class);
        mouse = nativeEvents ? key : toggle.getType().getMethod("isActiveAndMatchesMouse", int.class);
    }

    record Host(Object settings, Object component, Slot slot) { }
    Host create(InventoryScreen inventory, InventoryScreen geometry) throws ReflectiveOperationException {
        Object layout = getLayout.invoke(null, inventory);
        if (layout == null || availability != null && ((Enum<?>) availability.invoke(layout)).name().equals("NEVER")) return null;
        Object settings = context == null ? readSettings.invoke(null, inventory, layout) :
            readSettings.invoke(null, context.invoke(layout, inventory));
        Slot slot = (Slot) original.invoke(null);
        return new Host(settings, create.newInstance(geometry, layout, settings, slot), slot);
    }

    boolean installed() throws IllegalAccessException { return installed.getBoolean(null); }
    boolean enabled(Host host) throws ReflectiveOperationException {
        return host != null && (boolean) enabled.invoke(host.settings);
    }
    boolean canDelete(ItemStack stack) throws ReflectiveOperationException {
        return allowed == null || (boolean) allowed.invoke(null, stack);
    }
    boolean keys(boolean creative) throws ReflectiveOperationException {
        return (creative ? creativeKeys : hiddenKeys).getBoolean(active.invoke(null));
    }
    void draw(Host host, Object graphics) throws ReflectiveOperationException { draw.invoke(host.component, graphics); }
    Rect2i bounds(Host host) throws ReflectiveOperationException { return (Rect2i) bounds.invoke(host.component); }
    boolean update(Host host, int x, int y, boolean down) throws ReflectiveOperationException {
        // Only a captured SIU gesture may move this slot. Restore Balm's input after every call.
        boolean before = left.getBoolean(null);
        try {
            left.setBoolean(null, down);
            update.invoke(host.component, x, y);
            return dragging.getBoolean(host.component);
        } finally {
            left.setBoolean(null, before);
        }
    }

    enum Shortcut { TOGGLE, LOCK, DELETE, DELETE_ALL, NONE }
    Shortcut shortcut(boolean pointer, Object event, int keyCode, int scan, int modifiers) throws ReflectiveOperationException {
        Method matches = pointer ? mouse : key;
        Object[] args = nativeEvents ? new Object[] {event} :
            pointer ? new Object[] {keyCode} : new Object[] {keyCode, scan, modifiers};
        if ((boolean) matches.invoke(deleteAll.get(null), args)) return Shortcut.DELETE_ALL;
        if ((boolean) matches.invoke(delete.get(null), args)) return Shortcut.DELETE;
        if ((boolean) matches.invoke(toggle.get(null), args)) return Shortcut.TOGGLE;
        if ((boolean) matches.invoke(lock.get(null), args)) return Shortcut.LOCK;
        return Shortcut.NONE;
    }

    void toggle(Host host, boolean visibility) throws ReflectiveOperationException {
        if (visibility) setEnabled.invoke(host.settings, !enabled(host));
        else setLocked.invoke(host.settings, !(boolean) locked.invoke(host.settings));
        save.invoke(null);
    }
}
