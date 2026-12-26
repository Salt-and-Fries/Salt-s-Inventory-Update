package com.salts_inventory_update.compat.cyclops.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.cyclops.integratedscripting.client.gui.component.input.WidgetDialog;
import org.cyclops.integratedscripting.client.gui.component.input.WidgetSearchBar;
import org.cyclops.integratedscripting.client.gui.component.input.WidgetTextArea;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Focus mode rebuilds the editor over the entire screen. The menu and its
 * variable slot remain alive underneath, but neither is part of that canvas. */
@Pseudo
@Mixin(targets = "org.cyclops.integratedscripting.client.gui.container.ContainerScreenTerminalScripting", remap = false)
abstract class ScriptFocusMixin extends AbstractContainerScreen<AbstractContainerMenu>
        implements DesktopNativeSlotGeometry, DesktopNativeTextInput {
    @Shadow private WidgetTextArea textArea;
    @Shadow private @Nullable WidgetDialog pendingDialog;
    @Shadow private @Nullable WidgetSearchBar searchBar;
    @Shadow public abstract boolean isFocusMode();

    protected ScriptFocusMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public List<DesktopNativeView.Widget> prepareDesktopPanels() {
        if (!isFocusMode()) return List.of();
        // Derive the border and toolbar from the live editor after resizing.
        // The publisher reserves a different margin when JEI is installed.
        int bottom = textArea.getY() + textArea.getHeight();
        // Find and Go to Line shorten the text area and use the vacated row.
        if (searchBar != null) bottom = Math.max(bottom, searchBar.getY() + searchBar.getHeight());
        var bounds = new DesktopWindowBounds(textArea.getX() - leftPos - 2, textArea.getY() - topPos - 12,
                textArea.getWidth() + 4, bottom - textArea.getY() + 14);
        return List.of(new DesktopNativeView.Widget("script/focus", "editor", Component.empty(), bounds, true, true));
    }

    @Override public boolean desktopNativeTextInputFocused() {
        // Both fields are nested inside their own widgets. The publisher
        // forwards keyboard events to them through the screen.
        return pendingDialog != null && pendingDialog.getInput() != null || searchBar != null && searchBar.isFocused();
    }

    @Override public @Nullable DesktopWindowBounds desktopSlotBounds(int menuSlotId, DesktopWindowBounds original) {
        return isFocusMode() ? null : original;
    }

    @Override public int desktopSlotAt(double x, double y) {
        if (isFocusMode()) return -1;
        for (var slot : menu.slots)
            if (slot.isActive() && x >= slot.x - 1 && x < slot.x + 17
                    && y >= slot.y - 1 && y < slot.y + 17) return slot.index;
        return -1;
    }
}
