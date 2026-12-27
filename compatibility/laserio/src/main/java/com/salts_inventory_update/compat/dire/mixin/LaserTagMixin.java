package com.salts_inventory_update.compat.dire.mixin;

import com.salts_inventory_update.compat.nativewindows.LaserWindows;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** LaserIO stores a page-relative index. On a new page the same index
 * can name an unrelated tag or lie beyond the displayed sublist. */
@Pseudo
@Mixin(targets = {
        "com.direwolf20.laserio.client.screens.FilterTagScreen",
        "com.direwolf20.laserio.client.screens.FilterNBTScreen"
}, remap = false)
abstract class LaserTagMixin implements LaserWindows.TagList {
    @Shadow(remap = false) private int selectedSlot;
    @Shadow(remap = false) private int overSlot;
    @Shadow(remap = false) private int page;
    @Shadow(remap = false) List<String> displayTags;
    @Unique private int siu$drawnPage;
    @Unique private String siu$selectedTag;

    // Called exclusively by the hosted pointer route, before the native
    // screen handles a row, an edit button or the sample slot.
    @Override public void siu$pointAtTag(double x, double y) {
        overSlot = -1;
        if (page != siu$drawnPage || displayTags == null) {
            siu$clearTag();
            return;
        }
        // Both editors use x=7..167 with 8-high hit boxes on a 10-unit pitch.
        if (x < 7 || x > 167 || y < 45 || (y - 45) % 10 > 8) return;
        int row = (int) ((y - 45) / 10);
        if (row >= displayTags.size()) return;
        overSlot = row;
        siu$selectedTag = displayTags.get(row);
    }

    // The publisher sorts stored and sample tags and clamps the page
    // immediately before this iteration. Invalidate before drawing a
    // selection over a different row, including changes on the same page.
    @Inject(method = {"render", "m_88315_", "extractRenderState"}, at = @At(value = "INVOKE",
            target = "Ljava/util/List;iterator()Ljava/util/Iterator;"), remap = false)
    private void siu$beforeRows(CallbackInfo ci) {
        if (siu$selectedTag != null && (page != siu$drawnPage || selectedSlot < 0
                || selectedSlot >= displayTags.size() || !siu$selectedTag.equals(displayTags.get(selectedSlot))))
            siu$clearTag();
        siu$drawnPage = page;
    }

    @Unique private void siu$clearTag() {
        selectedSlot = -1;
        siu$selectedTag = null;
    }
}
