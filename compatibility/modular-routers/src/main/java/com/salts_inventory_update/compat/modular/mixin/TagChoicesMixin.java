package com.salts_inventory_update.compat.modular.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.modular.RouterClient;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The publisher adds fourteen-pixel rows starting at y44. Only eight
 * fit before its inventory. Keep the real buttons and selection callbacks. */
@Pseudo
@Mixin(targets = "me.desht.modularrouters.client.gui.filter.TagFilterScreen", remap = false)
abstract class TagChoicesMixin extends AbstractContainerScreen<AbstractContainerMenu> implements DesktopNativeWidgetInput {
    @Shadow @Final private List<AbstractWidget> optionButtons;
    @Shadow private boolean tagSelectorShowing;
    @Shadow private void rebuildOptionButtons() { throw new AssertionError(); }
    @Shadow private void updateButtonVisibility() { throw new AssertionError(); }
    @Unique private Button siu$previous, siu$next;
    @Unique private int siu$first;

    protected TagChoicesMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = {"init", "m_7856_"}, at = @At("RETURN"))
    private void siu$initialize(CallbackInfo ci) {
        if (!RouterClient.capturingEditor()) return;
        siu$previous = addRenderableWidget(Button.builder(Component.literal("▲"), b -> siu$move(-8))
                .bounds(leftPos + 233, topPos + 44, 14, 14).build());
        siu$next = addRenderableWidget(Button.builder(Component.literal("▼"), b -> siu$move(8))
                .bounds(leftPos + 233, topPos + 142, 14, 14).build());
        // Resize clears the widget list even when the sample did not change.
        if (!optionButtons.isEmpty()) rebuildOptionButtons();
        updateButtonVisibility();
    }

    @Inject(method = "updateButtonVisibility", at = @At("RETURN"))
    private void siu$choices(CallbackInfo ci) {
        if (siu$previous == null) return;
        if (!tagSelectorShowing) siu$first = 0;
        siu$move(0);
    }

    @Unique private void siu$move(int delta) {
        int end = optionButtons.size() - 8;
        siu$previous.visible = siu$next.visible = tagSelectorShowing && end > 0;
        if (!siu$previous.visible) return;
        siu$first = Math.max(0, Math.min(end, siu$first + delta));
        siu$previous.active = siu$first > 0;
        siu$next.active = siu$first < end;
        for (int i = 0; i < optionButtons.size(); i++) {
            var button = optionButtons.get(i);
            int row = i - siu$first;
            button.visible = row >= 0 && row < 8;
            if (button.visible) {
                button.setWidth(223);
                button.setY(topPos + 44 + 14 * row);
            } else if (getFocused() == button) setFocused(null);
        }
    }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        return false;
    }

    @Override public boolean desktopWidgetScrolled(DesktopNativeContext<?, ?> context, double x, double y,
                                                   double horizontal, double vertical) {
        if (vertical == 0 || siu$previous == null || !siu$previous.visible) return false;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || point.x() < 8 || point.x() >= 247 || point.y() < 44 || point.y() >= 156) return false;
        siu$move(vertical < 0 ? 1 : -1);
        return true;
    }
}
