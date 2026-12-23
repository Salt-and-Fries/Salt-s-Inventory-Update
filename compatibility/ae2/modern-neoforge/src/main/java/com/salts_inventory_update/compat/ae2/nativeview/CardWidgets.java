package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.client.gui.AEBaseScreen;
import net.minecraft.client.gui.components.AbstractWidget;

/** Retain the controls that the card adds directly in init(), outside AE2's widget map. */
public final class CardWidgets {
    private CardWidgets() {}

    public static void picker(AEBaseScreen<?> screen) {
        if (!screen.isDesktopHosted()) return;
        var field = (AbstractWidget) AddonFields.field(screen, "amountField");
        retain(screen, "amount", field);
        // On a resize init() adds a new field and six buttons after the previous
        // set. Only keep the current controls and their original callbacks.
        int index = 0;
        boolean current = false;
        for (var child : screen.children()) {
            if (child == field) current = true;
            if (current && child instanceof AbstractWidget button
                    && button.getClass().getName().endsWith("BlockPickerAmountScreen$AmountButton"))
                retain(screen, "step_" + index++, button);
        }
    }

    private static void retain(AEBaseScreen<?> screen, String id, AbstractWidget control) {
        AddonWidgets.retain(screen, "siu_card_" + id, control,
                control.getX() - screen.getGuiLeft(), control.getY() - screen.getGuiTop());
    }

    public static void upgrades(AEBaseScreen<?> screen) {
        if (screen.isDesktopHosted() && AddonFields.optionalField(screen, "curiosButton") instanceof AbstractWidget button)
            retain(screen, "curios", button);
    }
}
