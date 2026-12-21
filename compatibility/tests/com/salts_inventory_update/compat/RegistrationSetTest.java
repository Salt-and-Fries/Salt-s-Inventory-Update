package com.salts_inventory_update.compat;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class RegistrationSetTest {
    @Test void failedStartupCanRetryWithoutRemovingEarlierRegistrations() {
        var registrations = new RegistrationSet<String>();
        DesktopEnvironment.registerIntegration("first", () -> assertTrue(registrations.add("existing")));
        assertThrows(IllegalStateException.class, () -> DesktopEnvironment.registerIntegration("startup", () -> {
            assertFalse(registrations.add("existing"));
            DesktopEnvironment.registerIntegration("adapter", () -> assertTrue(registrations.add("new")));
            throw new IllegalStateException("later handler failed");
        }));

        assertTrue(registrations.contains("existing"));
        assertFalse(registrations.contains("new"));
        DesktopEnvironment.registerIntegration("retry", () -> assertTrue(registrations.add("new")));
        assertFalse(registrations.add("new"));
    }

    @Test void identityKeysKeepDistinctMenuInstancesSeparate() {
        record Key(String id) {}
        var registrations = RegistrationSet.<Key>identity();
        var first = new Key("menu");
        var second = new Key("menu");
        assertTrue(registrations.add(first));
        assertTrue(registrations.add(second));
        assertFalse(registrations.add(first));
    }
}
