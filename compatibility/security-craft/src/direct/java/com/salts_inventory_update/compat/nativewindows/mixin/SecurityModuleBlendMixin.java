package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** Preserve destination opacity beneath the half-opacity module hints. The
 * desktop composites the captured face once more over the world. */
@Pseudo
@Mixin(targets = "net.geforcemods.securitycraft.util.ClientUtils", remap = false)
abstract class SecurityModuleBlendMixin {
    @WrapOperation(method = "drawTexture", at = {
            @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V"),
            @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V"),
            @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferUploader;m_231202_(Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V")})
    private static void siu$moduleOpacity(@Coerce Object mesh, Operation<Void> upload) {
        if (!(Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> view)
                || DesktopClientApi.findHostedMenu(view.getMenu().containerId, view.getMenu().getType()) != view.getMenu()) {
            upload.call(mesh);
            return;
        }
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        try {
            upload.call(mesh);
        } finally {
            // renderModuleInfo selects the default blend function before drawing each icon.
            RenderSystem.defaultBlendFunc();
        }
    }
}
