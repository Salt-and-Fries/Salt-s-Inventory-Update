package com.salts_inventory_update.compat.jewelry.mixin;

import com.salts_inventory_update.compat.jewelry.JewelryStation;
import com.salts_inventory_update.compat.jewelry.JewelryTemplate;
import io.redspace.ironsjewelry.block.jewelcrafting_station.JewelcraftingStationScreen;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Follow the original localized preview, including the space reserved for the rotating item.
 * Only measure on the publisher's cache refresh. Never retain a screen, font or tooltip. */
@Pseudo
@Mixin(targets = "io.redspace.ironsjewelry.block.jewelcrafting_station.JewelcraftingStationScreen", remap = false)
public abstract class JewelryPreviewMixin {
    @Inject(method = "renderItemPreview", at = @At(value = "INVOKE",
        target = "Ljava/util/List;addAll(Ljava/util/Collection;)Z", shift = At.Shift.AFTER))
    private void siu$measurePreview(CallbackInfo callback) {
        var screen = (JewelcraftingStationScreen) (Object) this;
        var lines = screen.INFO_PAGE_CACHE;
        var font = Minecraft.getInstance().font;
        int width = 0;
        for (var line : lines) width = Math.max(width, font.width(line));
        ((JewelryStation) screen.getMenu()).siu$previewSize(lines.isEmpty() ? 0 : width + 8,
            JewelryTemplate.previewHeight(lines));
    }
}
