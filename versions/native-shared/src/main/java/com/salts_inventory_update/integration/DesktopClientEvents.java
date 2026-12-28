package com.salts_inventory_update.integration;

import com.mojang.blaze3d.platform.InputConstants.Key;
import com.salts_inventory_update.api.client.desktop.DesktopHotbarChord;
import com.salts_inventory_update.api.client.desktop.DesktopMouseFocus;
import com.salts_inventory_update.api.integration.DesktopSubscription;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Client-only events must never be resolved from the common server bootstrap. */
public final class DesktopClientEvents {
    public static final DesktopEvent<Minecraft> STARTED = new DesktopEvent<>("client-started");
    public static final DesktopEvent<Minecraft> END_TICK = new DesktopEvent<>("client-tick");

    private static final DesktopEvent<AbstractContainerScreen<?>> DETACHED = new DesktopEvent<>("detached-widgets");

    /** Implemented by the Screen mixin to remove input, drawing and narration together. */
    public interface WidgetAccess {
        void salts_inventory_update$removeDetachedWidget(GuiEventListener widget);
    }

    public static DesktopSubscription claimPlayerWidget(BiPredicate<String, Component> match) {
        Objects.requireNonNull(match);
        return DETACHED.subscribe(screen -> {
            var children = screen.children();
            for (int i = children.size() - 1; i >= 0; i--) {
                if (!(children.get(i) instanceof AbstractWidget widget)) continue;
                var label = widget.getMessage();
                if (match.test(widget.getClass().getName(), label == null ? Component.empty() : label.copy()))
                    ((WidgetAccess) screen).salts_inventory_update$removeDetachedWidget(widget);
            }
        });
    }

    /** Run after loader init listeners and before capturing native geometry, including resize. */
    public static void detachedWidgets(AbstractContainerScreen<?> screen) {
        DETACHED.fire(screen);
    }

    private static final DesktopEvent<Toggle> TOGGLES = new DesktopEvent<>("world-toggle");

    public static DesktopSubscription registerToggleOwner(Predicate<KeyMapping> owner) {
        Objects.requireNonNull(owner);
        return TOGGLES.subscribe(request -> {
            if (!request.reserved) request.reserved = owner.test(request.key);
        });
    }

    public static boolean toggleReserved(KeyMapping key) {
        if (!TOGGLES.hasListeners() || key.isUnbound()) return false;
        var request = new Toggle(key);
        TOGGLES.fire(request);
        return request.reserved;
    }

    private static final class Toggle {
        final KeyMapping key;
        boolean reserved;
        Toggle(KeyMapping key) { this.key = key; }
    }

    private static final DesktopEvent<Chord> CHORDS = new DesktopEvent<>("world-hotbar-chord");

    public static DesktopSubscription registerHotbarChord(DesktopHotbarChord owner) {
        Objects.requireNonNull(owner);
        return CHORDS.subscribe(request -> {
            if (request.claimed) return;
            if (request.trigger == null) {
                request.claimed = owner.active();
            } else {
                var modifier = owner.modifierFor(request.trigger);
                if (modifier != null && request.held.test(modifier)) {
                    // Opening any screen cleared the mapping. Restore its physically held
                    // state before Minecraft re-polls all keys while grabbing the mouse.
                    modifier.setDown(true);
                    request.claimed = true;
                }
            }
        });
    }

    public static boolean hasHotbarChords() { return CHORDS.hasListeners(); }

    public static boolean yieldHotbar(Key trigger, Predicate<KeyMapping> held) {
        var request = new Chord(trigger, held);
        CHORDS.fire(request);
        return request.claimed;
    }

    public static boolean worldOverlayActive() {
        if (!hasHotbarChords()) return false;
        var request = new Chord(null, key -> false);
        CHORDS.fire(request);
        return request.claimed;
    }

    private static final class Chord {
        final @Nullable Key trigger;
        final Predicate<KeyMapping> held;
        boolean claimed;

        Chord(@Nullable Key trigger, Predicate<KeyMapping> held) {
            this.trigger = trigger;
            this.held = held;
        }
    }

    private static final DesktopEvent<Focus> FOCUS = new DesktopEvent<>("mouse-focus");

    public static DesktopSubscription registerMouseFocus(DesktopMouseFocus owner) {
        Objects.requireNonNull(owner);
        return FOCUS.subscribe(request -> {
            if (!request.reserved) request.reserved = owner.reserved(request.code, request.button, request.stack);
        });
    }

    public static boolean hasFocusListeners() { return FOCUS.hasListeners(); }

    public static boolean reserveMouseFocus(int code, boolean button, ItemStack hover) {
        if (hover.isEmpty()) return false;
        var request = new Focus(code, button, hover.copy());
        FOCUS.fire(request);
        return request.reserved;
    }

    private static final class Focus {
        final int code;
        final boolean button;
        final ItemStack stack;
        boolean reserved;

        Focus(int code, boolean button, ItemStack stack) {
            this.code = code;
            this.button = button;
            this.stack = stack;
        }
    }

    private DesktopClientEvents() { }
}
