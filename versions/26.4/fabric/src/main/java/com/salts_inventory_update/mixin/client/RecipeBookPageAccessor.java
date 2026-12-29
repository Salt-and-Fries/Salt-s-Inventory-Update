package com.salts_inventory_update.mixin.client;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeBookPage.class)
public interface RecipeBookPageAccessor {
    @Accessor("buttons")
    java.util.List<AbstractWidget> salts_inventory_update$getButtons();

    default void salts_inventory_update$listButtons(Consumer<AbstractWidget> visitor) {
        salts_inventory_update$getButtons().forEach(visitor);
    }

    @Accessor("forwardButton")
    ImageButton salts_inventory_update$getForwardButton();

    @Accessor("backButton")
    ImageButton salts_inventory_update$getBackButton();
}
