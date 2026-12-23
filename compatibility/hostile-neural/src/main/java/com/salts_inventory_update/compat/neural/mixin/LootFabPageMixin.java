package com.salts_inventory_update.compat.neural.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.neural.NeuralWindow;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The visible Next button is computed by dividing by nine, so supply the
 * final addressable drop index. A full last row must not expose an empty page. */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.hostilenetworks.gui.LootFabScreen", remap = false)
abstract class LootFabPageMixin {
    @Shadow private int currentPage;

    @Redirect(method = {"render", "extractRenderState", "m_88315_"},
            at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0))
    private int siu$lastDrop(List<?> drops) {
        if (DesktopNativeRenderTarget.current().isEmpty()) return drops.size();
        int last = NeuralWindow.lastDrop(drops.size());
        currentPage = Math.min(currentPage, last / 9);
        return last;
    }
}
