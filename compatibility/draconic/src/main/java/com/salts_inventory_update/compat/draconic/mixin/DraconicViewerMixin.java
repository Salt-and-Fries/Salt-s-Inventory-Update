package com.salts_inventory_update.compat.draconic.mixin;

import com.salts_inventory_update.compat.draconic.DraconicMachines;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Keep BrandonsCore's own viewer list until its corresponding desktop
 * menu closes. Native viewers and other tiles still use its normal rule. */
@Pseudo
@Mixin(targets = "com.brandon3055.brandonscore.blocks.TileBCore", remap = false)
abstract class DraconicViewerMixin {
    @ModifyArg(method = "getAccessingPlayers", at = @At(value = "INVOKE",
            target = "Ljava/util/Set;removeIf(Ljava/util/function/Predicate;)Z"), index = 0)
    private Predicate<Player> siu$keepViewers(Predicate<Player> departed) {
        return player -> departed.test(player) && !DraconicMachines.viewing(player, this);
    }
}
