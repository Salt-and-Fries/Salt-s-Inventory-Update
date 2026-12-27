package com.salts_inventory_update.compat.modular.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.modular.RouterRelease;
import java.util.List;
import me.desht.modularrouters.logic.filter.matchers.InspectionMatcher;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The comparison codec supports more entries than the six delete controls.
 * Keep Match Any/All clear and only page the labels and Delete indices. */
@Pseudo
@Mixin(targets = "me.desht.modularrouters.client.gui.filter.InspectionFilterScreen", remap = false)
abstract class InspectionRowsMixin extends Screen {
    @Shadow private int xPos, yPos;
    @Shadow private InspectionMatcher.ComparisonList comparisonList;
    @Unique private Button siu$previous, siu$next;
    @Unique private List<?> siu$rows;
    @Unique private int siu$first;

    protected InspectionRowsMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void siu$init(CallbackInfo ci) {
        if (!RouterRelease.COMPONENT_FILTERS) return;
        siu$previous = addRenderableWidget(Button.builder(Component.literal("▲"), b -> siu$move(-6))
                .bounds(xPos + 130, yPos + 167, 18, 20).build());
        siu$next = addRenderableWidget(Button.builder(Component.literal("▼"), b -> siu$move(6))
                .bounds(xPos + 150, yPos + 167, 18, 20).build());
        siu$move(0);
    }

    @Inject(method = "resync", at = @At("RETURN"))
    private void siu$refresh(CallbackInfo ci) {
        if (siu$previous != null) siu$move(0);
    }

    @Unique private void siu$move(int delta) {
        var rows = comparisonList.items();
        int end = Math.max(0, rows.size() - 6);
        siu$first = Math.max(0, Math.min(end, siu$first + delta));
        siu$previous.visible = siu$next.visible = end > 0;
        siu$previous.active = siu$first > 0;
        siu$next.active = siu$first < end;
        siu$rows = end == 0 ? null : List.copyOf(rows.subList(siu$first, siu$first + 6));
    }

    @ModifyExpressionValue(method = {"render", "extractRenderState"}, at = @At(value = "INVOKE", target =
            "Lme/desht/modularrouters/logic/filter/matchers/InspectionMatcher$ComparisonList;items()Ljava/util/List;"))
    private List<?> siu$visibleRows(List<?> rows) {
        return siu$rows == null ? rows : siu$rows;
    }

    @ModifyVariable(method = "removeEntry", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int siu$selectedRow(int visibleIndex) {
        return siu$first + visibleIndex;
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (siu$rows == null || vertical == 0 || x < xPos + 8 || x >= xPos + 168 || y < yPos + 52 || y >= yPos + 164)
            return super.mouseScrolled(x, y, horizontal, vertical);
        siu$move(vertical < 0 ? 1 : -1);
        return true;
    }
}
