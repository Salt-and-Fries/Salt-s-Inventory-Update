package com.salts_inventory_update.compat.logistics.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import com.salts_inventory_update.compat.logistics.LogisticsPage;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "me.almana.logisticsnetworks.client.screen.RecipeCardScreen", remap = false)
abstract class LogisticsRecipeMixin implements LogisticsPage {
    @Shadow public abstract int droppableCells();
    @Shadow abstract Rect2i pagePanel();

    @Override public List<DesktopNativeView.Widget> prepareDesktopPanels() {
        return LogisticsPage.panels(desktopNativeModalBounds());
    }

    @Override public DesktopWindowBounds desktopSlotBounds(int id, DesktopWindowBounds original) {
        return droppableCells() == 0 ? null : original;
    }

    @Override public DesktopWindowBounds desktopNativeModalBounds() {
        if (droppableCells() != 0) return null;
        var page = pagePanel();
        return new DesktopWindowBounds(0, 0, page.getWidth() + 8, page.getHeight() + 24);
    }
}
