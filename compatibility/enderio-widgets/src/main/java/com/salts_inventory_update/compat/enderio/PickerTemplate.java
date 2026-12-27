package com.salts_inventory_update.compat.enderio;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopPopup;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.compat.nativewindows.MockupNativeTemplate;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.inventory.AbstractContainerMenu;

abstract class PickerTemplate extends MockupNativeTemplate<PickerPopup> {
    PickerTemplate(Function<DesktopNativeView, DesktopNativeLayout> layout) { super(layout); }

    @Override public PickerPopup createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        return new PickerPopup();
    }

    @Override public List<DesktopPopup> popups(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context) {
        return context.state().popups();
    }

    @Override public boolean dismissPopup(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context,
                                           String id, DesktopPopup.Dismissal why) {
        return context.state().dismiss(id);
    }

    @Override public void renderOverlay(DesktopRenderContext<AbstractContainerMenu, PickerPopup> context) {
        context.state().paint(context);
    }

    @Override public void resized(DesktopWindowContext<AbstractContainerMenu, PickerPopup> context) {
        context.state().dismiss(PickerPopup.ID);
    }
}
