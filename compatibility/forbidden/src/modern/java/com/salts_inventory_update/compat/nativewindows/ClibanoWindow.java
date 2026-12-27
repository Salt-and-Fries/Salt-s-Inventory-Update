package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.stal111.forbidden_arcanus.client.gui.screen.ClibanoScreen;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.inventory.ClibanoMenu;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep native hover, scrollbar, drag and recipe selection on the material browser. */
final class ClibanoWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private boolean refresh;

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var viewport = context.environment();
        return ForbiddenLayouts.clibano(viewport.viewportWidth(), viewport.viewportHeight(), context.surface().insets());
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        Identifier channel, byte[] data) {
        if (!(context.model() instanceof ClibanoMenu menu) || context.minecraft().level == null) return;
        var registries = context.minecraft().level.registryAccess();
        if (channel.equals(MaterialSync.MATERIALS)) {
            // Both the menu and the scrolling list retain this object.
            ForbiddenSelection.refreshChoices(menu.getStoredMaterials(),
                    DesktopPayloadCodecs.decode(registries, MaterialStorage.STREAM_CODEC, data));
            refresh = true;
        } else if (channel.equals(MaterialSync.SELECTION)) {
            var selected = DesktopPayloadCodecs.decode(registries, SelectedSlotState.STREAM_CODEC, data).getSelected();
            var state = menu.getSelectedMaterialState();
            if (!selected.equals(state.getSelected())) state.toggleSlot(selected.orElse(null));
        }
    }

    @Override public boolean mouseReleased(DesktopInputContext<AbstractContainerMenu, Void> context, MouseButtonEvent event) {
        // Only the two releases without a native release handler implement this interface.
        // Keep forwarding the actual event so the parent can finish the same gesture.
        if (context instanceof DesktopNativeContext<?, ?> owner) owner.runNativeAction(screen -> {
            if (((ClibanoScreen) screen).getMaterialList() instanceof ForbiddenClient.MaterialDrag drag)
                drag.siu$releaseMaterialDrag();
        });
        return false;
    }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (refresh && context.visible() && context instanceof DesktopNativeContext<?, ?> nativeContext) {
            refresh = !nativeContext.runNativeAction(screen -> ((ClibanoScreen) screen).getMaterialList().updateSlots());
        }
    }
}
