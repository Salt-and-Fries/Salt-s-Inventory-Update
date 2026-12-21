package com.salts_inventory_update.integration;

import static org.junit.jupiter.api.Assertions.*;

import com.salts_inventory_update.api.integration.DesktopDiagnostics;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;

class DesktopEventTest {
    @Test void nestedSuccessRollsBackWithItsParentButAnIndependentListenerSurvives() {
        var event = new DesktopEvent<String>("test-rollback");
        var calls = new ArrayList<String>();
        event.subscribe(calls::add);
        assertThrows(IllegalArgumentException.class, () -> DesktopRegistrationScope.run("outer", () -> {
            DesktopRegistrationScope.run("inner", () -> event.subscribe(v -> calls.add("leaked")));
            DesktopDiagnostics.listen(v -> calls.add("observer leaked"));
            throw new IllegalArgumentException();
        }));
        event.fire("ok");
        DesktopDiagnostics.report(DesktopDiagnostics.Level.INFO, "test", "rollback", "test", null);
        assertEquals(List.of("ok"), calls);
    }

    @Test void closingTwiceDoesNotRemoveAnIdenticalListener() {
        var event = new DesktopEvent<String>("test-dispatch");
        var calls = new ArrayList<String>();
        Consumer<String> listener = calls::add;
        var first = event.subscribe(listener);
        event.subscribe(listener);
        first.close();
        first.close();
        event.subscribe(s -> event.subscribe(v -> calls.add("late")));
        event.fire("first");
        event.fire("second");
        assertEquals(List.of("first", "second", "late"), calls);
    }

    @Test void startupFailureRemovesPartialRegistrationsAndReportsOnceUntilRecovery() {
        var startup = new DesktopEvent<Boolean>("test-startup");
        var tick = new DesktopEvent<String>("test-tick");
        var calls = new ArrayList<String>();
        var errors = new AtomicInteger();
        try (var ignored = DesktopDiagnostics.listen(e -> {
            if ("fixture".equals(e.owner()) && "test-startup".equals(e.operation())) errors.incrementAndGet();
        })) {
            DesktopRegistrationScope.run("fixture", () -> startup.subscribe(fail -> {
                tick.subscribe(calls::add);
                if (fail) throw new LinkageError("missing dependency");
            }));
            startup.subscribe(v -> calls.add("other"));
            startup.fireStartup(true);
            startup.fireStartup(true);
            tick.fire("leaked");
            assertEquals(1, errors.get());
            startup.fireStartup(false);
            startup.fireStartup(true);
            tick.fire("recovered");
            assertEquals(2, errors.get());
            assertEquals(List.of("other", "other", "other", "other", "recovered"), calls);
        }
    }

    @Test void registrationsCreatedByCleanupAreAlsoReverted() {
        var event = new DesktopEvent<String>("cleanup");
        var calls = new ArrayList<String>();
        assertThrows(IllegalStateException.class, () -> DesktopRegistrationScope.run("outer", () -> {
            DesktopRegistrationScope.onRollback(() ->
                DesktopRegistrationScope.run("nested", () -> event.subscribe(calls::add)));
            throw new IllegalStateException();
        }));
        event.fire("leaked");
        assertTrue(calls.isEmpty());
    }

    @Test void rollbackFailureCannotSkipOlderUndoSteps() {
        var state = new AtomicInteger(1);
        var original = new IllegalStateException("original");
        assertSame(original, assertThrows(IllegalStateException.class, () -> DesktopRegistrationScope.run("test", () -> {
            DesktopRegistrationScope.onRollback(() -> state.set(0));
            DesktopRegistrationScope.onRollback(() -> { throw original; });
            throw original;
        })));
        assertEquals(0, state.get());
    }
}
