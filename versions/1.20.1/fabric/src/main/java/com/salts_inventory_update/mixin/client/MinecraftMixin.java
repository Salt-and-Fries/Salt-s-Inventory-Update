package com.salts_inventory_update.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.salts_inventory_update.SaltsInventoryRuntime;
import com.salts_inventory_update.client.CreativeHotbarShortcut;
import com.salts_inventory_update.client.DesktopMouseHandoff;
import com.salts_inventory_update.client.InventoryDesktopScreen;
import com.salts_inventory_update.debug.DesktopDebug;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Unique
    private static int salts_inventory_update$setScreenProbeLogs;
    @Unique
    private static int salts_inventory_update$handleKeybindProbeLogs;

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$guardSingletonDesktopScreen(@Nullable Screen screen, CallbackInfo ci) {
        var nativeViewClient = (Minecraft)(Object)this;
        if (com.salts_inventory_update.api.client.desktop.DesktopScreenInterceptors.dispatch(nativeViewClient, screen)) {
            ci.cancel(); return;
        }
        if (com.salts_inventory_update.client.NativeContainerView.changingScreen(nativeViewClient, screen)) {
            ci.cancel(); return;
        }
        Minecraft minecraft = (Minecraft) (Object) this;
        if (screen == null && minecraft.screen instanceof InventoryDesktopScreen) {
            ((DesktopMouseHandoff) minecraft.mouseHandler).salts_inventory_update$beginDesktopMouseHandoff();
        }
        if (salts_inventory_update$setScreenProbeLogs < 32) {
            salts_inventory_update$setScreenProbeLogs++;
            DesktopDebug.probe(
                "mixin Minecraft.setScreen incoming={} current={} runtime={}",
                screen == null ? "null" : screen.getClass().getName(),
                minecraft.screen == null ? "null" : minecraft.screen.getClass().getName(),
                SaltsInventoryRuntime.isEnabled()
            );
        }
        if (InventoryDesktopScreen.replaceVanillaCreativeScreen(minecraft, screen)) {
            ci.cancel();
            return;
        }

        if (screen instanceof InventoryDesktopScreen incoming && minecraft.screen == incoming) {
            ci.cancel();
        }
    }

    @Inject(method = "handleKeybinds", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;handleHotbarLoadOrSave(Lnet/minecraft/client/Minecraft;IZZ)V"))
    private void salts_inventory_update$usedHotbarPreset(CallbackInfo ci) {
        CreativeHotbarShortcut.usedWorldPreset();
    }

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void salts_inventory_update$openWindowedInventory(CallbackInfo ci) {
        if (!SaltsInventoryRuntime.isEnabled()) {
            return;
        }

        Minecraft minecraft = (Minecraft) (Object) this;
        CreativeHotbarShortcut.beforeWorldInput(minecraft, minecraft.screen == null);
        int consumed = 0;
        while (minecraft.options.keyInventory.consumeClick()) {
            consumed++;
            DesktopDebug.trace("client consumed legacy inventory key click; release/hold controller owns E");
        }
        if (consumed > 0 || salts_inventory_update$handleKeybindProbeLogs < 8) {
            salts_inventory_update$handleKeybindProbeLogs++;
            DesktopDebug.probe(
                "mixin Minecraft.handleKeybinds runtime={} screen={} consumedInventoryClicks={}",
                SaltsInventoryRuntime.isEnabled(),
                minecraft.screen == null ? "null" : minecraft.screen.getClass().getName(),
                consumed
            );
        }
    }

    @Inject(method = "runTick", at = @At("TAIL"))
    private void salts_inventory_update$advanceDesktopMouseHandoffFrame(boolean renderLevel, CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        ((DesktopMouseHandoff) minecraft.mouseHandler).salts_inventory_update$advanceDesktopMouseHandoffFrame();
    }


    @Inject(method = "setScreen", at = @At("RETURN"))
    private void salts_inventory_update$finishedNativeSwitch(@Nullable Screen screen, CallbackInfo ci) {
        var minecraft = (Minecraft)(Object)this;
        com.salts_inventory_update.client.NativeContainerView.changedScreen();
        if (!com.salts_inventory_update.client.DesktopTopTab.available(minecraft))
            com.salts_inventory_update.client.DesktopTopTab.reset();
    }
}
