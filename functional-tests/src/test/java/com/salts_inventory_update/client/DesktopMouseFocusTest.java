package com.salts_inventory_update.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopHotbarChord;
import com.salts_inventory_update.api.client.desktop.DesktopMouseFocus;
import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;
import com.salts_inventory_update.integration.DesktopClientEvents;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import java.util.ArrayList;
import net.minecraft.client.KeyMapping;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class DesktopMouseFocusTest {
    @BeforeAll static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HeadlessItemDefaults.bindStackCapacity();
    }

    @Test void claimsApplyOnlyToMatchingSamplesAndStopAtTheFirstOwner() {
        var item = new ItemStack(Items.DIRT, 3);
        var samples = new ArrayList<ItemStack>();
        var fallback = new ArrayList<Integer>();
        assertFalse(DesktopClientEvents.hasFocusListeners());
        try (var owner = DesktopMouseFocus.register((code, button, hovered) -> {
                samples.add(hovered);
                return code == 342 && !button;
            });
            var next = DesktopMouseFocus.register((code, button, hovered) -> {
                fallback.add(code);
                return false;
            })) {
            assertTrue(DesktopClientEvents.hasFocusListeners());
            assertFalse(DesktopClientEvents.reserveMouseFocus(342, false, ItemStack.EMPTY));
            assertTrue(samples.isEmpty());
            assertTrue(DesktopClientEvents.reserveMouseFocus(342, false, item));
            assertNotSame(item, samples.get(0));
            assertEquals(3, samples.get(0).getCount());
            assertTrue(fallback.isEmpty());
            assertFalse(DesktopClientEvents.reserveMouseFocus(342, true, item));
            assertFalse(DesktopClientEvents.reserveMouseFocus(346, false, item));
            assertEquals(java.util.List.of(342, 346), fallback);
        }
        assertFalse(DesktopClientEvents.hasFocusListeners());
        assertFalse(DesktopClientEvents.reserveMouseFocus(342, false, item));
        assertEquals(3, samples.size());
    }

    @Test void worldShortcutsAreLiveAndRetainNoClaimAfterClosing() {
        class Owner implements DesktopHotbarChord {
            boolean active;
            int queries;
            @Override public KeyMapping modifierFor(InputConstants.Key trigger) { queries++; return null; }
            @Override public boolean active() { return active; }
        }
        var owner = new Owner();
        assertFalse(DesktopClientEvents.hasHotbarChords());
        try (var handle = DesktopHotbarChord.register(owner)) {
            assertTrue(DesktopClientEvents.hasHotbarChords());
            assertFalse(DesktopClientEvents.worldOverlayActive());
            owner.active = true;
            assertTrue(DesktopClientEvents.worldOverlayActive());
            assertEquals(0, owner.queries);
            assertFalse(DesktopClientEvents.yieldHotbar(InputConstants.UNKNOWN, mapping -> fail("No binding")));
            assertEquals(1, owner.queries);
        }
        assertFalse(DesktopClientEvents.hasHotbarChords());
        assertFalse(DesktopClientEvents.worldOverlayActive());
    }

    @Test void failedProviderCannotRetainCameraOwnership() {
        assertThrows(IllegalStateException.class, () -> DesktopRegistrationScope.run("failed-owner", () -> {
            DesktopMouseFocus.register((code, button, hovered) -> true);
            assertTrue(DesktopClientEvents.hasFocusListeners());
            throw new IllegalStateException("registration failed");
        }));
        assertFalse(DesktopClientEvents.hasFocusListeners());
    }
}
