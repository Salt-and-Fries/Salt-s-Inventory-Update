package com.salts_inventory_update.compat.jei;

import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** JEI 19+ provides structured tooltip lines. Early JEI 19 lacks the builder factory. */
final class NativeTransferTooltip {
    private NativeTransferTooltip() {}

    static List<Component> lines(IRecipeTransferError error, @Nullable Object candidate) {
        if (!(candidate instanceof ITooltipBuilder builder)) return List.of();
        error.getTooltip(builder);
        var lines = new ArrayList<Component>();
        for (var line : builder.getLines()) {
            line.left().ifPresent(text -> lines.add(text instanceof Component component
                    ? component : Component.literal(text.getString())));
        }
        return lines;
    }
}
