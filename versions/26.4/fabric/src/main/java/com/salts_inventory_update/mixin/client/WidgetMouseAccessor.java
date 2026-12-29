package com.salts_inventory_update.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiGraphicsExtractor.class)
public interface WidgetMouseAccessor {
    @Accessor("mouseX") int salts$getMouseX();
    @Accessor("mouseY") int salts$getMouseY();
    @Mutable @Accessor("mouseX") void salts$setMouseX(int x);
    @Mutable @Accessor("mouseY") void salts$setMouseY(int y);
}
