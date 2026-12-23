package com.salts_inventory_update.compat.apotheosis.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.apotheosis.ApothUpdates;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.simple.SimpleChannel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {
    "dev.shadowsoffire.apotheosis.ench.table.ApothEnchantmentMenu",
    "dev.shadowsoffire.apotheosis.adventure.affix.augmenting.AugmentingMenu"
}, remap = false)
public abstract class ApothRepliesMixin {
    @WrapOperation(method = {"lambda$gatherStats$3", "lambda$slotsChanged$1", "lambda$m_6199_$1", "clickMenuButton", "m_6366_"},
        at = @At(value = "INVOKE", target =
        "Ldev/shadowsoffire/placebo/network/PacketDistro;sendTo(Lnet/minecraftforge/network/simple/SimpleChannel;"
        + "Ljava/lang/Object;Lnet/minecraft/world/entity/player/Player;)V"), remap = false)
    private void siu$deliver(SimpleChannel channel, Object packet, Player player, Operation<Void> original) {
        if (!ApothUpdates.capture((AbstractContainerMenu) (Object) this, player, packet))
            original.call(channel, packet, player);
    }
}
