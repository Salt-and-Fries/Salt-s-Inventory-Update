package com.salts_inventory_update.integration;

import static org.junit.jupiter.api.Assertions.*;

import com.salts_inventory_update.api.integration.DesktopDiagnostics;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;

class DesktopEventTest {
    @Test void inactiveInputListenersDoNotRequireSampling() {
        var event = new DesktopEvent<Integer>("mouse-focus");
        assertFalse(event.hasListeners());
        var left = event.subscribe(ignored -> {});
        try (var other = event.subscribe(ignored -> {})) {
            assertTrue(event.hasListeners());
            left.close();
            assertTrue(event.hasListeners());
        }
        assertFalse(event.hasListeners());
        assertThrows(IllegalStateException.class, () -> DesktopRegistrationScope.run("focus-test", () -> {
            event.subscribe(ignored -> {});
            throw new IllegalStateException("rollback");
        }));
        assertFalse(event.hasListeners());
    }

    @Test void nestedDiagnosticsAndObserverFailuresStayInHistoryWithoutReenteringListeners() {
        var calls = new ArrayList<String>();
        var failure = new AssertionError("observer");
        try (var recursive = DesktopDiagnostics.listen(event -> {
                if (!event.owner().equals("observer-test")) return;
                calls.add(event.operation());
                if (calls.size() < 4) DesktopDiagnostics.report(DesktopDiagnostics.Level.INFO,
                    "observer-test", "nested", "listener follow-up", null);
            });
            var broken = DesktopDiagnostics.listen(event -> {
                if (event.owner().equals("observer-test")) throw failure;
            });
            var last = DesktopDiagnostics.listen(event -> {
                if (event.owner().equals("observer-test")) calls.add("last");
            })) {
            DesktopDiagnostics.report(DesktopDiagnostics.Level.WARNING, "observer-test", "one", "first", null);
            DesktopDiagnostics.report(DesktopDiagnostics.Level.WARNING, "observer-test", "two", "second", null);
        }
        assertEquals(List.of("one", "last", "two", "last"), calls);
        var history = DesktopDiagnostics.snapshot();
        assertTrue(history.stream().anyMatch(e -> e.owner().equals("observer-test") && e.operation().equals("nested")));
        assertTrue(history.stream().anyMatch(e -> e.operation().equals("diagnostics-observer") && e.cause() == failure));
    }

    @Test void startupAssertionRollsBackAndDoesNotPreventLaterProvidersStarting() {
        var startup = new DesktopEvent<String>("test-assertion");
        var tick = new DesktopEvent<String>("tick");
        var calls = new ArrayList<String>();
        var failure = new AssertionError("invalid integration state");
        DesktopRegistrationScope.run("startup-test", () -> startup.subscribe(value -> {
            tick.subscribe(calls::add);
            throw failure;
        }));
        startup.subscribe(calls::add);
        startup.fireStartup("started");
        tick.fire("leaked");
        assertEquals(List.of("started"), calls);
        assertTrue(DesktopDiagnostics.snapshot().stream()
            .anyMatch(e -> e.owner().equals("startup-test") && e.cause() == failure));
    }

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
