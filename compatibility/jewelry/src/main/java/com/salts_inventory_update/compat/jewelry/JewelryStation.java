package com.salts_inventory_update.compat.jewelry;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import io.redspace.ironsjewelry.core.data.PatternDefinition;
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Per-menu state only. The server scopes a single native call. The client measures the current preview. */
public interface JewelryStation {
    void siu$selectPattern(DesktopServerPayloadContext<AbstractContainerMenu> context, Holder<PatternDefinition> pattern);
    void siu$previewSize(int width, int height);
    int siu$previewWidth();
    int siu$previewHeight();
}
