package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.compat.nativewindows.OccultStorage;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {
    "com.klikli_dev.occultism.common.container.storage.StorageControllerContainer",
    "com.klikli_dev.occultism.common.container.storage.StableWormholeContainer",
    "com.klikli_dev.occultism.common.container.storage.StorageRemoteContainer"
}, remap = false)
abstract class OccultCheckMixin {
    @WrapMethod(method = {"stillValid", "m_6875_"}, remap = false)
    private boolean siu$periodicSync(Player player, Operation<Boolean> original) {
        var menu = (AbstractContainerMenu) (Object) this;
        if (player.containerMenu == menu || !(player instanceof net.minecraft.server.level.ServerPlayer)) return original.call(player);
        return OccultStorage.checking(menu, () -> original.call(player));
    }
}
