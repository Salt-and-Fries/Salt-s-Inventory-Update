package com.salts_inventory_update.compat.neural.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import com.salts_inventory_update.compat.neural.NeuralWindow;
import dev.shadowsoffire.hostilenetworks.gui.DataCenterMenu;
import dev.shadowsoffire.hostilenetworks.gui.DataCenterScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/** NeoForge's push/pop GUI layer stack is separate from the desktop.
 * Both Back and Esc must restore the same session after editing. */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.hostilenetworks.gui.DataCenterFabConfigScreen", remap = false)
abstract class DataCenterDialogMixin implements DesktopNativeDialog {
    @Shadow @Final private DataCenterMenu parent;
    @Shadow private int currentPage;
    @Unique private @Nullable Screen siu$owner;

    @Redirect(method = {"render", "extractRenderState"},
            at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0))
    private int siu$lastDrop(java.util.List<?> drops) {
        if (siu$owner == null) return drops.size();
        int last = NeuralWindow.lastDrop(drops.size());
        currentPage = Math.min(currentPage, last / 9);
        return last;
    }

    // A native layer has the dark parent behind its cycling model name. A desktop
    // dialog can be over bright sky, so request the built-in text shadow there.
    @ModifyConstant(method = "renderLabels", constant = @Constant(intValue = 0), require = 1, allow = 1)
    private int siu$modelNameShadow(int shadow) {
        return siu$owner == null ? shadow : 1;
    }

    @Override public @Nullable Screen desktopNativeParent(@Nullable Screen inputOwner) {
        if (!(inputOwner instanceof DataCenterScreen screen) || screen.getMenu() != parent) return null;
        return siu$owner = screen;
    }

    @Redirect(method = {"onClose", "mouseClicked"}, remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;popGuiLayer()V"), require = 2)
    private void siu$restoreOwner(Minecraft minecraft) {
        if (siu$owner == null) minecraft.popGuiLayer();
        else minecraft.setScreen(siu$owner);
    }
}
