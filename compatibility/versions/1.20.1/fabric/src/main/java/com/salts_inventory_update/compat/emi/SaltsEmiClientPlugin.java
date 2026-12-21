package com.salts_inventory_update.compat.emi;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;

public final class SaltsEmiClientPlugin implements EmiPlugin {
    public SaltsEmiClientPlugin() {
        EmiRecipeBrowserBootstrap.initialize();
    }

    @Override
    public void register(EmiRegistry registry) {
        EmiRecipeBrowserBootstrap.reload();
    }
}
