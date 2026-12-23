package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.ArsLecternSources;
import java.util.OptionalInt;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.hollingsworth.arsnouveau.common.block.tile.StorageLecternTile", remap = false)
abstract class ArsLecternSourceMixin {
    @WrapOperation(method = "openMenu", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;openMenu("
                    + "Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;"),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;m_5893_("
                    + "Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;")
    }, require = 1)
    private OptionalInt siu$lectern(Player player, MenuProvider main, Operation<OptionalInt> original) {
        return ArsLecternSources.open((BlockEntity) (Object) this, player, main, () -> original.call(player, main));
    }
}
