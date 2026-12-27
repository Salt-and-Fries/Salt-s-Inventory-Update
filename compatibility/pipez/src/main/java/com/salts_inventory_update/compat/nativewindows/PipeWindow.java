package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.compat.nativewindows.mixin.PipeFilterInput;
import de.maxhenkel.pipez.gui.ExtractContainer;
import de.maxhenkel.pipez.gui.ExtractScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** Keep the original wells, scroll list and text inputs in one unscaled region.
 * Universal pipe types live on the left rail and change the same screen in place. */
public final class PipeWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void>, DesktopNativeInventoryShiftClick {
    private final boolean editor;

    private PipeWindow(boolean editor) { this.editor = editor; }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> PipeSessions.install());
        NativeWindowPolish.installTemplate(PipeSessions.MOD, PipeSessions.EXTRACT, () -> new PipeWindow(false));
        NativeWindowPolish.installTemplate(PipeSessions.MOD, PipeSessions.FILTER, () -> new PipeWindow(true));
    }

    @Override public boolean supportsGhostIngredients() { return editor; }

    @Override public void beforeInventoryShiftClick(Screen screen, Slot slot) {
        // Both screens sample the player cell before the normal quick move.
        if (editor && screen instanceof PipeFilterInput filter) filter.siu$insertSample(slot.getItem());
        else if (!editor && screen instanceof ExtractScreen pipe) pipe.addQuickFilter(slot.getItem());
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> c) {
        if (!(c.model() instanceof ExtractContainer menu)) {
            return DesktopNativeLayout.builder()
                    .keep("machine", new DesktopWindowBounds(7, 6, 162, 119), 0, 0)
                    .scrollable(true).build();
        }
        int count = menu.getPipe().getPipeTypes().length;
        var layout = DesktopNativeLayout.builder().scrollable(true)
                .keep("machine", new DesktopWindowBounds(7, 7, 162, 92), 0, 0);
        if (count > 1) {
            // Keep the original connecting lip over the outer two pixels of the bezel.
            layout.exterior("types", new DesktopWindowBounds(-23, 5, 26, count * 25),
                    -23, DesktopInsets.SALT.top() - 2);
        }
        return layout.build();
    }
}
