package com.salts_inventory_update.mixin.server;

import java.util.OptionalInt;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.salts_inventory_update.server.DesktopContainerSessions;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "openItemGui", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$rejectCursorBook(net.minecraft.world.item.ItemStack stack,
            net.minecraft.world.InteractionHand hand, CallbackInfo ci) {
        if (com.salts_inventory_update.internal.desktop.MouseHand.usingItem((ServerPlayer) (Object) this)) ci.cancel();
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void salts_inventory_update$closeDesktopSessionsBeforeDeath(DamageSource source, CallbackInfo ci) {
        DesktopContainerSessions.beforePlayerReplacement((ServerPlayer) (Object) this);
    }

    @Inject(method = "openMenu(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$openDesktopMenu(MenuProvider provider, CallbackInfoReturnable<OptionalInt> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (DesktopContainerSessions.shouldCapture(player)) {
            OptionalInt desktopSession = DesktopContainerSessions.captureNativeMenuSession(player, provider, null);
            if (desktopSession != null) {
                cir.setReturnValue(desktopSession);
                cir.cancel();
            }
        }
    }

    // This overload is supplied by NeoForge. A strict descriptor selector is
    // required: permissive string remapping can otherwise select vanilla's
    // one-argument openMenu when the optional overload is absent on Fabric.
    @Inject(target=@org.spongepowered.asm.mixin.injection.Desc(value="openMenu",args={MenuProvider.class,java.util.function.Consumer.class},ret=OptionalInt.class),at=@At("HEAD"),cancellable=true,require=0,remap=false)
    private void salts_inventory_update$extendedDesktopMenu(MenuProvider provider,java.util.function.Consumer<net.minecraft.network.RegistryFriendlyByteBuf> writer,CallbackInfoReturnable<OptionalInt> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (!DesktopContainerSessions.shouldCapture(player)) return;
        OptionalInt result = DesktopContainerSessions.captureNativeMenuSession(player, provider, writer);
        if (result != null) {
            cir.setReturnValue(result);
        } else if (DesktopContainerSessions.hasActiveSessionTransition(player)) {
            // Falling through would remove the temporarily bound owner of a rejected transition.
            cir.setReturnValue(OptionalInt.empty());
        }
    }

    @Inject(method = "openHorseInventory", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$openDesktopHorseInventory(AbstractHorse horse, Container container, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (DesktopContainerSessions.shouldCapture(player)) {
            DesktopContainerSessions.openHorseSession(player, horse, container);
            ci.cancel();
        }
    }

    @Inject(method = "sendMerchantOffers", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$sendDesktopMerchantOffers(int containerId, MerchantOffers offers, int villagerLevel, int villagerXp, boolean showProgress, boolean canRestock, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (DesktopContainerSessions.sendMerchantOffers(player, containerId, offers, villagerLevel, villagerXp, showProgress, canRestock)) {
            ci.cancel();
        }
    }
}
