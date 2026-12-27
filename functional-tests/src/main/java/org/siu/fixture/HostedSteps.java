package org.siu.fixture;

import java.util.function.BooleanSupplier;

/** A physical input, the resulting state to await and a check or capture after the frame settles. */
@FunctionalInterface
public interface HostedSteps {
    void add(String label, Runnable start, BooleanSupplier ready, Runnable verify, int ticks);
}
