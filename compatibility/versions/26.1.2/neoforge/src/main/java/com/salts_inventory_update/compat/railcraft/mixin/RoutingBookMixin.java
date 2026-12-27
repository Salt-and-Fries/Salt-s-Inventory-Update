package com.salts_inventory_update.compat.railcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.railcraft.RoutingTitles;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Page saves overwrite both copies of the title with Optional.empty().
 * Naming is a separate screen and still uses its own value. */
@Pseudo
@Mixin(targets = "mods.railcraft.client.gui.screen.RoutingTableBookScreen", remap = false)
abstract class RoutingBookMixin {
    @Shadow @Final private ItemStack book;

    @ModifyExpressionValue(method = {"saveChanges", "updateLocalCopy"}, require = 0,
            at = @At(value = "INVOKE", target = "Ljava/util/Optional;empty()Ljava/util/Optional;"))
    private Optional<String> siu$keepName(Optional<String> original) {
        return original.isPresent() ? original : RoutingTitles.saved(book);
    }
}
