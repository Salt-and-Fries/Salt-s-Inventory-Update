package com.salts_inventory_update.compat.emi;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess;
import com.salts_inventory_update.api.client.recipebrowser.RecipeShelf;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserCategory;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserMode;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserSource;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTab;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTabKind;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferPlan;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferRect;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferSlot;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.recipebrowser.RecipeAlternatives;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.registry.EmiStackList;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.config.SidebarPages;
import dev.emi.emi.config.SidebarSubpanels;
import dev.emi.emi.config.SidebarType;
import dev.emi.emi.registry.EmiRecipes;
import dev.emi.emi.runtime.EmiFavorites;
import dev.emi.emi.runtime.EmiPersistentData;
import dev.emi.emi.runtime.EmiSidebars;
import dev.emi.emi.screen.EmiScreenManager;
import dev.emi.emi.search.EmiSearch.CompiledQuery;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiIngredientRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.EmiRecipeManager;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

final class RuntimeEmiRecipeBrowserAccess implements RecipeBrowserAccess {
    private static final String EMI_MOD_ID = "emi";
    private static final String FAVORITES_TAB_UID = "salts_inventory_update:emi_favorites";
    private static final String RECENT_TAB_UID = "salts_inventory_update:emi_recent";
    private static final String JEMI_RECIPE_CLASS = "dev.emi.emi.jemi.JemiRecipe";
    private static final String JEI_TAG_CATEGORY_CLASS = "mezz.jei.library.plugins.jei.tags.TagInfoRecipeCategory";
    // EMI keeps the sidebar symbols on widgets.png and the arrow and action faces on buttons.png.
    static final ResourceLocation WIDGETS = ResourceLocation.fromNamespaceAndPath(EMI_MOD_ID, "textures/gui/widgets.png");
    static final ResourceLocation BUTTONS = ResourceLocation.fromNamespaceAndPath(EMI_MOD_ID, "textures/gui/buttons.png");
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(EMI_MOD_ID, "textures/gui/background.png");
    private static final int FRAME = 4;
    private static final int TRANSFER_BUTTON_SIZE = 13;
    private static final int EMI_INGREDIENT_RECIPE_MAX_HEIGHT = 78;
    private static final int JEMI_TAG_RECIPE_HEIGHT = 42;
    private static final int JEMI_TAG_MEMBER_ROW_Y = 24;
    private static final int EMI_SLOT_HOVER_COLOR = 0x80FFFFFF;
    private static final int OFFSCREEN_MOUSE_COORDINATE = -1_000_000;

    // Keep native button and slot state with this card, never with a globally shared recipe.
    private static final class EmiCard {
        private final RecipeAlternatives inputs = new RecipeAlternatives();
        private @Nullable Object generation;
        private List<Widget> widgets = List.of();
    }

    private volatile Object widgetGeneration = new Object();
    private final Map<String, List<RecipeBrowserEntry>> filteredIndexEntryCache = new LinkedHashMap<>();
    private @Nullable List<EmiStack> cachedIndexSource;
    private List<RecipeBrowserTab> cachedIndexTabs = List.of();
    private Map<String, List<RecipeBrowserEntry>> cachedIndexEntriesByType = Map.of();
    private String filterText = "";
    private String compiledSearchText = "";
    private @Nullable CompiledQuery compiledSearchQuery;

    @Override public RecipeShelf openShelf() { return new EmiShelf(this); }

    @Override
    public RecipeBrowserSource source() {
        return com.salts_inventory_update.compat.recipebrowser.RecipeBrowserProviders.EMI;
    }

    @Override
    public boolean isAvailable() {
        return DesktopEnvironment.isModLoaded(EMI_MOD_ID);
    }

    @Override
    public boolean isNativeTextInputActive() {
        var search = EmiScreenManager.search;
        return search != null && search.isFocused();
    }

    @Override
    public Component searchHint() { return Component.translatable("emi.search"); }

    @Override
    public String pageLabel(int current, int total) {
        return Component.translatable("emi.page", current, total).getString();
    }

    @Override
    public boolean renderControl(GuiGraphicsExtractor graphics, Control control, int x, int y,
                                 int size, boolean hovered, boolean selected) {
        boolean sidebar = size >= 16;
        int pixels = sidebar ? 16 : 12;
        int inset = (size - pixels) / 2;
        int u = switch (control) {
            case PREVIOUS -> sidebar ? 224 : 0;
            case NEXT -> sidebar ? 240 : 12;
            case TRANSFER, TRANSFER_DISABLED -> 24;
            case BOOKMARK -> -1;
            case FAVORITES -> 32;
            case HISTORY -> 80;
        };
        if (u < 0) return false;
        int v = switch (control) {
            case FAVORITES, HISTORY -> 146;
            case TRANSFER_DISABLED -> 24;
            default -> sidebar && selected ? 32 : 0;
        };
        var atlas = control == Control.FAVORITES || control == Control.HISTORY ? WIDGETS : BUTTONS;
        graphics.unwrap().blit(atlas, x + inset, y + inset, u, v + (hovered && !selected && control != Control.TRANSFER_DISABLED ? pixels : 0), pixels, pixels, 256, 256);
        return true;
    }

    @Override
    public Shelves shelves() {
        var edges = new java.util.EnumMap<SidebarType, Edge>(SidebarType.class);
        collectEdges(edges, Edge.LEFT, EmiConfig.leftSidebarPages, EmiConfig.leftSidebarSubpanels);
        collectEdges(edges, Edge.RIGHT, EmiConfig.rightSidebarPages, EmiConfig.rightSidebarSubpanels);
        collectEdges(edges, Edge.TOP, EmiConfig.topSidebarPages, EmiConfig.topSidebarSubpanels);
        collectEdges(edges, Edge.BOTTOM, EmiConfig.bottomSidebarPages, EmiConfig.bottomSidebarSubpanels);
        Edge index = edges.getOrDefault(SidebarType.INDEX, Edge.RIGHT);
        Edge favorites = edges.getOrDefault(SidebarType.FAVORITES, index == Edge.LEFT ? Edge.RIGHT : Edge.LEFT);
        return new Shelves(index, favorites, edges.getOrDefault(SidebarType.LOOKUP_HISTORY, favorites));
    }

    private static void collectEdges(Map<SidebarType, Edge> edges, Edge edge, SidebarPages pages, SidebarSubpanels panels) {
        for (var page : pages.pages) edges.putIfAbsent(page.type, edge);
        for (var panel : panels.subpanels) edges.putIfAbsent(panel.type, edge);
    }

    @Override
    public String filterText() {
        return this.filterText;
    }

    @Override
    public synchronized void setFilterText(String text) {
        String nextText = text == null ? "" : text;
        if (!Objects.equals(this.filterText, nextText)) {
            this.filterText = nextText;
            this.filteredIndexEntryCache.clear();
        }
        if (!Objects.equals(nextText, this.compiledSearchText)) {
            this.compiledSearchText = "";
            this.compiledSearchQuery = null;
        }
    }

    @Override
    public synchronized List<RecipeBrowserTab> tabs() {
        this.ensureIndexCache();
        return this.cachedIndexTabs;
    }

    @Override
    public synchronized List<RecipeBrowserEntry> filteredEntries(RecipeBrowserTab tab) {
        if (tab != null && tab.kind() == RecipeBrowserTabKind.FAVORITES) {
            return this.filterEntries(this.favoriteEntries());
        }
        if (tab != null && tab.kind() == RecipeBrowserTabKind.RECENT) {
            return this.filterEntries(this.recentEntries());
        }

        this.ensureIndexCache();
        String typeUid = tab == null ? "" : tab.uid();
        List<RecipeBrowserEntry> entries = this.cachedIndexEntriesByType.getOrDefault(typeUid, List.of());
        if (this.filterText.trim().isEmpty()) {
            return entries;
        }
        return this.filteredIndexEntryCache.computeIfAbsent(typeUid, ignored -> this.filterEntries(entries));
    }

    synchronized List<RecipeBrowserEntry> sidebarIndex() {
        return filteredEntries(null);
    }

    private void ensureIndexCache() {
        // EMI's normal index honors hidden stacks. Editing exposes the complete index.
        List<EmiStack> source = EmiConfig.editMode ? EmiStackList.stacks : EmiStackList.filteredStacks;
        if (source == this.cachedIndexSource) {
            return;
        }

        Map<String, RecipeBrowserTab> tabs = new LinkedHashMap<>();
        Map<String, List<RecipeBrowserEntry>> entriesByType = new LinkedHashMap<>();
        tabs.put(FAVORITES_TAB_UID, new RecipeBrowserTab(
            FAVORITES_TAB_UID,
            Component.literal("Favorites"),
            null,
            RecipeBrowserTabKind.FAVORITES
        ));
        tabs.put(RECENT_TAB_UID, new RecipeBrowserTab(
            RECENT_TAB_UID,
            Component.literal("Recent"),
            null,
            RecipeBrowserTabKind.RECENT
        ));
        var all = new ArrayList<RecipeBrowserEntry>(source.size());
        entriesByType.put("", all);
        for (EmiStack stack : source) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            String uid = typeUid(stack);
            RecipeBrowserEntry entry = this.wrap(stack);
            all.add(entry);
            entriesByType.computeIfAbsent(uid, ignored -> new ArrayList<>()).add(entry);
            tabs.computeIfAbsent(uid, key -> new RecipeBrowserTab(key, Component.literal(typeTitle(stack)), entry));
        }
        for (Map.Entry<String, List<RecipeBrowserEntry>> entry : entriesByType.entrySet()) {
            entry.setValue(List.copyOf(entry.getValue()));
        }
        this.cachedIndexSource = source;
        this.cachedIndexTabs = List.copyOf(tabs.values());
        this.cachedIndexEntriesByType = entriesByType;
        this.filteredIndexEntryCache.clear();
    }

    @Override
    public void renderTabIcon(GuiGraphicsExtractor graphics, RecipeBrowserTab tab, int x, int y) {
        RecipeBrowserEntry icon = tab == null ? null : tab.icon();
        if (icon != null) {
            this.render(graphics, icon, x, y);
        }
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, RecipeBrowserEntry entry, int x, int y) {
        EmiIngredient ingredient = this.ingredient(entry);
        if (ingredient != null && !ingredient.isEmpty()) {
            ingredient.render(graphics.unwrap(), x, y, 0.0F);
        }
    }

    @Override
    public List<Component> tooltip(RecipeBrowserEntry entry) {
        EmiStack stack = this.entryStack(entry);
        if (stack == null || stack.isEmpty()) {
            return List.of();
        }
        try {
            return List.copyOf(stack.getTooltipText());
        } catch (RuntimeException | LinkageError ignored) {
            return List.of(stack.getName());
        }
    }

    @Override
    public @Nullable RecipeBrowserEntry entryForItemStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return this.wrap(EmiStack.of(stack.copy()));
    }

    @Override
    public boolean matchesRecipeKey(int key) {
        return EmiConfig.viewRecipes.matchesKey(key, 0);
    }

    @Override
    public boolean matchesUsesKey(int key) {
        return EmiConfig.viewUses.matchesKey(key, 0);
    }

    @Override
    public void addLookupHistory(RecipeBrowserEntry entry) {
        EmiIngredient ingredient = this.ingredient(entry);
        if (ingredient == null || ingredient.isEmpty()) {
            return;
        }
        EmiSidebars.lookup(ingredient);
    }

    @Override
    public List<RecipeBrowserCategory> recipeCategories(RecipeBrowserEntry entry, RecipeBrowserMode mode) {
        Map<String, RecipeBrowserCategory> categories = new LinkedHashMap<>();
        for (EmiRecipe recipe : this.matchingRecipes(entry, mode)) {
            EmiRecipeCategory category = recipe.getCategory();
            if (category == null) {
                continue;
            }
            String uid = category.getId().toString();
            RecipeBrowserCategory previous = categories.get(uid);
            int width = Math.max(1, recipe.getDisplayWidth()) + 2 * FRAME;
            int height = recipeDisplayHeight(recipe) + 2 * FRAME;
            if (previous == null) {
                categories.put(uid, new RecipeBrowserCategory(uid, category.getName(), width, height, category));
            } else if (width > previous.width() || height > previous.height()) {
                categories.put(uid, new RecipeBrowserCategory(
                    uid,
                    previous.title(),
                    Math.max(width, previous.width()),
                    Math.max(height, previous.height()),
                    category
                ));
            }
        }
        // Native tabs follow the registry order, independently of hash-based input lookup order.
        var order = this.recipeManager().getCategories();
        return categories.values().stream()
            .sorted(java.util.Comparator.comparingInt(category -> order.indexOf(this.category(category))))
            .toList();
    }

    @Override
    public List<RecipeBrowserRecipe> recipes(RecipeBrowserEntry entry, RecipeBrowserMode mode, RecipeBrowserCategory category) {
        List<RecipeBrowserRecipe> recipes = new ArrayList<>();
        int index = 0;
        for (EmiRecipe recipe : this.matchingRecipes(entry, mode)) {
            EmiRecipeCategory recipeCategory = recipe.getCategory();
            if (recipeCategory == null || (category != null && !Objects.equals(category.uid(), recipeCategory.getId().toString()))) {
                continue;
            }
            ResourceLocation id = recipe.getId();
            String categoryUid = recipeCategory.getId().toString();
            String recipeId = id == null ? null : id.toString();
            recipes.add(new RecipeBrowserRecipe(
                categoryUid + ":" + (recipeId == null ? index : recipeId),
                categoryUid,
                recipeId,
                Math.max(1, recipe.getDisplayWidth()) + 2 * FRAME,
                recipeDisplayHeight(recipe) + 2 * FRAME,
                recipe,
                new EmiCard(),
                EmiRecipeActions.buttons(recipe, canFill(recipe))
            ));
            index++;
        }
        return recipes;
    }

    @Override
    public List<RecipeBrowserEntry> craftingStations(RecipeBrowserCategory category) {
        EmiRecipeCategory emiCategory = this.category(category);
        if (emiCategory == null) {
            return List.of();
        }
        List<RecipeBrowserEntry> stations = new ArrayList<>();
        try {
            for (EmiIngredient ingredient : this.recipeManager().getWorkstations(emiCategory)) {
                this.addIngredientEntries(stations, ingredient);
            }
        } catch (RuntimeException | LinkageError ignored) {
            return List.of();
        }
        return this.distinctEntries(stations);
    }

    @Override
    public void renderRecipeCategoryIcon(GuiGraphicsExtractor graphics, RecipeBrowserCategory category, int x, int y) {
        EmiRecipeCategory emiCategory = this.category(category);
        if (emiCategory != null) {
            emiCategory.render(graphics.unwrap(), x, y, 0.0F);
        }
    }

    /** Preserve the nine-patch corners of EMI's RecipeBackground at (27,0). */
    private static void recipeFrame(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        for (int row = 0; row < 3; row++) {
            int top = y + (row == 0 ? 0 : row == 1 ? FRAME : height - FRAME);
            int h = row == 1 ? height - 2 * FRAME : FRAME;
            for (int col = 0; col < 3; col++) {
                int left = x + (col == 0 ? 0 : col == 1 ? FRAME : width - FRAME);
                int w = col == 1 ? width - 2 * FRAME : FRAME;
                graphics.unwrap().blit(BACKGROUND, left, top, w, h,
                    27 + (col == 0 ? 0 : FRAME + col - 1), row == 0 ? 0 : FRAME + row - 1,
                    col == 1 ? 1 : FRAME, row == 1 ? 1 : FRAME, 256, 256);
            }
        }
    }

    @Override
    public void renderRecipe(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY) {
        List<Widget> widgets = this.widgets(recipe);
        if (widgets.isEmpty()) {
            return;
        }
        recipeFrame(graphics, x, y, recipe.width(), recipe.height());
        x += FRAME;
        y += FRAME;
        int localMouseX = mouseX - x;
        int localMouseY = mouseY - y;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        try {
            for (Widget widget : widgets) {
                if (widget instanceof SlotWidget slot
                    && !slot.getStack().isEmpty()
                    && slot.getBounds().contains(localMouseX, localMouseY)) {
                    this.renderHoveredSlot(graphics, slot);
                } else {
                    widget.render(graphics.unwrap(), localMouseX, localMouseY, 0.0F);
                }
            }
        } finally {
            graphics.pose().popMatrix();
        }
    }

    private void renderHoveredSlot(GuiGraphicsExtractor graphics, SlotWidget slot) {
        Bounds bounds = slot.getBounds();
        slot.drawBackground(graphics.unwrap(), OFFSCREEN_MOUSE_COORDINATE, OFFSCREEN_MOUSE_COORDINATE, 0.0F);
        graphics.fill(
            bounds.left() + 1,
            bounds.top() + 1,
            bounds.right() - 1,
            bounds.bottom() - 1,
            EMI_SLOT_HOVER_COLOR
        );
        slot.drawStack(graphics.unwrap(), OFFSCREEN_MOUSE_COORDINATE, OFFSCREEN_MOUSE_COORDINATE, 0.0F);
        slot.drawOverlay(graphics.unwrap(), OFFSCREEN_MOUSE_COORDINATE, OFFSCREEN_MOUSE_COORDINATE, 0.0F);
    }

    @Override
    public void renderRecipeOverlays(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY) {
    }

    @Override
    public boolean renderRecipeTooltip(
        GuiGraphicsExtractor graphics,
        RecipeBrowserRecipe recipe,
        int x,
        int y,
        int mouseX,
        int mouseY
    ) {
        int localX = mouseX - x - FRAME;
        int localY = mouseY - y - FRAME;
        List<Widget> widgets = this.widgets(recipe);
        for (int index = widgets.size() - 1; index >= 0; index--) {
            Widget widget = widgets.get(index);
            if (!widget.getBounds().contains(localX, localY)) {
                continue;
            }
            List<ClientTooltipComponent> tooltip = widget.getTooltip(localX, localY);
            if (!tooltip.isEmpty()) {
                graphics.setClientTooltipForNextFrame(Minecraft.getInstance().font, tooltip, mouseX, mouseY);
                return true;
            }
        }
        return false;
    }

    @Override
    public void renderRecipeSlotHighlights(
        GuiGraphicsExtractor graphics,
        RecipeBrowserRecipe recipe,
        int x,
        int y,
        List<Integer> inputIndexes,
        int color
    ) {
        x += FRAME;
        y += FRAME;
        int inputIndex = 0;
        for (Widget widget : this.widgets(recipe)) {
            if (!(widget instanceof SlotWidget slot) || slot.getRecipe() != null) {
                continue;
            }
            if (inputIndexes.contains(inputIndex)) {
                Bounds bounds = slot.getBounds();
                graphics.unwrap().fill(net.minecraft.client.renderer.RenderType.guiOverlay(),
                    x + bounds.left() + 1,
                    y + bounds.top() + 1,
                    x + bounds.right() - 1,
                    y + bounds.bottom() - 1,
                    color
                );
            }
            inputIndex++;
        }
    }

    @Override
    public void tickRecipe(RecipeBrowserRecipe recipe) {
    }

    @Override
    public boolean matchesFavoriteKey(int key, int scanCode) {
        return EmiConfig.favorite.matchesKey(key, scanCode);
    }

    @Override
    public boolean toggleFavorite(RecipeBrowserEntry entry) {
        var ingredient = this.ingredient(entry);
        if (ingredient == null || ingredient.isEmpty() || !EmiFavorites.canFavorite(ingredient, null)) return false;
        if (EmiFavorites.removeFavorite(ingredient)) EmiPersistentData.save();
        else EmiFavorites.addFavorite(ingredient);
        return true;
    }

    private static boolean canFill(EmiRecipe recipe) {
        return EmiConfig.recipeFillButton && recipe instanceof EmiCraftingRecipe;
    }

    @Override
    public List<List<ItemStack>> recipeInputAlternatives(RecipeBrowserRecipe recipe) {
        if (!(this.emiRecipe(recipe) instanceof EmiCraftingRecipe crafting)) return List.of();
        var inputs = new ArrayList<List<ItemStack>>(java.util.Collections.nCopies(9, List.of()));
        var choices = recipe.layout() instanceof EmiCard card ? card.inputs : new RecipeAlternatives();
        var ingredients = crafting.getInputs();
        for (int i = 0; i < ingredients.size(); i++) {
            var ingredient = ingredients.get(i);
            int index = craftingDisplaySlot(crafting, i);
            if (index >= 0 && index < inputs.size() && ingredient != null && !ingredient.isEmpty()) {
                inputs.set(index, choices.get(widgetGeneration, i, entries -> itemAlternatives(ingredient, entries)));
            }
        }
        return inputs;
    }

    @Override
    public boolean supportsTransfer(RecipeBrowserRecipe recipe) {
        return canFill(this.emiRecipe(recipe));
    }

    @Override
    public @Nullable RecipeBrowserTransferPlan recipeTransferPlan(RecipeBrowserRecipe recipe, AbstractContainerMenu menu) {
        EmiRecipe emiRecipe = this.emiRecipe(recipe);
        if (!EmiConfig.recipeFillButton || !(emiRecipe instanceof EmiCraftingRecipe craftingRecipe)) {
            return null;
        }

        EmiCraftingGrid grid = EmiCraftingGrid.forMenu(menu);
        if (grid == null || !craftingRecipe.canFit(grid.width(), grid.height()) || grid.slotStart() + grid.slotCount() > menu.slots.size()) {
            return null;
        }

        List<EmiIngredient> inputs = craftingRecipe.getInputs();
        if (inputs.isEmpty() || inputs.size() > 9) {
            return null;
        }

        List<Integer> recipeSlotIds = new ArrayList<>(grid.slotCount());
        for (int index = 0; index < grid.slotCount(); index++) {
            net.minecraft.world.inventory.Slot slot = menu.getSlot(grid.slotStart() + index);
            if (!slot.isActive() || slot.isFake()) {
                return null;
            }
            recipeSlotIds.add(slot.index);
        }

        List<RecipeBrowserTransferSlot> requirements = new ArrayList<>();
        var choices = recipe.layout() instanceof EmiCard card ? card.inputs : new RecipeAlternatives();
        int packedShapelessIndex = 0;
        for (int inputIndex = 0; inputIndex < inputs.size(); inputIndex++) {
            EmiIngredient input = inputs.get(inputIndex);
            if (input == null || input.isEmpty()) {
                continue;
            }
            int gridIndex = craftingRecipe.shapeless
                ? packedShapelessIndex++
                : inputIndex % 3 + inputIndex / 3 * grid.width();
            if (gridIndex < 0 || gridIndex >= grid.slotCount()) {
                return null;
            }
            List<ItemStack> alternatives = choices.get(widgetGeneration, inputIndex, entries -> itemAlternatives(input, entries));
            if (alternatives.isEmpty()) {
                return null;
            }
            requirements.add(new RecipeBrowserTransferSlot(
                craftingDisplaySlot(craftingRecipe, inputIndex),
                menu.getSlot(grid.slotStart() + gridIndex).index,
                alternatives
            ));
        }
        if (requirements.isEmpty()) {
            return null;
        }
        return new RecipeBrowserTransferPlan(
            new RecipeBrowserTransferRect(0, 0, TRANSFER_BUTTON_SIZE, TRANSFER_BUTTON_SIZE),
            recipeSlotIds,
            requirements
        );
    }

    @Override
    public @Nullable RecipeBrowserEntry recipeIngredientAt(
        RecipeBrowserRecipe recipe,
        int x,
        int y,
        int mouseX,
        int mouseY
    ) {
        int localX = mouseX - x - FRAME;
        int localY = mouseY - y - FRAME;
        List<Widget> widgets = this.widgets(recipe);
        for (int index = widgets.size() - 1; index >= 0; index--) {
            Widget widget = widgets.get(index);
            if (!(widget instanceof SlotWidget slot) || !slot.getBounds().contains(localX, localY)) {
                continue;
            }
            EmiStack stack = firstStack(slot.getStack());
            return stack == null || stack.isEmpty() ? null : this.wrap(stack);
        }
        return null;
    }

    @Override
    public List<DesktopWindowBounds> recipeIngredientBounds(RecipeBrowserRecipe recipe, int x, int y) {
        var result = new ArrayList<DesktopWindowBounds>();
        for (Widget widget : this.widgets(recipe)) {
            if (!(widget instanceof SlotWidget slot) || slot.getStack().isEmpty()) continue;
            Bounds bounds = slot.getBounds();
            if (bounds.width() > 0 && bounds.height() > 0) {
                result.add(new DesktopWindowBounds(x + FRAME + bounds.left(), y + FRAME + bounds.top(),
                    bounds.width(), bounds.height()));
            }
        }
        return List.copyOf(result);
    }

    @Override
    public boolean handleRecipeMouseScrolled(
        RecipeBrowserRecipe recipe,
        int x,
        int y,
        double mouseX,
        double mouseY,
        double scrollX,
        double scrollY
    ) {
        return false;
    }

    @Override
    public boolean handleRecipeMouseClicked(
        RecipeBrowserRecipe recipe,
        int x,
        int y,
        MouseButtonEvent event,
        boolean doubleClick
    ) {
        int localX = (int) Math.floor(event.x() - x - FRAME);
        int localY = (int) Math.floor(event.y() - y - FRAME);
        List<Widget> widgets = this.widgets(recipe);
        for (int index = widgets.size() - 1; index >= 0; index--) {
            Widget widget = widgets.get(index);
            if (widget.getBounds().contains(localX, localY) && widget.mouseClicked(localX, localY, event.button())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean handleRecipeMouseReleased(RecipeBrowserRecipe recipe, int x, int y, MouseButtonEvent event) {
        return false;
    }

    @Override
    public boolean handleRecipeMouseDragged(
        RecipeBrowserRecipe recipe,
        int x,
        int y,
        MouseButtonEvent event,
        double dragX,
        double dragY
    ) {
        return false;
    }

    private EmiRecipeManager recipeManager() {
        return EmiApi.getRecipeManager();
    }

    private List<RecipeBrowserEntry> favoriteEntries() {
        List<RecipeBrowserEntry> entries = new ArrayList<>();
        for (var favorite : EmiFavorites.favorites) this.addIngredientEntries(entries, favorite.getStack());
        return this.distinctEntries(entries);
    }

    private List<RecipeBrowserEntry> recentEntries() {
        List<RecipeBrowserEntry> entries = new ArrayList<>();
        for (var value : EmiSidebars.lookupHistory) this.addIngredientEntries(entries, value);
        return this.distinctEntries(entries);
    }

    List<RecipeBrowserEntry> filterEntries(List<RecipeBrowserEntry> entries) {
        String query = this.filterText.trim();
        if (query.isEmpty()) {
            return entries;
        }
        if (compiledSearchQuery == null || !query.equals(compiledSearchText)) {
            compiledSearchQuery = new CompiledQuery(query);
            compiledSearchText = query;
        }
        List<RecipeBrowserEntry> filtered = new ArrayList<>();
        for (var entry : entries) {
            EmiStack stack = this.entryStack(entry);
            if (stack != null && compiledSearchQuery.test(stack)) filtered.add(entry);
        }
        return filtered;
    }

    private List<EmiRecipe> matchingRecipes(RecipeBrowserEntry entry, RecipeBrowserMode mode) {
        var lookup = this.ingredient(entry);
        if (lookup == null) return List.of();
        EmiStack focus = firstStack(lookup);
        if (focus == null || focus.isEmpty() || mode == null || mode == RecipeBrowserMode.INGREDIENTS) {
            return List.of();
        }

        EmiRecipeManager manager = this.recipeManager();
        LinkedHashSet<EmiRecipe> recipes = new LinkedHashSet<>();
        if (mode == RecipeBrowserMode.RECIPES) {
            for (EmiRecipe recipe : manager.getRecipesByOutput(focus)) {
                if (recipe != null && recipe.getOutputs().stream().anyMatch(output -> output != null && output.isEqual(focus))) {
                    recipes.add(recipe);
                }
            }
        } else {
            // EMI ranks direct uses by the narrowest matching input. Catalysts follow inputs,
            // then the workstation index supplies the remaining recipes in EMI's own order.
            var direct = new TreeMap<Integer, List<EmiRecipe>>();
            for (var recipe : manager.getRecipesByInput(focus)) {
                int choices = Integer.MAX_VALUE;
                for (var input : recipe.getInputs()) {
                    if (containsAll(input, lookup)) choices = Math.min(choices, input.getEmiStacks().size());
                }
                if (choices == Integer.MAX_VALUE && recipe.getCatalysts().stream().noneMatch(c -> containsAll(c, lookup))) continue;
                direct.computeIfAbsent(choices, ignored -> new ArrayList<>()).add(recipe);
            }
            direct.values().forEach(recipes::addAll);
            recipes.addAll(EmiRecipes.byWorkstation.getOrDefault(focus, List.of()));
        }
        return List.copyOf(recipes);
    }

    private static boolean containsAll(EmiIngredient input, EmiIngredient lookup) {
        for (var stack : lookup.getEmiStacks()) {
            if (!ingredientContains(input, stack)) return false;
        }
        return true;
    }

    private static boolean ingredientContains(@Nullable EmiIngredient ingredient, EmiStack focus) {
        if (ingredient == null || ingredient.isEmpty()) {
            return false;
        }
        for (EmiStack stack : ingredient.getEmiStacks()) {
            if (stack != null && !stack.isEmpty() && stack.isEqual(focus)) {
                return true;
            }
        }
        return false;
    }

    private synchronized List<Widget> widgets(RecipeBrowserRecipe recipe) {
        EmiRecipe emiRecipe = this.emiRecipe(recipe);
        if (emiRecipe == null) {
            return List.of();
        }
        int width = recipe.width() - 2 * FRAME, height = recipe.height() - 2 * FRAME;
        if (!(recipe.layout() instanceof EmiCard card)) return createWidgets(emiRecipe, width, height);
        if (card.generation != widgetGeneration) {
            card.widgets = createWidgets(emiRecipe, width, height);
            card.generation = widgetGeneration;
        }
        return card.widgets;
    }

    private static List<Widget> createWidgets(EmiRecipe emiRecipe, int width, int height) {
        if (isJemiTagRecipe(emiRecipe)) return compactJemiTagWidgets(emiRecipe, width, height);
        EmiWidgetHolder holder = new EmiWidgetHolder(width, height);
        try {
            emiRecipe.addWidgets(holder);
            return List.copyOf(holder.widgets);
        } catch (RuntimeException | LinkageError ignored) {
            return List.of();
        }
    }

    private static int recipeDisplayHeight(EmiRecipe recipe) {
        int height = Math.max(1, recipe.getDisplayHeight());
        if (isJemiTagRecipe(recipe)) {
            return Math.min(height, JEMI_TAG_RECIPE_HEIGHT);
        }
        return recipe instanceof EmiIngredientRecipe
            ? Math.min(height, EMI_INGREDIENT_RECIPE_MAX_HEIGHT)
            : height;
    }

    private static List<Widget> compactJemiTagWidgets(EmiRecipe recipe, int width, int height) {
        List<Widget> widgets = new ArrayList<>();
        EmiIngredient tag = firstIngredient(recipe.getInputs());
        if (tag != null) {
            SlotWidget tagSlot = new SlotWidget(tag, Math.max(0, (width - 18) / 2), 0);
            Object originalId = publicField(recipe, "originalId");
            if (originalId instanceof ResourceLocation id) {
                tagSlot.appendTooltip(Component.literal("#" + id));
            }
            widgets.add(tagSlot);
        }

        List<EmiStack> members = recipe.getOutputs();
        int visibleMembers = Math.min(members.size(), Math.max(1, width / 18));
        int memberX = Math.max(0, (width - visibleMembers * 18) / 2);
        int memberY = Math.max(0, Math.min(JEMI_TAG_MEMBER_ROW_Y, height - 18));
        for (int index = 0; index < visibleMembers; index++) {
            EmiStack member = members.get(index);
            if (member != null && !member.isEmpty()) {
                widgets.add(new SlotWidget(member, memberX + index * 18, memberY).recipeContext(recipe));
            }
        }
        return List.copyOf(widgets);
    }

    private static @Nullable EmiIngredient firstIngredient(List<EmiIngredient> ingredients) {
        for (EmiIngredient ingredient : ingredients) {
            if (ingredient != null && !ingredient.isEmpty()) {
                return ingredient;
            }
        }
        return null;
    }

    private static boolean isJemiTagRecipe(@Nullable EmiRecipe recipe) {
        if (recipe == null || !JEMI_RECIPE_CLASS.equals(recipe.getClass().getName())) {
            return false;
        }
        return isJeiTagCategoryObject(publicField(recipe, "category"));
    }

    private static boolean isJeiTagCategoryObject(@Nullable Object category) {
        return category != null && JEI_TAG_CATEGORY_CLASS.equals(category.getClass().getName());
    }

    synchronized void invalidateCaches() {
        this.cachedIndexSource = null;
        this.cachedIndexTabs = List.of();
        this.cachedIndexEntriesByType = Map.of();
        this.filteredIndexEntryCache.clear();
        this.widgetGeneration = new Object();
        this.compiledSearchText = "";
        this.compiledSearchQuery = null;
    }

    private static void itemAlternatives(EmiIngredient ingredient, RecipeAlternatives.Choices choices) {
        long requestedAmount = Math.max(1L, ingredient.getAmount());
        for (EmiStack stack : ingredient.getEmiStacks()) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            ItemStack item = stack.getItemStack();
            if (item == null || item.isEmpty()) {
                continue;
            }
            choices.add(item, Math.max(requestedAmount, stack.getAmount()));
        }
    }

    private static int craftingDisplaySlot(EmiCraftingRecipe recipe, int inputIndex) {
        if (recipe.shapeless) {
            return inputIndex;
        }
        int sourceOffset = 0;
        if (recipe.canFit(1, 3)) {
            sourceOffset--;
        }
        if (recipe.canFit(3, 1)) {
            sourceOffset -= 3;
        }
        return inputIndex - sourceOffset;
    }

    void addIngredientEntries(List<RecipeBrowserEntry> entries, @Nullable EmiIngredient ingredient) {
        if (ingredient == null || ingredient.isEmpty()) {
            return;
        }
        for (EmiStack stack : ingredient.getEmiStacks()) {
            if (stack != null && !stack.isEmpty()) {
                entries.add(this.wrap(stack));
            }
        }
    }

    private List<RecipeBrowserEntry> distinctEntries(List<RecipeBrowserEntry> entries) {
        List<RecipeBrowserEntry> distinct = new ArrayList<>();
        for (RecipeBrowserEntry entry : entries) {
            if (entry != null && distinct.stream().noneMatch(existing -> this.sameEntry(existing, entry))) {
                distinct.add(entry);
            }
        }
        return distinct;
    }

    private RecipeBrowserEntry wrap(EmiStack stack) {
        EmiStack copy = stack.copy();
        return new RecipeBrowserEntry(typeUid(copy), copy.getKey().getClass(), copy, stack);
    }

    private boolean sameEntry(RecipeBrowserEntry left, RecipeBrowserEntry right) {
        EmiStack leftStack = this.entryStack(left);
        EmiStack rightStack = this.entryStack(right);
        return leftStack != null && rightStack != null && leftStack.isEqual(rightStack);
    }

    private @Nullable EmiIngredient ingredient(RecipeBrowserEntry entry) {
        return entry != null && entry.ingredient() instanceof EmiIngredient ingredient ? ingredient : null;
    }

    private @Nullable EmiStack entryStack(RecipeBrowserEntry entry) {
        return firstStack(this.ingredient(entry));
    }

    private static @Nullable EmiStack firstStack(@Nullable EmiIngredient ingredient) {
        if (ingredient == null || ingredient.isEmpty()) {
            return null;
        }
        for (EmiStack stack : ingredient.getEmiStacks()) {
            if (stack != null && !stack.isEmpty()) {
                return stack;
            }
        }
        return null;
    }

    private @Nullable EmiRecipe emiRecipe(RecipeBrowserRecipe recipe) {
        return recipe != null && recipe.recipe() instanceof EmiRecipe emiRecipe ? emiRecipe : null;
    }

    private @Nullable EmiRecipeCategory category(RecipeBrowserCategory category) {
        return category != null && category.category() instanceof EmiRecipeCategory emiCategory ? emiCategory : null;
    }

    private static String typeUid(EmiStack stack) {
        Object key = stack.getKey();
        if (key instanceof Item) {
            return "minecraft:item";
        }
        if (key instanceof Fluid) {
            return "minecraft:fluid";
        }
        return "emi:" + key.getClass().getName().toLowerCase(Locale.ROOT).replace('$', '.');
    }

    private static String typeTitle(EmiStack stack) {
        Object key = stack.getKey();
        if (key instanceof Item) {
            return "Items";
        }
        if (key instanceof Fluid) {
            return "Fluids";
        }
        String simpleName = key.getClass().getSimpleName().replace('_', ' ');
        if (simpleName.isEmpty()) {
            return "Ingredients";
        }
        return Character.toUpperCase(simpleName.charAt(0)) + simpleName.substring(1);
    }

    private static @Nullable Object publicField(@Nullable Object target, String fieldName) {
        if (target == null) {
            return null;
        }
        try {
            return target.getClass().getField(fieldName).get(target);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return null;
        }
    }

    private static final class EmiWidgetHolder implements WidgetHolder {
        private final int width;
        private final int height;
        private final List<Widget> widgets = new ArrayList<>();

        private EmiWidgetHolder(int width, int height) {
            this.width = width;
            this.height = height;
        }

        @Override
        public int getWidth() {
            return this.width;
        }

        @Override
        public int getHeight() {
            return this.height;
        }

        @Override
        public <T extends Widget> T add(T widget) {
            if (widget != null) {
                this.widgets.add(widget);
            }
            return widget;
        }
    }

    private record EmiCraftingGrid(int width, int height, int slotStart, int slotCount) {
        private static @Nullable EmiCraftingGrid forMenu(AbstractContainerMenu menu) {
            if (menu instanceof CraftingMenu) {
                return new EmiCraftingGrid(3, 3, 1, 9);
            }
            if (menu instanceof InventoryMenu) {
                return new EmiCraftingGrid(2, 2, 1, 4);
            }
            if (menu instanceof CrafterMenu) {
                return new EmiCraftingGrid(3, 3, 0, 9);
            }
            return null;
        }
    }
}
