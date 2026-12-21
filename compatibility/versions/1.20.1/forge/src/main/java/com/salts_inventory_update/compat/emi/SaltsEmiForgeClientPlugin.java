package com.salts_inventory_update.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;

@EmiEntrypoint
public final class SaltsEmiForgeClientPlugin implements EmiPlugin {
    public SaltsEmiForgeClientPlugin() {
        EmiRecipeBrowserBootstrap.initialize();
    }

    @Override
    public void register(EmiRegistry registry) {
        EmiRecipeBrowserBootstrap.reload();
    }
}
