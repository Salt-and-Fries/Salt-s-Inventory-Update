package com.salts_inventory_update.compat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Real extension bootstrap and core transaction API, with optional providers selected explicitly. */
final class OptionalIntegrationBootstrapTest {
    public static final class PresentProvider {
        static int registrations;
        public static void initialize() { registrations++; }
    }
    public static final class FailedProvider {
        public static void initialize() { throw new LinkageError("unsupported optional target"); }
    }

    @Test void absentTargetNeverResolvesItsMissingClasses() {
        assertDoesNotThrow(() -> CompatibilityRegistrations.initialize("absent", "missing.OptionalProvider", "initialize", id -> false));
    }

    @Test void presentTargetInitializesNormally() {
        int before = PresentProvider.registrations;
        CompatibilityRegistrations.initialize("present", PresentProvider.class.getName(), "initialize", id -> true);
        assertEquals(before + 1, PresentProvider.registrations);
    }

    @Test void failureOfOneTargetDoesNotDisableAnUnrelatedTarget() {
        assertDoesNotThrow(() -> CompatibilityRegistrations.initialize("failed", FailedProvider.class.getName(), "initialize", id -> true));
        assertDoesNotThrow(() -> CompatibilityRegistrations.initialize("unsupported", "missing.UnsupportedProvider", "initialize", id -> true));
        int before = PresentProvider.registrations;
        CompatibilityRegistrations.initialize("unrelated", PresentProvider.class.getName(), "initialize", id -> true);
        assertEquals(before + 1, PresentProvider.registrations);
    }

    @Test void failedAdapterCanRetryWithoutReinstallingSuccessfulDependencies() {
        var phase = new RegistrationSet<String>();
        var installed = new java.util.ArrayList<String>();
        Runnable core = () -> {
            if (phase.add("core")) installed.add("core");
        };
        CompatibilityRegistrations.register("core", core);
        CompatibilityRegistrations.register("storage", () -> {
            phase.add("storage");
            throw new LinkageError("missing optional type");
        });
        assertFalse(phase.contains("storage"));
        CompatibilityRegistrations.register("core", core);
        CompatibilityRegistrations.register("storage", () -> {
            if (phase.add("storage")) installed.add("storage");
        });
        assertEquals(java.util.List.of("core", "storage"), installed);
    }
}
