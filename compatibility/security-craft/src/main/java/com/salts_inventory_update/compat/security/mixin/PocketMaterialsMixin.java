package com.salts_inventory_update.compat.security.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** SecurityCraft normally recounts on slotClicked, which desktop transfers bypass. */
@Pseudo
@Mixin(targets = "net.geforcemods.securitycraft.screen.BlockPocketManagerScreen", remap = false)
abstract class PocketMaterialsMixin {
    @Shadow @Final private boolean hasStorageModule;
    @Shadow private void updateMaterialInformation(boolean recount) { throw new AssertionError(); }
    @Unique private int siu$countedTick = -1;

    @Inject(method = {"renderBg", "m_7286_", "extractBackground"}, at = @At("HEAD"), require = 1)
    private void siu$refreshMaterials(CallbackInfo ci) {
        if (!hasStorageModule) return;
        // Desktop deltas can share a menu state ID. Recount the 56 cells at
        // most once per tick while visible, including server-side changes.
        var player = Minecraft.getInstance().player;
        if (player == null || player.tickCount == siu$countedTick) return;
        updateMaterialInformation(true);
        siu$countedTick = player.tickCount;
    }
}
