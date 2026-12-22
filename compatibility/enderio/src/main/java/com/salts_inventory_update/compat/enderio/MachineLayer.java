package com.salts_inventory_update.compat.enderio;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

/** Per-menu geometry for the I/O layer, which EnderCore keeps outside Screen.children(). */
public interface MachineLayer {
    void siu$host();
    boolean siu$hosted();
    void siu$trackLabels(java.util.function.BooleanSupplier labels);
    boolean siu$labels();
    void siu$setPanel(Supplier<@Nullable DesktopWindowBounds> panel);
    @Nullable DesktopWindowBounds siu$panelBounds();
}
