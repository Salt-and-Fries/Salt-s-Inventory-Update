package com.salts_inventory_update.server;

/** Hard cap for callback-aware validation work shared by one quick-move mutation. */
final class QuickMoveWorkBudget {
    private int remaining;

    QuickMoveWorkBudget(int maximum) {
        this.remaining = Math.max(0, maximum);
    }

    void requireAvailable(long work) {
        if (work < 0 || work > this.remaining) {
            throw new IllegalStateException("Quick-move transaction validation budget exceeded");
        }
    }

    void consume(long work) {
        requireAvailable(work);
        this.remaining -= (int) work;
    }
}
