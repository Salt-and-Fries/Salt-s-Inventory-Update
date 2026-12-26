package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Moonlight's scheduled recount must see a gift's user until its one corresponding stopOpen. */
@Pseudo
@Mixin(targets = {
    "net.mehvahdjukaar.supplementaries.common.block.tiles.OpeneableContainerBlockEntity$ContainerCounter",
    "net.mehvahdjukaar.moonlight.api.block.OpenableContainerBlockTile$ContainerCounter"
}, remap = false)
abstract class MoonlightOpenersMixin {
    @WrapMethod(method = {"isOwnContainer", "method_31679", "m_142718_"}, remap = false)
    private boolean salts$ownsOpenBlock(Player player, Operation<Boolean> original) {
        if (original.call(player)) return true;
        if (!(player instanceof ServerPlayer)) return false;

        // Both releases compare their IContainerProvider's container to the exact tile by identity.
        // Limit the substitution to that synchronous predicate, preserving access and validity checks.
        return DesktopSessions.hasOpenSessionMatching(player, candidate -> {
            var current = player.containerMenu;
            if (candidate == current) return false;
            player.containerMenu = candidate;
            try {
                return original.call(player);
            } finally {
                player.containerMenu = current;
            }
        });
    }
}
