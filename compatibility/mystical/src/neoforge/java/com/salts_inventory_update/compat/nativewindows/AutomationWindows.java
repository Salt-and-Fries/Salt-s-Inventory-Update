package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class AutomationWindows {
    private AutomationWindows() {}

    public static void initializeClient() {
        String mod = MysticalMenus.AUTOMATION;
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(mod, AutomationMenus::install));
        for (String name : MysticalMenus.AUTOMATED) {
            var layout = MysticalWindows.layout(name);
            NativeWindowPolish.installTemplate(mod, mod + ":" + name, () -> new MachineWindow(layout));
        }
    }

    private record MachineWindow(DesktopNativeLayout layout) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            return layout;
        }

        @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            AutomationMenus.guardOutputs(context.model(), true);
            if (context instanceof DesktopNativeContext<?, ?> owner && context.model() instanceof AutomationRecipe target) {
                AutomationInputs.bind(context.model());
                target.siu$recipeOwner(owner);
            }
        }

        @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            AutomationMenus.guardOutputs(context.model(), false);
            if (context.model() instanceof AutomationRecipe target) target.siu$recipeOwner(null);
        }
    }
}
