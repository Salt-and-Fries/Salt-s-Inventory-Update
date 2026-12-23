package com.salts_inventory_update.api.client.desktop;

import com.salts_inventory_update.api.integration.DesktopSubscription;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;

/** Control visibility of the standard recipe-book image buttons, independently of the book or recipe browser. */
public final class DesktopRecipeBookButtons {
    private static final CopyOnWriteArrayList<Rule> RULES = new CopyOnWriteArrayList<>();

    private DesktopRecipeBookButtons() {}

    /**
     * Suppress the standard toggle while the condition is true. Called during layout, input and
     * drawing on the client thread. Use a cheap read, without side effects. Closing the returned
     * subscription or rolling back the owning integration removes this condition only.
     */
    public static DesktopSubscription suppressWhile(BooleanSupplier condition) {
        var rule = new Rule(Objects.requireNonNull(condition));
        RULES.add(rule);
        DesktopRegistrationScope.onRollback(rule::close);
        return rule;
    }

    /** True if a provider currently requests suppression. The default is false. */
    public static boolean suppressed() {
        if (RULES.isEmpty()) return false;
        for (var rule : RULES) if (rule.condition.getAsBoolean()) return true;
        return false;
    }

    private static final class Rule implements DesktopSubscription {
        private final BooleanSupplier condition;
        private Rule(BooleanSupplier condition) { this.condition = condition; }
        @Override public void close() { RULES.remove(this); }
    }
}
