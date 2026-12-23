package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import com.salts_inventory_update.compat.nativewindows.CitizenWindow;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Skip only the vanilla name already shown in the title. The publisher still draws its status icon. */
@Pseudo
@Mixin(targets = "com.minecolonies.core.client.render.RenderBipedCitizen", remap = false)
abstract class CitizenNameMixin {
    @WrapWithCondition(method = "renderNameTag", at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/MobRenderer;m_7649_"
                + "(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/network/chat/Component;"
                + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"),
        @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/MobRenderer;renderNameTag"
                + "(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/network/chat/Component;"
                + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    }, require = 1, remap = false)
    private boolean siu$worldName(MobRenderer<?, ?> renderer, Entity citizen, Component text, PoseStack pose,
            MultiBufferSource source, int light) {
        return CitizenWindow.showWorldName(citizen);
    }
}
