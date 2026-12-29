package com.salts_inventory_update.compat.emi;

import com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess.Edge;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTab;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTabKind;
import com.salts_inventory_update.api.client.recipebrowser.RecipeShelf;
import dev.emi.emi.api.recipe.EmiPlayerInventory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.config.SidebarSide;
import dev.emi.emi.config.SidebarType;
import dev.emi.emi.runtime.EmiSidebars;
import dev.emi.emi.screen.EmiScreenManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

final class EmiShelf implements RecipeShelf {
    private final RuntimeEmiRecipeBrowserAccess browser;
    private EmiPlayerInventory inventory;
    private List<EmiIngredient> craftables = List.of();

    EmiShelf(RuntimeEmiRecipeBrowserAccess browser) { this.browser = browser; }

    @Override public int preferredWidth(int screenWidth) { return Math.min(216, (screenWidth - 180) / 2) + 2; }

    private static EmiScreenManager.SidebarPanel panel(Edge edge) {
        return EmiScreenManager.getPanelFor(SidebarSide.valueOf(edge.name()));
    }

    @Override
    public Layout layout(Edge edge, boolean catalog, Box area, boolean empty) {
        int width = (area.width() - 2) / 18 * 18;
        int x = edge == Edge.RIGHT ? area.right() - 2 - width : area.x() + 2;
        int y = area.y() + 2;
        var buttons = new ArrayList<Tool>();
        buttons.add(new Tool(Action.MODE, new Box(x + 18, y - 1, 16, 16), edge));
        int end = area.bottom() - 2;
        var search = Box.EMPTY;
        if (edge == Edge.LEFT) {
            int buttonX = x;
            if (EmiConfig.emiConfigButtonVisibility.resolve(true)) {
                buttons.add(new Tool(Action.SETTINGS, new Box(buttonX, end - 20, 20, 20), edge));
                buttonX += 22;
            }
            if (EmiConfig.recipeTreeButtonVisibility.resolve(true))
                buttons.add(new Tool(Action.TREE, new Box(buttonX, end - 20, 20, 20), edge));
            if (buttons.size() > 1) end -= 22;
        } else if (edge == Edge.RIGHT) {
            search = new Box(x, end - 20, width, 20);
            end -= 22;
        }
        return new Layout(new Box(x, y + 18, width, end - y - 18),
            new Box(x, y, 16, 16), new Box(x + width - 16, y, 16, 16), y + 3, search, buttons);
    }

    @Override
    public List<RecipeBrowserEntry> entries(RecipeBrowserAccess access, RecipeBrowserTab tab, Edge edge) {
        var type = panel(edge).getType();
        if (type == SidebarType.INDEX) return browser.sidebarIndex();
        if (type == SidebarType.FAVORITES || type == SidebarType.NONE) return access.filteredEntries(tab);
        List<? extends EmiIngredient> stacks;
        if (type == SidebarType.CRAFTABLES) {
            var current = EmiPlayerInventory.of(Minecraft.getInstance().player);
            if (inventory == null || !current.isEqual(inventory)) {
                inventory = current;
                craftables = current.getCraftables();
            }
            stacks = craftables;
        } else stacks = EmiSidebars.getStacks(type);
        var entries = new ArrayList<RecipeBrowserEntry>(stacks.size());
        for (var stack : stacks) browser.addIngredientEntries(entries, stack);
        return browser.filterEntries(entries);
    }

    @Override public void reset() { inventory = null; craftables = List.of(); }

    @Override
    public void searchFocused() {
        var target = EmiScreenManager.getPanelFor(SidebarType.INDEX);
        if (target != null) target.setType(SidebarType.INDEX);
    }

    @Override
    public void render(Tool tool, GuiGraphicsExtractor graphics, int mx, int my) {
        var b = tool.box();
        boolean hover = b.has(mx, my);
        if (tool.action() == Action.MODE) {
            var p = panel(tool.edge());
            var type = p.getType();
            graphics.unwrap().blit(RuntimeEmiRecipeBrowserAccess.WIDGETS, b.x(), b.y(),
                type.u, type.v + (hover && p.pages.pages.size() > 1 ? 16 : 0), 16, 16, 256, 256);
            return;
        }
        boolean config = tool.action() == Action.SETTINGS;
        graphics.unwrap().blit(RuntimeEmiRecipeBrowserAccess.BUTTONS, b.x(), b.y(),
            config ? 204 : 184, hover ? 20 : 0, 20, 20, 256, 256);
        if (EmiConfig.devMode && (tool.action() == Action.TREE || !EmiConfig.recipeTreeButtonVisibility.resolve(true))) {
            var font = Minecraft.getInstance().font;
            if (font.width("EMI Dev Mode") + b.right() + 4 < Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2 - 92)
                graphics.text(font, "EMI Dev Mode", b.right() + 4, b.y() + 6, 0xFFFFFFFF, true);
        }
    }

    @Override
    public void press(Tool tool, int button) {
        if (button != 0) return;
        switch (tool.action()) {
            case MODE -> panel(tool.edge()).cycle.onPress();
            case SETTINGS -> EmiScreenManager.emi.onPress();
            case TREE -> EmiRecipeActions.openTree();
            default -> {}
        }
    }

    @Override
    public Component tooltip(Tool tool) {
        return switch (tool.action()) {
            case MODE -> panel(tool.edge()).getType().getText();
            case SETTINGS -> Component.translatable("tooltip.emi.config", "EMI");
            case TREE -> Component.translatable("tooltip.emi.recipe_tree");
            default -> Component.empty();
        };
    }
}
