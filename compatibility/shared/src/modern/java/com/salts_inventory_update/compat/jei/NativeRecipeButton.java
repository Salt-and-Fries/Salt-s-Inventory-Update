package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess.RecipeButton;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.buttons.IButtonState;
import mezz.jei.api.gui.buttons.IIconButtonController;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.recipe.IRecipeManager;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** JEI plugins can decline a particular recipe. Resolve once, only when its layout becomes visible. */
abstract class NativeRecipeButton implements RecipeButton, IButtonState {
    private @Nullable Supplier<IIconButtonController> factory;
    protected @Nullable IIconButtonController controller;
    protected @Nullable IDrawable icon;
    private boolean active = true;
    private boolean visible = true;
    private boolean pressed;

    static List<RecipeButton> create(IRecipeManager manager, IRecipeLayoutDrawable<?> layout,
                                     Function<Supplier<IIconButtonController>, RecipeButton> wrap) {
        var factories = manager.getRecipeButtonControllerFactories();
        if (factories.isEmpty()) return List.of();
        List<RecipeButton> result = new ArrayList<>(factories.size());
        for (var factory : factories) result.add(wrap.apply(() -> factory.createButtonController(layout)));
        return result;
    }

    NativeRecipeButton(Supplier<IIconButtonController> factory) {
        this.factory = factory;
    }

    @Override
    public boolean update() {
        if (factory != null) {
            controller = factory.get();
            factory = null;
            if (controller != null) controller.initState(this);
        }
        if (controller == null) return false;
        controller.updateState(this);
        return visible;
    }

    @Override public void setIcon(IDrawable icon) { this.icon = icon; }
    @Override public void setActive(boolean active) { this.active = active; }
    @Override public void setVisible(boolean visible) { this.visible = visible; }
    @Override public void setForcePressed(boolean pressed) { this.pressed = pressed; }
    @Override public boolean active() { return active && visible && controller != null; }
    @Override public boolean pressed() { return pressed; }

    @Override
    public List<Component> tooltip() {
        var builder = new NativeTransferTooltip();
        controller.getTooltips(builder);
        return builder.toLegacyToComponents();
    }
}
