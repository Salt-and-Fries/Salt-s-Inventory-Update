package com.salts_inventory_update.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge;

@JeiPlugin
public final class SaltsJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("salts_inventory_update", "jei_window");
    private RuntimeRecipeBrowserAccess access;

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        this.access = new RuntimeRecipeBrowserAccess(jeiRuntime);
        RecipeBrowserBridge.install(this.access);
    }

    @Override
    public void onRuntimeUnavailable() {
        if (this.access != null) {
            SharedRecipeChat.releaseLayouts();
            RecipeBrowserBridge.uninstall(this.access);
            this.access = null;
        }
    }
}
