package com.salts_inventory_update.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.salts_inventory_update.SaltsInventoryRuntime;
import com.salts_inventory_update.client.CreativeHotbarShortcut;
import com.salts_inventory_update.client.InventoryDesktopScreen;
import com.salts_inventory_update.debug.DesktopDebug;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public Options options;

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
        CreativeHotbarShortcut.beforeWorldInput(minecraft, minecraft.gui.screen() == null);
        while (this.options.keyInventory.consumeClick()) {
            DesktopDebug.trace("client consumed legacy inventory key click; release/hold controller owns E");
        }
    }

    @Inject(method = "pick", at = @At("TAIL"))
    private void salts_inventory_update$pickDesktopCursorTarget(float tickProgress, CallbackInfo ci) {
        InventoryDesktopScreen.updateDesktopCursorTarget((Minecraft) (Object) this);
    }
}
