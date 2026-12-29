package com.salts_inventory_update.compat.emi;

import com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess.RecipeButton;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.bom.BoM;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.runtime.EmiHistory;
import dev.emi.emi.screen.BoMScreen;
import dev.emi.emi.widget.RecipeButtonWidget;
import dev.emi.emi.widget.RecipeDefaultButtonWidget;
import dev.emi.emi.widget.RecipeScreenshotButtonWidget;
import dev.emi.emi.widget.RecipeTreeButtonWidget;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

/** Keep EMI in charge of default recipes, tree selection, tooltips and screenshot export. */
final class EmiRecipeActions {
    private EmiRecipeActions() {}

    static List<RecipeButton> buttons(EmiRecipe recipe, boolean fill) {
        var buttons = new ArrayList<RecipeButton>(3);
        int slot = fill ? 1 : 0;
        if (recipe.supportsRecipeTree()) {
            if (EmiConfig.recipeTreeButton) buttons.add(new Action(new TreeButton(recipe), slot++));
            if (EmiConfig.recipeDefaultButton) buttons.add(new Action(new RecipeDefaultButtonWidget(0, 0, recipe), slot));
        }
        if (EmiConfig.recipeScreenshotButton) buttons.add(new Action(new RecipeScreenshotButtonWidget(0, 0, recipe), -1));
        return buttons;
    }

    private record Action(RecipeButtonWidget widget, int position) implements RecipeButton {
        @Override public int slot(int index) { return position; }
        @Override public boolean update() { return true; }
        @Override public boolean active() { return true; }
        @Override public boolean pressed() { return false; }
        @Override public boolean drawsFrame() { return true; }
        @Override public List<Component> tooltip() { return List.of(); }

        @Override
        public boolean renderTooltip(GuiGraphicsExtractor graphics, int x, int y) {
            var lines = widget.getTooltip(6, 6);
            if (!lines.isEmpty()) graphics.setClientTooltipForNextFrame(Minecraft.getInstance().font, lines, x, y);
            return true;
        }

        @Override
        public void render(GuiGraphicsExtractor graphics, int x, int y, int size, int mx, int my, float ticks) {
            var gui = graphics.unwrap();
            gui.pose().pushPose();
            try {
                gui.pose().translate(x, y, 0);
                ((Renderable) widget).render(gui, mx - x, my - y, ticks);
            } finally {
                gui.pose().popPose();
            }
        }

        @Override
        public boolean press(MouseButtonEvent event, boolean simulate) {
            return event.button() == 0 && (simulate || widget.mouseClicked(6, 6, event.button()));
        }
    }

    private static final class TreeButton extends RecipeTreeButtonWidget {
        private final EmiRecipe goal;

        TreeButton(EmiRecipe recipe) {
            super(0, 0, recipe);
            this.goal = recipe;
        }

        @Override
        public boolean mouseClicked(int x, int y, int button) {
            BoM.setGoal(goal);
            playButtonSound();
            return openTree();
        }
    }

    static boolean openTree() {
        var client = Minecraft.getInstance();
        var desktop = client.screen;
        if (desktop == null || client.player == null) return false;
        // EmiApi.viewRecipeTree only accepts handled screens and EMI's own recipe screen.
        // Supply the player's inventory for cost calculations and return to the same desktop.
        EmiHistory.clear();
        EmiHistory.push(desktop);
        client.setScreen(new BoMScreen(new InventoryScreen(client.player)) {
            @Override public void onClose() {
                EmiHistory.clear();
                client.setScreen(desktop);
            }
        });
        return true;
    }
}
