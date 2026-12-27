package com.salts_inventory_update.compat.railcraft.mixin;

import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.1.11 restores the pages but initializes the title to an empty string.
 * Both page and title edits send that same field to the server. */
@Pseudo
@Mixin(targets = "mods.railcraft.client.gui.screen.RoutingTableBookScreen", remap = false)
abstract class RoutingBookMixin {
    @Shadow @Final private ItemStack book;
    @Shadow @Final private TextFieldHelper titleEdit;
    @Shadow private String title;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void siu$loadTitle(CallbackInfo ci) {
        if (!title.isEmpty() || !ModList.get().getModContainerById("railcraft").orElseThrow()
                .getModInfo().getVersion().toString().equals("1.1.11")) return;
        var tag = book.getTag();
        if (tag == null) return;
        title = tag.getString("title");
        titleEdit.setCursorToEnd();
    }
}
