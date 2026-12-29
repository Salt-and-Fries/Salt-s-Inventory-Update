package com.salts_inventory_update.mixin.client;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentAccessor {
    @Accessor("searchBox")
    EditBox salts_inventory_update$getSearchBox();

    @Accessor("tabBar")
    TabNavigationBar salts_inventory_update$getTabBar();

    @Accessor("overlay")
    OverlayRecipeComponent salts_inventory_update$getOverlay();

    default List<AbstractWidget> salts_inventory_update$getTabButtons() {
        var bar = salts_inventory_update$getTabBar();
        return bar == null ? List.of() : bar.children().stream()
                .filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast).toList();
    }

    @Accessor("filterButton")
    CycleButton<Boolean> salts_inventory_update$getFilterButton();

    @Accessor("recipeBookPage")
    RecipeBookPage salts_inventory_update$getRecipeBookPage();
}
