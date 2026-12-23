package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Include visible desktop sessions in Lootr's periodic physical-opener recount. */
@Pseudo
@Mixin(targets = {
    "noobanidus.mods.lootr.common.block.entity.LootrChestBlockEntity$1",
    "noobanidus.mods.lootr.common.block.entity.LootrBarrelBlockEntity$1",
    "noobanidus.mods.lootr.block.entities.LootrChestBlockEntity$1",
    "noobanidus.mods.lootr.block.entities.LootrBarrelBlockEntity$1",
    "net.zestyblaze.lootr.block.entities.LootrChestBlockEntity$1",
    "net.zestyblaze.lootr.block.entities.LootrBarrelBlockEntity$1"
}, remap = false)
public abstract class LootrOpenersMixin {
    @WrapMethod(method = {"isOwnContainer", "method_31679", "m_142718_"}, remap = false)
    private boolean salts$ownsLootrContainer(Player player, Operation<Boolean> original) {
        if (original.call(player)) return true;
        if (!(player instanceof ServerPlayer)) return false;

        // Lootr compares player.containerMenu against its per-player store. Run only that
        // synchronous predicate to retain the exact identity rules, including legacy tile fallback.
        return DesktopSessions.hasOpenSessionMatching(player, menu -> {
            if (!(menu instanceof ChestMenu) || menu == player.containerMenu) return false;
            var previous = player.containerMenu;
            player.containerMenu = menu;
            try {
                return original.call(player);
            } finally {
                player.containerMenu = previous;
            }
        });
    }
}
