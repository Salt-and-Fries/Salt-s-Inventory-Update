package com.salts_inventory_update.compat.refined.mixin;

import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** These two factories use Forge's null opening buffer for a held upgrade.
 * A desktop snapshot represents that absence as zero bytes. A grid-mounted
 * upgrade always supplies both the grid stack and its socket index. */
@Pseudo
@Mixin(targets = "com.ultramega.rsinsertexportupgrade.registry.ModMenuTypes", remap = false)
abstract class ClassicUpgradeFactoryMixin {
    @ModifyVariable(method = {"lambda$static$0", "lambda$static$2"}, at = @At("HEAD"),
            argsOnly = true, ordinal = 0, remap = false, require = 2)
    private static FriendlyByteBuf siu$standalone(FriendlyByteBuf data) {
        return data != null && !data.isReadable() ? null : data;
    }
}
