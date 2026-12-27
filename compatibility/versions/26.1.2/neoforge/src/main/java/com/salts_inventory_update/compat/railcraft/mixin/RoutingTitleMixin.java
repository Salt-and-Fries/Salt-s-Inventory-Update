package com.salts_inventory_update.compat.railcraft.mixin;

import com.salts_inventory_update.compat.railcraft.RoutingTitles;
import java.util.List;
import mods.railcraft.client.gui.screen.RoutingTableBookScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mods.railcraft.client.gui.screen.RoutingTableBookTitleScreen", remap = false)
abstract class RoutingTitleMixin {
    @Shadow private String titleValue;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void siu$loadName(RoutingTableBookScreen parent, Player owner, InteractionHand hand, List<String> pages,
                              CallbackInfo ci) {
        if (titleValue.isEmpty()) titleValue = RoutingTitles.saved(owner.getItemInHand(hand)).orElse("");
    }
}
