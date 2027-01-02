package com.salts_inventory_update.compat.apotheosis.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopWindowHandle;
import com.salts_inventory_update.compat.apotheosis.EnchantingInfoView;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "dev.shadowsoffire.apothic_enchanting.table.ApothEnchantmentScreen", remap = false)
abstract class EnchantingInfoMixin {
    @Unique private WeakReference<DesktopWindowHandle> siu$info;

    @Redirect(method = "mouseClicked", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;pushGuiLayer(Lnet/minecraft/client/gui/screens/Screen;)V"))
    private void siu$enchantingInformation(Minecraft client, Screen info) {
        var parent = (AbstractContainerScreen<?>) (Object) this;
        if (client.screen != parent && parent.getMenu() instanceof EnchantmentMenu menu) {
            var current = siu$info == null ? null : siu$info.get();
            if (current != null && current.isOpen()) {
                current.focus();
                return;
            }
            var opened = EnchantingInfoView.open(menu, info);
            if (opened != null) {
                siu$info = new WeakReference<>(opened);
                return;
            }
        }
        client.pushGuiLayer(info);
    }
}
