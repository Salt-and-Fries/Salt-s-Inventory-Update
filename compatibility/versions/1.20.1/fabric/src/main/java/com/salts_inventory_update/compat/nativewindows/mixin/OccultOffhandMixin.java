package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** 1.158.0 uses the Curios sentinel for offhand use. Supply the physical
 * slot to both its server menu and its opening data so stillValid checks
 * the bag that was opened. Equipped bags have their own packet path. */
@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.common.item.storage.SatchelItem", remap = false)
abstract class OccultOffhandMixin {
    @ModifyConstant(method = {"use", "m_7203_"}, constant = @Constant(intValue = -1),
            remap = false, require = 1, allow = 1)
    private int siu$offhandSource(int slot, Level level, Player player, InteractionHand hand) {
        return hand == InteractionHand.OFF_HAND && player instanceof ServerPlayer server && DesktopSessions.shouldCapture(server)
                ? Inventory.SLOT_OFFHAND : slot;
    }
}

