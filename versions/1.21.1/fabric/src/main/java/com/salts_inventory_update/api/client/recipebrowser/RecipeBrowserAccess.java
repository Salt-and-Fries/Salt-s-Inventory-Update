package com.salts_inventory_update.api.client.recipebrowser;

import java.util.List;

import com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public interface RecipeBrowserAccess {
    RecipeBrowserSource source();

    RecipeShelf openShelf();

    enum Edge { LEFT, RIGHT, TOP, BOTTOM }

    /** Native section locations. The desktop docks search in the right shelf footer. */
    record Shelves(Edge index, Edge favorites, Edge recent) {
        public Shelves {
            // Custom sidebars may leave the right edge unused. Keep a home for the search and results.
            if (index != Edge.RIGHT && favorites != Edge.RIGHT && recent != Edge.RIGHT) index = Edge.RIGHT;
        }
    }

    default Shelves shelves() {
        return new Shelves(Edge.RIGHT, Edge.LEFT, Edge.LEFT);
    }

    // Visual hints only. The desktop still owns geometry, focus and actions.
    default boolean centerCategoryTabs() { return false; }

    default Component searchHint() { return Component.translatable("gui.recipebook.search_hint"); }

    default String pageLabel(int current, int total) { return current + "/" + total; }

    enum Control { PREVIOUS, NEXT, BOOKMARK, TRANSFER, TRANSFER_DISABLED, FAVORITES, HISTORY }

    /** Paint the complete control in the supplied square, or return false for the desktop artwork. */
    default boolean renderControl(GuiGraphicsExtractor graphics, Control control, int x, int y,
                                  int size, boolean hovered, boolean selected) { return false; }

    boolean isAvailable();

    /** Whether the provider's original overlay currently owns keyboard text input. */
    default boolean isNativeTextInputActive() { return false; }

    String filterText();

    /** Create a per-desktop overlay when the browser becomes visible. */
    default @Nullable RecipeBrowserSearchOverlay openSearchOverlay() { return null; }

    void setFilterText(String text);

    List<RecipeBrowserTab> tabs();

    List<RecipeBrowserEntry> filteredEntries(RecipeBrowserTab tab);

    /** Enter the nonempty ingredient grid only. Return cleanup for the corresponding
     * finally block, or null when no provider-specific rendering state is required. */
    default @Nullable Runnable beginIngredientCatalog() { return null; }

    void renderTabIcon(GuiGraphicsExtractor graphics, RecipeBrowserTab tab, int x, int y);

    void render(GuiGraphicsExtractor graphics, RecipeBrowserEntry entry, int x, int y);

    List<Component> tooltip(RecipeBrowserEntry entry);

    RecipeBrowserEntry entryForItemStack(ItemStack stack);

    boolean matchesRecipeKey(int key);

    boolean matchesUsesKey(int key);

    void addLookupHistory(RecipeBrowserEntry entry);

    List<RecipeBrowserCategory> recipeCategories(RecipeBrowserEntry entry, RecipeBrowserMode mode);

    List<RecipeBrowserRecipe> recipes(RecipeBrowserEntry entry, RecipeBrowserMode mode, RecipeBrowserCategory category);

    default boolean matchesFavoriteKey(int key, int scanCode) { return false; }

    default boolean toggleFavorite(RecipeBrowserEntry entry) { return false; }

    default boolean supportsRecipeSorting() { return false; }

    /** Keep a disabled transfer affordance for supported recipes without an open workstation. */
    default boolean supportsTransfer(RecipeBrowserRecipe recipe) { return false; }

    /** Item alternatives for a disabled transfer button without a compatible workstation.
     * Preserve the indices used by renderRecipeSlotHighlights, including empty cells. */
    default List<List<ItemStack>> recipeInputAlternatives(RecipeBrowserRecipe recipe) { return List.of(); }

    List<RecipeBrowserEntry> craftingStations(RecipeBrowserCategory category);

    void renderRecipeCategoryIcon(GuiGraphicsExtractor graphics, RecipeBrowserCategory category, int x, int y);

    void renderRecipe(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY);

    /** Called with the layout already positioned. Return a pin only for a held modifier and multiple choices. */
    default @Nullable RecipeIngredientOptions<GuiGraphicsExtractor> pinRecipeOptions(RecipeBrowserRecipe recipe, int x, int y) {
        return null;
    }

    void renderRecipeOverlays(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY);

    default boolean renderRecipeTooltip(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY) {
        return false;
    }

    void renderRecipeSlotHighlights(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, List<Integer> inputIndexes, int color);

    /** Draw the provider's transfer preview at the displayed recipe origin, in screen coordinates. */
    @FunctionalInterface
    interface TransferOverlay {
        void render(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY);
    }

    /** A provider-owned action for one recipe. The desktop owns its frame, placement and pointer capture. */
    interface RecipeButton {
        /** Refresh state when the recipe is visible. Return false to hide the button. */
        boolean update();
        boolean active();
        boolean pressed();
        void render(GuiGraphicsExtractor graphics, int x, int y, int size, int mouseX, int mouseY, float tickProgress);
        List<Component> tooltip();
        /** Ordinal from the bottom right. A negative value places the action on the left. */
        default int slot(int index) { return index + 2; }
        default boolean drawsFrame() { return false; }
        default boolean renderTooltip(GuiGraphicsExtractor graphics, int x, int y) { return false; }
        /** Simulate on press. Only commit on a matching release over the same button. */
        boolean press(MouseButtonEvent event, boolean simulate);
    }

    void tickRecipe(RecipeBrowserRecipe recipe);

    default boolean canBookmarkRecipe(RecipeBrowserRecipe recipe) { return false; }

    default boolean isRecipeBookmarked(RecipeBrowserRecipe recipe) { return false; }

    default void toggleRecipeBookmark(RecipeBrowserRecipe recipe) { throw new UnsupportedOperationException(); }

    default @Nullable RecipeBrowserView expandedViewAt(RecipeBrowserRecipe recipe, int x, int y, double mouseX, double mouseY) {
        return null;
    }

    default boolean isRecipeSortStageEnabled(RecipeBrowserSortStage stage) { return false; }

    default void toggleRecipeSortStage(RecipeBrowserSortStage stage) { throw new UnsupportedOperationException(); }

    RecipeBrowserTransferPlan recipeTransferPlan(RecipeBrowserRecipe recipe, AbstractContainerMenu menu);

    RecipeBrowserEntry recipeIngredientAt(RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY);
    /** Visible virtual ingredient rectangles in native GUI coordinates, without inventing real menu slots. */
    default List<com.salts_inventory_update.api.client.desktop.DesktopWindowBounds> recipeIngredientBounds(RecipeBrowserRecipe recipe,int x,int y) {
        return List.of();
    }

    boolean handleRecipeMouseScrolled(RecipeBrowserRecipe recipe, int x, int y, double mouseX, double mouseY, double scrollX, double scrollY);

    boolean handleRecipeMouseClicked(RecipeBrowserRecipe recipe, int x, int y, MouseButtonEvent event, boolean doubleClick);

    boolean handleRecipeMouseReleased(RecipeBrowserRecipe recipe, int x, int y, MouseButtonEvent event);

    boolean handleRecipeMouseDragged(RecipeBrowserRecipe recipe, int x, int y, MouseButtonEvent event, double dragX, double dragY);
}
