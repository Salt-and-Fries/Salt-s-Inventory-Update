package com.salts_inventory_update.compat.sophisticated.mixin;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.salts_inventory_update.compat.sophisticated.client.SophisticatedHostedScreenBridge;
import com.salts_inventory_update.compat.sophisticated.client.SophisticatedScreenAccess;
import com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeInventoryPartBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTabControl;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.Button;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.InventoryScrollPanel;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ToggleButton;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.WidgetBase;

@Mixin(value = StorageScreenBase.class, remap = true)
public abstract class StorageScreenBaseMixin implements SophisticatedScreenAccess {
    @Shadow private UpgradeSettingsTabControl settingsTabControl;
    @Shadow private Button sortButton;
    @Shadow private ToggleButton<?> sortByButton;
    @Shadow private InventoryScrollPanel inventoryScrollPanel;
    @Shadow @Final private Set<ToggleButton<Boolean>> upgradeSwitches;
    @Shadow @Final private Map<Integer, UpgradeInventoryPartBase<?>> inventoryParts;
    @Shadow private Button transferToStorageButton;
    @Shadow private Button transferToInventoryButton;
    @Unique private boolean salts_inventory_update$hideInventoryButtons;
    @Shadow private net.p3pp3rf1y.sophisticatedcore.client.gui.controls.TextBox searchBox;

    @Override @Accessor("visibleSlotsCount") public abstract void setVisibleSlotsCount(int count);

    @Invoker("drawSlotOverlays")
    protected abstract void salts_inventory_update$drawSlotOverlays(GuiGraphics graphics);

    @Invoker("renderErrorOverlay")
    protected abstract void salts_inventory_update$renderErrorOverlay(GuiGraphics graphics);

    /**
     * Sophisticated normally suppresses its quick-craft rendering while exactly one slot is selected.
     * Salt's desktop gesture is already live at that point, so bypass only that first guard while
     * leaving the later real set size intact for the native placement-count calculation.
     */
    @Redirect(
        method = "renderSlot",
        at = @At(value = "INVOKE", target = "Ljava/util/Set;size()I", ordinal = 0),
        require = 1,
        remap = true
    )
    private int salts_inventory_update$renderSingletonHostedQuickCraft(Set<?> slots) {
        int size = slots.size();
        return SophisticatedHostedScreenBridge.hostedTargetCount(size);
    }

    @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true, remap = true)
    private void salts_inventory_update$routeDetachedClick(int slotId, int button, ClickType input, CallbackInfo ci) {
        if (SophisticatedHostedScreenBridge.clickSlot(slotId, button, input)) {
            ci.cancel();
        }
    }

    @Override
    public Components components() {
        return new Components(
            settingsTabControl,
            searchBox,
            salts_inventory_update$hideInventoryButtons ? null : sortByButton,
            salts_inventory_update$hideInventoryButtons ? null : sortButton,
            salts_inventory_update$hideInventoryButtons ? null : transferToStorageButton,
            salts_inventory_update$hideInventoryButtons ? null : transferToInventoryButton,
            null,
            null,
            null,
            List.copyOf(upgradeSwitches)
        );
    }

    @Override
    public Collection<UpgradeInventoryPartBase> upgradeInventoryControls() {
        return List.copyOf(inventoryParts.values());
    }

    @Override
    public Collection<UpgradeInventoryPartBase> storageInventoryControls() {
        return List.of();
    }

    @Override
    public void disableNativeInventoryScrollPanel() {
        // Only the hosted screen calls this hook. The native toolbar can be rebuilt
        // while this window is open, so refresh visibility on each layout pass.
        var host = (StorageScreenBase<?>) (Object) this;
        salts_inventory_update$hideInventoryButtons = DesktopClientApi.replacesInventoryControls(host.getMenu());
        if (salts_inventory_update$hideInventoryButtons) {
            // Native input still walks the original child list. setVisible(false)
            // makes isMouseOver reject these controls even if their old bounds overlap search.
            if (sortByButton != null) sortByButton.setVisible(false);
            if (sortButton != null) sortButton.setVisible(false);
            if (transferToStorageButton != null) transferToStorageButton.setVisible(false);
            if (transferToInventoryButton != null) transferToInventoryButton.setVisible(false);
            var focused = host.getFocused();
            if (focused != null && (focused == sortByButton || focused == sortButton
                || focused == transferToStorageButton || focused == transferToInventoryButton)) host.setFocused(null);
        }
        InventoryScrollPanel panel = inventoryScrollPanel;
        if (panel == null) {
            return;
        }
        Screen screen = (Screen) (Object) this;
        ScreenWidgetListsAccessor widgetLists = (ScreenWidgetListsAccessor) (Object) this;
        widgetLists.salts_inventory_update$children().remove(panel);
        widgetLists.salts_inventory_update$renderables().remove(panel);
        widgetLists.salts_inventory_update$narratables().remove(panel);
        if (screen.getFocused() == panel) {
            screen.setFocused(null);
        }
        inventoryScrollPanel = null;
    }

    @Override
    public void extractSlotContents(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
        ((AbstractContainerScreenAccessor) (Object) this).salts_inventory_update$renderSlot(graphics.unwrap(), slot);
    }

    @Override
    public void extractSlotColorOverlays(GuiGraphicsExtractor graphics) {
        salts_inventory_update$drawSlotOverlays(graphics.unwrap());
    }

    @Override
    public void extractUpgradeErrors(GuiGraphicsExtractor graphics) {
        salts_inventory_update$renderErrorOverlay(graphics.unwrap());
    }

    @Override
    public void extractNativeTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        ((AbstractContainerScreenAccessor) (Object) this).salts_inventory_update$renderTooltip(graphics.unwrap(), mouseX, mouseY);
    }

    private WidgetBase salts_inventory_update$findSearchBox() {
        for (GuiEventListener child : ((Screen) (Object) this).children()) {
            if (child instanceof WidgetBase widget
                && child.getClass().getName().equals("net.p3pp3rf1y.sophisticatedcore.client.gui.SearchBox")) {
                return widget;
            }
        }
        return null;
    }
}
