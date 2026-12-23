package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.stal111.forbidden_arcanus.client.gui.screen.ClibanoScreen;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.inventory.ClibanoMenu;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep the original material browser in the same transform as the
 * smelter, including native hover, scrollbar, drag and recipe selection. */
final class ClibanoWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private boolean refresh;

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return DesktopNativeLayout.builder().padding(4).scrollable(true)
                .keep("materials", new DesktopWindowBounds(-135, 0, 133, 186), 0, 0)
                .keep("furnace", new DesktopWindowBounds(0, 14, 176, 113), 135, 37).build();
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        Identifier channel, byte[] data) {
        if (!(context.model() instanceof ClibanoMenu menu) || context.minecraft().level == null) return;
        var registries = context.minecraft().level.registryAccess();
        if (channel.equals(MaterialSync.MATERIALS)) {
            var storage = menu.getStoredMaterials();
            // Both the menu and the scrolling list retain this object.
            // The original storage is append-only and clamps signed deltas.
            for (var material : DesktopPayloadCodecs.decode(registries, MaterialStorage.STREAM_CODEC, data).getAll()) {
                int delta = material.amount() - storage.getAmount(material.type());
                if (delta != 0) storage.insert(material.type(), delta);
            }
            refresh = true;
        } else if (channel.equals(MaterialSync.SELECTION)) {
            var selected = DesktopPayloadCodecs.decode(registries, SelectedSlotState.STREAM_CODEC, data).getSelected();
            var state = menu.getSelectedMaterialState();
            if (!selected.equals(state.getSelected())) state.toggleSlot(selected.orElse(null));
        }
    }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (refresh && context.visible() && context instanceof DesktopNativeContext<?, ?> nativeContext) {
            refresh = !nativeContext.runNativeAction(screen -> ((ClibanoScreen) screen).getMaterialList().updateSlots());
        }
    }
}
