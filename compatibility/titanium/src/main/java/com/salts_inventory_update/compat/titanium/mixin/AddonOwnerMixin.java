package com.salts_inventory_update.compat.titanium.mixin;

import com.hrznstudio.titanium.client.screen.container.BasicAddonScreen;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.titanium.TitaniumWindows;
import com.salts_inventory_update.compat.titanium.TransferLabelMenus;
import java.util.List;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Titanium stores screen children as add-ons, including nested facing controls. */
@Pseudo
@Mixin(targets = "com.hrznstudio.titanium.client.screen.container.BasicAddonScreen", remap = false)
abstract class AddonOwnerMixin implements DesktopNativeWidgetInput {
    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        return false;
    }

    @Override public List<? extends GuiEventListener> desktopWidgets() {
        var screen = (BasicAddonScreen) (Object) this;
        var provider = screen.getMenu().getProvider();
        if (provider == null) return List.of();
        String name = provider.getClass().getName();
        return name.startsWith("com.buuz135.functionalstorage.")
                || name.startsWith("com.buuz135.industrial.")
                || name.startsWith("com.buuz135.industrialforegoingsouls.")
                || TitaniumWindows.dyson(screen.getMenu())
                || TitaniumWindows.sushi(screen.getMenu())
                || TransferLabelMenus.owns(screen.getMenu())
                || !TitaniumWindows.infinity(screen.getMenu()).isEmpty() ? screen.getAddons() : List.of();
    }
}
