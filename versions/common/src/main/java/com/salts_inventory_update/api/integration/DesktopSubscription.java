package com.salts_inventory_update.api.integration;

/** An independently removable registration. Closing a subscription more than once is safe. */
@FunctionalInterface
public interface DesktopSubscription extends AutoCloseable {
    @Override void close();
}
