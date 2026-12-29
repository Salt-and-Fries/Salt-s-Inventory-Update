package com.salts_inventory_update.compat.rei;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess.Edge;
import com.salts_inventory_update.api.client.recipebrowser.RecipeShelf;
import java.util.ArrayList;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.config.ConfigManager;
import me.shedaniel.rei.api.client.config.ConfigObject;
import me.shedaniel.rei.api.client.gui.config.FavoriteAddWidgetMode;
import me.shedaniel.rei.impl.client.gui.InternalTextures;
import me.shedaniel.rei.impl.client.gui.widget.favorites.FavoritesListWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class ReiShelf implements RecipeShelf {
    private static final Identifier BUTTON = Identifier.withDefaultNamespace("widget/button");
    private static final Identifier HOVER = Identifier.withDefaultNamespace("widget/button_highlighted");
    private final ItemStack craftingTable = new ItemStack(Items.CRAFTING_TABLE);
    private FavoritesListWidget favorites;
    private Edge favoriteSide;
    private final java.util.function.Supplier<net.minecraft.client.gui.screens.Screen> currentScreen;

    ReiShelf(java.util.function.Supplier<net.minecraft.client.gui.screens.Screen> currentScreen) {
        this.currentScreen = currentScreen;
    }

    @Override public int preferredWidth(int screenWidth) { return (screenWidth - 176) / 2; }

    @Override
    public Layout layout(Edge edge, boolean catalog, Box area, boolean empty) {
        boolean right = edge == Edge.RIGHT;
        int x = area.x() + (right ? 2 : 4);
        int y = area.y() + 5;
        int width = area.width() - 6;
        int bottom = area.bottom() - 3;
        var tools = new ArrayList<Tool>();
        var search = Box.EMPTY;
        if (right) {
            int end = x + width;
            bottom -= 20;
            tools.add(new Tool(Action.SETTINGS, new Box(end - 20, bottom, 20, 20), edge));
            end -= 22;
            if (ConfigObject.getInstance().isCraftableFilterEnabled()) {
                tools.add(new Tool(Action.CRAFTABLES, new Box(end - 20, bottom, 20, 20), edge));
                end -= 22;
            }
            search = new Box(x, bottom, end - x, 20);
            bottom -= 2;
        }
        if (!catalog && ConfigObject.getInstance().isFavoritesEnabled()
                && ConfigObject.getInstance().getFavoriteAddWidgetMode() != FavoriteAddWidgetMode.ALWAYS_INVISIBLE) {
            favoriteSide = edge;
            if (favorites == null) favorites = new FavoritesListWidget();
            favorites.favoritesBounds = new Rectangle(x - 2, y, width + 2, bottom - y);
            tools.add(new Tool(Action.ADD_FAVORITE, new Box(x + 2, bottom - 20, 16, 16), edge));
            bottom -= 22;
        }
        int gridY = catalog ? y + 23 : y;
        return new Layout(new Box(x, gridY, width, bottom - gridY),
            catalog ? new Box(x, y, 16, 16) : Box.EMPTY,
            catalog ? new Box(x + width - 16, y, 16, 16) : Box.EMPTY, y + 5, search, tools);
    }

    @Override
    public void render(Tool tool, GuiGraphicsExtractor graphics, int mx, int my) {
        var b = tool.box();
        var gui = graphics;
        if (tool.action() == Action.ADD_FAVORITE) {
            // Cloth's progress animator multiplies elapsed time by the supplied frame delta.
            float delta = Minecraft.getInstance().getDeltaTracker().getRealtimeDeltaTicks();
            var adapted = ReiGraphics.adapt(graphics);
            favorites.favoritePanel.extractRenderState(adapted, mx, my, delta);
            favorites.togglePanelButton.extractRenderState(adapted, mx, my, delta);
            return;
        }
        gui.blitSprite(RenderPipelines.GUI_TEXTURED, b.has(mx, my) ? HOVER : BUTTON, b.x(), b.y(), 20, 20);
        if (tool.action() == Action.SETTINGS) {
            gui.blit(RenderPipelines.GUI_TEXTURED, InternalTextures.CHEST_GUI_TEXTURE, b.x() + 3, b.y() + 3, 0, 0, 14, 14, 256, 256);
        } else {
            gui.fill(b.x() + 1, b.y() + 1, b.right() - 1, b.bottom() - 1,
                ConfigManager.getInstance().isCraftableOnlyEnabled() ? 0x6600FF00 : 0x66FF0000);
            gui.item(craftingTable, b.x() + 2, b.y() + 2);
        }
    }

    @Override
    public void press(Tool tool, int button) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT) return;
        var manager = ConfigManager.getInstance();
        switch (tool.action()) {
            case SETTINGS -> manager.openConfigScreen(currentScreen.get());
            case CRAFTABLES -> manager.toggleCraftableOnly();
            case ADD_FAVORITE -> {
                var state = favorites.favoritePanel.expendState;
                state.setTo(!state.target(), ConfigObject.getInstance().isReducedMotion() ? 0L : 1500L);
                favorites.favoritePanel.resetRows();
            }
            default -> {}
        }
    }

    @Override
    public boolean captures(Edge edge, double x, double y) {
        return edge == favoriteSide && favorites != null && favorites.favoritePanel.expendState.target()
            && favorites.favoritePanel.getBounds().contains((int)x, (int)y)
            && !favorites.togglePanelButton.getBounds().contains((int)x, (int)y);
    }

    @Override public void panelClick(double x, double y, int button) {
        var event = new MouseButtonEvent(x, y, new MouseButtonInfo(button, 0));
        favorites.favoritePanel.mouseClicked(event, false);
        favorites.favoritePanel.mouseReleased(event);
    }

    @Override public void panelScroll(double x, double y, double dx, double dy) {
        favorites.favoritePanel.mouseScrolled(x, y, dx, dy);
    }

    @Override public void reset() { favorites = null; }

    @Override
    public Component tooltip(Tool tool) {
        return switch (tool.action()) {
            case SETTINGS -> Component.literal("REI Settings");
            case CRAFTABLES -> Component.literal(ConfigManager.getInstance().isCraftableOnlyEnabled()
                ? "Show all entries" : "Show craftable entries");
            default -> Component.empty();
        };
    }
}
