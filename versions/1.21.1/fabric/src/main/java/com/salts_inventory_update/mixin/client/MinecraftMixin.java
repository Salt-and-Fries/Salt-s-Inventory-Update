package com.salts_inventory_update.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.salts_inventory_update.SaltsInventoryRuntime;
import com.salts_inventory_update.client.CreativeHotbarShortcut;
import com.salts_inventory_update.client.InventoryDesktopScreen;
import com.salts_inventory_update.internal.desktop.MouseHand;
import com.salts_inventory_update.debug.DesktopDebug;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public Options options;

    @Shadow
    public @Nullable Screen screen;

    @Redirect(method = "startUseItem", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;useItem(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"))
    private net.minecraft.world.InteractionResult salts_inventory_update$scopedCursorItem(
            net.minecraft.client.multiplayer.MultiPlayerGameMode mode, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand) {
        return MouseHand.use(player, hand, () -> mode.useItem(player, hand));
    }

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$guardSingletonDesktopScreen(@Nullable Screen screen, CallbackInfo ci) {
        var nativeViewClient = (Minecraft)(Object)this;
        if (screen != null && MouseHand.usingItem(nativeViewClient.player)) {
            ci.cancel();
            return;
        }
        if (com.salts_inventory_update.api.client.desktop.DesktopScreenInterceptors.dispatch(nativeViewClient, screen)) {
            ci.cancel(); return;
        }
        if (com.salts_inventory_update.client.NativeContainerView.changingScreen(nativeViewClient, screen)) {
            ci.cancel(); return;
        }
        if (InventoryDesktopScreen.replaceVanillaCreativeScreen((Minecraft) (Object) this, screen)) {
            ci.cancel();
            return;
        }

        if (screen instanceof InventoryDesktopScreen incoming && this.screen == incoming) {
            ci.cancel();
        }
    }

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void salts_inventory_update$openWindowedInventory(CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        CreativeHotbarShortcut.beforeWorldInput(minecraft, minecraft.screen == null);
        if (!SaltsInventoryRuntime.isEnabled()) {
            return;
        }

        while (this.options.keyInventory.consumeClick()) {
            DesktopDebug.trace("client consumed legacy inventory key click; release/hold controller owns E");
        }
    }

    @Inject(method = "setScreen", at = @At("RETURN"))
    private void salts_inventory_update$finishedNativeSwitch(@Nullable Screen screen, CallbackInfo ci) {
        var minecraft = (Minecraft)(Object)this;
        com.salts_inventory_update.client.NativeContainerView.changedScreen();
        if (!com.salts_inventory_update.client.DesktopTopTab.available(minecraft))
            com.salts_inventory_update.client.DesktopTopTab.reset();
    }
}
