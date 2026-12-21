package com.salts_inventory_update.integration;

import java.util.ArrayList;
import java.util.List;

import com.salts_inventory_update.api.integration.DesktopDiagnostics;
import com.salts_inventory_update.api.integration.DesktopDiagnostics.Level;

/** A provider's public registrations commit together or roll back when registration fails. */
public final class DesktopRegistrationScope {
    private record Transaction(String owner, List<Runnable> undo) { }
    private static final ThreadLocal<Transaction> CURRENT = new ThreadLocal<>();

    private DesktopRegistrationScope() { }

    public static void run(String owner, Runnable callback) {
        java.util.Objects.requireNonNull(owner, "owner");
        java.util.Objects.requireNonNull(callback, "callback");
        Transaction previous = CURRENT.get();
        Transaction transaction = new Transaction(owner, new ArrayList<>());
        CURRENT.set(transaction);
        try {
            callback.run();
            // A successful nested registration commits with the surrounding provider.
            if (previous != null) previous.undo().addAll(transaction.undo());
        } catch (RuntimeException | Error failure) {
            // Cleanup can itself initialize a nested registration. Undo that before moving on.
            while (!transaction.undo().isEmpty()) {
                try {
                    transaction.undo().remove(transaction.undo().size() - 1).run();
                } catch (RuntimeException | Error rollbackFailure) {
                    if (failure != rollbackFailure) failure.addSuppressed(rollbackFailure);
                }
            }
            throw failure;
        } finally {
            if (previous == null) CURRENT.remove();
            else CURRENT.set(previous);
        }
    }

    public static String currentOwner() {
        Transaction transaction = CURRENT.get();
        return transaction == null ? "unscoped" : transaction.owner();
    }

    public static void onRollback(Runnable undo) {
        Transaction transaction = CURRENT.get();
        if (transaction != null) transaction.undo().add(undo);
    }

    public static IllegalStateException conflict(String description) {
        DesktopDiagnostics.report(Level.ERROR, currentOwner(),
            "registration-conflict", description, null);
        return new IllegalStateException(description);
    }
}
