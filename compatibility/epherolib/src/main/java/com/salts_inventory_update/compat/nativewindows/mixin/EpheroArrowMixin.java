package com.salts_inventory_update.compat.nativewindows.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.21.1 ships standalone textures, but asks the GUI atlas for nonexistent sprite ids. */
@Pseudo
@Mixin(targets = "com.epherical.epherolib.client.SmallIconButton", remap = false)
abstract class EpheroArrowMixin extends Button {
    @Unique private static final ResourceLocation SIU_BUTTON = siu$texture("small_button");
    @Unique private static final ResourceLocation SIU_HIGHLIGHT = siu$texture("small_button_highlight");
    @Unique private static final ResourceLocation SIU_UP = siu$texture("arrow_up");
    @Unique private static final ResourceLocation SIU_DOWN = siu$texture("arrow_down");
    @Unique private ResourceLocation siu$arrow;

    private EpheroArrowMixin(int x, int y, int w, int h, Component text, OnPress press, CreateNarration narration) {
        super(x, y, w, h, text, press, narration);
    }

    @Unique
    private static ResourceLocation siu$texture(String name) {
        return ResourceLocation.fromNamespaceAndPath("epherolib", "textures/gui/widgets/" + name + ".png");
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void siu$rememberIcon(int x, int y, int w, int h, Component text, OnPress press,
                                  CreateNarration narration, @Coerce Object icon, CallbackInfo ci) {
        // The two-argument WidgetSprites constructor aliases disabled() to enabled().
        siu$arrow = icon instanceof Enum<?> value && value.name().equals("INCREMENT") ? SIU_UP : SIU_DOWN;
    }

    @Inject(method = {"renderWidget", "method_48579"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$drawArrow(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        graphics.setColor(1, 1, 1, alpha);
        try {
            graphics.blit(active && isHoveredOrFocused() ? SIU_HIGHLIGHT : SIU_BUTTON,
                    getX(), getY(), 0, 0, 9, 9, 9, 9);
            graphics.blit(siu$arrow, getX() + 2, getY() + 2, 0, 0, 5, 5, 5, 5);
        } finally {
            graphics.setColor(1, 1, 1, 1);
        }
        ci.cancel();
    }
}
