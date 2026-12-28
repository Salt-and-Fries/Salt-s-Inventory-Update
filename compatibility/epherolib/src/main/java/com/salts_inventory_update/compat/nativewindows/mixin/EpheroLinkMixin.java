package com.salts_inventory_update.compat.nativewindows.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** Preserve the library's callbacks and render the two logos from their original PNGs. */
@Pseudo
@Mixin(targets = {"com.epherical.epherolib.client.widgets.DiscordButton",
        "com.epherical.epherolib.client.widgets.PatreonButton"}, remap = false)
abstract class EpheroLinkMixin extends ImageButton {
    @Unique private static final ResourceLocation SIU_DISCORD = siu$link("disc_logo");
    @Unique private static final ResourceLocation SIU_DISCORD_HOVER = siu$link("disc_logo_highlight");
    @Unique private static final ResourceLocation SIU_PATREON = siu$link("pat_logo");
    @Unique private static final ResourceLocation SIU_PATREON_HOVER = siu$link("pat_logo_highlight");

    private EpheroLinkMixin(int x, int y, int w, int h, WidgetSprites sprites, OnPress press) {
        super(x, y, w, h, sprites, press);
    }

    @Unique
    private static ResourceLocation siu$link(String name) {
        return ResourceLocation.fromNamespaceAndPath("epherolib", "textures/gui/links/" + name + ".png");
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean discord = sprites.enabled().getPath().equals("textures/gui/links/disc_logo");
        boolean hover = active && isHoveredOrFocused();
        var texture = discord ? (hover ? SIU_DISCORD_HOVER : SIU_DISCORD)
                : (hover ? SIU_PATREON_HOVER : SIU_PATREON);
        graphics.blit(texture, getX(), getY(), 0, 0, getWidth(), getHeight(), getWidth(), getHeight());
    }
}
