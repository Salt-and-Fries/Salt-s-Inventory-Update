package com.salts_inventory_update.compat.circuitry.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.compat.circuitry.BoardUpdates;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.swedz.little_big_redstone.block.microchip.MicrochipBlockEntity;
import net.swedz.tesseract.neoforge.packet.CustomPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.swedz.little_big_redstone.block.microchip.MicrochipBlockEntity", remap = false)
abstract class MicrochipUpdateMixin {
    // The ordinary loop sees only player.containerMenu. Also address a
    // detached viewer at the same point, leaving the world watcher intact.
    @Inject(method = "publishUpdatePacket(Ljava/util/function/Function;Ljava/util/function/Supplier;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"))
    private void siu$share(Function<Integer, CustomPacket> board, Supplier<CustomPacket> world, CallbackInfo ci,
                           @Local Player viewer) {
        if (viewer instanceof ServerPlayer player) {
            BoardUpdates.publish((MicrochipBlockEntity) (Object) this, player, board);
        }
    }
}
