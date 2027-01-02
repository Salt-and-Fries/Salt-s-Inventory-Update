package com.salts_inventory_update.compat.jei;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserNativeTransfer;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserGhostTargets;
import com.salts_inventory_update.api.client.recipebrowser.RecipeIngredientOptions;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingJei;
import com.salts_inventory_update.compat.refined.RefinedRecipeTarget;
import com.salts_inventory_update.compat.recipebrowser.RecipeOrder;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserCategory;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeShelf;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserMode;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserSortStage;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserSource;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserSearchOverlay;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTab;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTabKind;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferPlan;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferRect;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferSlot;
import com.salts_inventory_update.compat.CompatibilityLog;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import mezz.jei.api.runtime.IJeiKeyMapping;
import mezz.jei.api.runtime.IIngredientFilter;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.salts_inventory_update.api.client.gui.GuiGraphicsExtractor;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.Nullable;

final class RuntimeRecipeBrowserAccess implements RecipeBrowserNativeTransfer, RecipeBrowserGhostTargets {
    @Override public @Nullable Runnable beginIngredientCatalog() {
        return com.salts_inventory_update.compat.nativewindows.MalisisCatalogue.beginJeiCatalog();
    }

    private final boolean aeJei = DesktopEnvironment.isModLoaded("ae2jeiintegration");
    private record HitGeometry(com.salts_inventory_update.api.client.desktop.DesktopWindowBounds artwork,
                               com.salts_inventory_update.api.client.desktop.DesktopWindowBounds hit) { }
    private final java.util.Map<IRecipeSlotDrawable,HitGeometry> controllerHitBounds=new java.util.WeakHashMap<>();
    private static final String FAVORITES_TAB_UID = "salts_inventory_update:jei_favorites";
    private static final String RECENT_TAB_UID = "salts_inventory_update:jei_recent";
    private static final int RECENT_HISTORY_LIMIT = 64;
    private static final boolean JEI_TRANSFER_DEBUG = Boolean.getBoolean("salts_inventory_update.jeiTransferDebug");
    private final IJeiRuntime runtime;
    private final @Nullable JeiIngredientOptions<GuiGraphicsExtractor> options;
    private final @Nullable JeiBrowserState browser;
    private final JeiCategoryIcons categoryIcons = new JeiCategoryIcons();
    private final List<RecipeBrowserEntry> recentEntries = new ArrayList<>();
    private String lastTransferDebugKey = "";
    private long lastTransferDebugAt;

    RuntimeRecipeBrowserAccess(IJeiRuntime runtime) {
        this.runtime = runtime;
        this.options = JeiIngredientOptions.connect(runtime, net.minecraft.client.gui.GuiGraphics.class, GuiGraphicsExtractor::unwrap, GuiGraphicsExtractor::nextStratum, this::wrapTypedIngredient);
        this.browser = JeiBrowserState.connect(runtime, false);
    }

    @Override public boolean offersGhost(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen,
                                          RecipeBrowserEntry entry) {
        return typedIngredient(entry).filter(value -> JeiGhostTargets.offers(runtime, screen, value)).isPresent();
    }

    @Override public Optional<RecipeBrowserGhostTargets.Drag> beginGhost(
            net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen, RecipeBrowserEntry entry) {
        return typedIngredient(entry).flatMap(value -> JeiGhostTargets.begin(runtime, screen, value));
    }

    private static final ResourceLocation DISABLED = ResourceLocation.fromNamespaceAndPath("jei", "button_disabled_v2");
    private static final ResourceLocation TRANSFER = ResourceLocation.fromNamespaceAndPath("jei", "icons/recipe_transfer");

    @Override
    public boolean renderControl(GuiGraphicsExtractor graphics, Control control, int x, int y,
                                 int size, boolean hovered, boolean selected) {
        if (control != Control.TRANSFER_DISABLED) return false;
        var gui = graphics.unwrap();
        gui.blitSprite(DISABLED, x, y, size, size);
        int inset = (size - 9) / 2;
        gui.blitSprite(TRANSFER, x + inset, y + inset, 9, 9);
        gui.fill(x + 1, y + 1, x + size - 1, y + size - 1, 0x55000000);
        return true;
    }

    private final java.util.EnumMap<Edge, JeiShelf.History> histories = new java.util.EnumMap<>(Edge.class);

    @Override public RecipeShelf openShelf() { return new JeiShelf(runtime, histories); }

    @Override
    public RecipeBrowserSource source() {
        return com.salts_inventory_update.compat.recipebrowser.RecipeBrowserProviders.JEI;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public boolean isNativeTextInputActive() {
        return this.runtime.getIngredientListOverlay().hasKeyboardFocus();
    }

    @Override
    public Component searchHint() { return Component.empty(); }

    @Override
    public String filterText() {
        return this.filter().getFilterText();
    }

    @Override
    public @Nullable RecipeBrowserSearchOverlay openSearchOverlay() {
        return MoreOverlays.open(() -> this.filter().getFilteredIngredients(VanillaTypes.ITEM_STACK));
    }

    @Override
    public void setFilterText(String text) {
        this.filter().setFilterText(text == null ? "" : text);
    }

    @Override
    public List<RecipeBrowserTab> tabs() {
        List<IIngredientType<?>> types = new ArrayList<>(this.manager().getRegisteredIngredientTypes());
        // Keep the canonical item type first for lookups, independent of JEI’s mixed catalog order.
        types.sort(Comparator.comparingInt((IIngredientType<?> type) -> type == VanillaTypes.ITEM_STACK ? 0 : 1)
                .thenComparing(IIngredientType::getUid));
        List<RecipeBrowserTab> tabs = new ArrayList<>();
        tabs.add(new RecipeBrowserTab(FAVORITES_TAB_UID, Component.literal("Favorites"), null, RecipeBrowserTabKind.FAVORITES));
        tabs.add(new RecipeBrowserTab(RECENT_TAB_UID, Component.literal("Recent"), null, RecipeBrowserTabKind.RECENT));
        for (IIngredientType<?> type : types) {
            RecipeBrowserEntry icon = this.tabIcon(type);
            if (icon != null) {
                tabs.add(new RecipeBrowserTab(type.getUid(), Component.literal(this.titleFor(type)), icon));
            }
        }
        return tabs;
    }

    @Override
    public List<RecipeBrowserEntry> filteredEntries(RecipeBrowserTab tab) {
        if (tab != null && tab.kind() == RecipeBrowserTabKind.FAVORITES) {
            return browser == null ? List.of() : browser.favorites();
        }
        if (tab != null && tab.kind() == RecipeBrowserTabKind.RECENT) {
            return browser == null ? List.copyOf(recentEntries) : browser.recent();
        }
        IIngredientType<?> type = this.type(tab);
        if (type == null) {
            return List.of();
        }
        return this.filteredEntries(type);
    }

    @Override
    public void renderTabIcon(GuiGraphicsExtractor graphics, RecipeBrowserTab tab, int x, int y) {
        RecipeBrowserEntry icon = tab == null ? null : tab.icon();
        if (icon != null) {
            this.renderUnchecked(graphics, icon, x, y);
        }
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, RecipeBrowserEntry entry, int x, int y) {
        this.renderUnchecked(graphics, entry, x, y);
    }

    @Override
    public List<Component> tooltip(RecipeBrowserEntry entry) {
        return this.tooltipUnchecked(entry);
    }

    @Override
    public RecipeBrowserEntry entryForItemStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return new RecipeBrowserEntry(VanillaTypes.ITEM_STACK.getUid(), VanillaTypes.ITEM_STACK, stack.copy());
    }

    @Override
    public boolean matchesRecipeKey(int key) {
        return this.matchesJeiKey(this.runtime.getKeyMappings().getShowRecipe(), key);
    }

    @Override
    public boolean matchesUsesKey(int key) {
        return this.matchesJeiKey(this.runtime.getKeyMappings().getShowUses(), key);
    }

    @Override
    public boolean matchesFavoriteKey(int key, int scanCode) {
        return this.matchesJeiKey(this.runtime.getKeyMappings().getBookmark(), key);
    }

    @Override
    public boolean toggleFavorite(RecipeBrowserEntry entry) {
        var manager = this.runtime.getBookmarkManager();
        return typedIngredient(entry).map(item -> manager.contains(item) ? manager.remove(item) : manager.add(item)).orElse(false);
    }

    @Override
    public void addLookupHistory(RecipeBrowserEntry entry) {
        if (browser != null) {
            typedIngredient(entry).ifPresent(browser::addHistory);
        } else if (entry != null) {
            recentEntries.remove(entry);
            recentEntries.add(0, entry);
            if (recentEntries.size() > RECENT_HISTORY_LIMIT) recentEntries.remove(RECENT_HISTORY_LIMIT);
        }
    }

    @Override
    public List<RecipeBrowserCategory> recipeCategories(RecipeBrowserEntry entry, RecipeBrowserMode mode) {
        IFocusGroup focusGroup = this.focusGroup(entry, mode);
        if (focusGroup == null) {
            return List.of();
        }
        return this.recipeManager()
            .createRecipeCategoryLookup()
            .limitFocus(focusGroup.getAllFocuses())
            .get()
            .map(this::wrapCategory)
            .toList();
    }

    @Override
    public List<RecipeBrowserRecipe> recipes(RecipeBrowserEntry entry, RecipeBrowserMode mode, RecipeBrowserCategory category) {
        IFocusGroup focusGroup = this.focusGroup(entry, mode);
        if (focusGroup == null) {
            return List.of();
        }
        return this.recipesUnchecked(focusGroup, category);
    }

    @Override
    @SuppressWarnings("removal")
    public List<RecipeBrowserEntry> craftingStations(RecipeBrowserCategory category) {
        IRecipeCategory<?> recipeCategory = this.castCategory(category.category());
        return this.recipeManager()
            .createRecipeCatalystLookup(recipeCategory.getRecipeType())
            .get()
            .map(this::wrapTypedIngredient)
            .toList();
    }

    @Override
    public void renderRecipeCategoryIcon(GuiGraphicsExtractor graphics, RecipeBrowserCategory category, int x, int y) {
        var icon = this.castCategory(category.category()).getIcon();
        if (icon != null) {
            icon.draw(graphics.unwrap(), x, y);
            return;
        }
        var fallback = categoryIcons.fallback(this, category);
        if (fallback.station() != null) this.render(graphics, fallback.station(), x, y);
        else graphics.centeredText(Minecraft.getInstance().font, fallback.label(), x + 8, y + 4, 0xFFFFFFFF);
    }

    @Override
    public void renderRecipe(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY) {
        IRecipeLayoutDrawable<?> layout = this.castRecipeLayout(recipe.layout());
        layout.setPosition(x, y);
        layout.drawRecipe(graphics.unwrap(), mouseX, mouseY);
    }

    @Override
    public @Nullable RecipeIngredientOptions<GuiGraphicsExtractor> pinRecipeOptions(RecipeBrowserRecipe recipe, int x, int y) {
        return options == null ? null : options.open(this.castRecipeLayout(recipe.layout()), x, y);
    }

    @Override
    public void renderRecipeOverlays(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY) {
        IRecipeLayoutDrawable<?> layout = this.castRecipeLayout(recipe.layout());
        layout.setPosition(x, y);
        layout.drawOverlays(graphics.unwrap(), mouseX, mouseY);
    }

    @Override
    public void renderRecipeSlotHighlights(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, List<Integer> inputIndexes, int color) {
        if (inputIndexes.isEmpty()) {
            return;
        }
        IRecipeLayoutDrawable<?> layout = this.castRecipeLayout(recipe.layout());
        layout.setPosition(x, y);
        List<IRecipeSlotView> inputSlots = layout.getRecipeSlotsView().getSlotViews(RecipeIngredientRole.INPUT);
        // JEI stores slot rectangles in recipe-local coordinates. setPosition alone
        // positions the layout for hit testing, not the pose used by drawHighlight.
        graphics.pose().pushMatrix();
        try {
            graphics.pose().translate(x, y);
            for (int inputIndex : inputIndexes) {
                if (inputIndex >= 0 && inputIndex < inputSlots.size()) {
                    inputSlots.get(inputIndex).drawHighlight(graphics.unwrap(), color);
                }
            }
        } finally {
            graphics.pose().popMatrix();
        }
    }

    @Override
    public void tickRecipe(RecipeBrowserRecipe recipe) {
        this.castRecipeLayout(recipe.layout()).tick();
    }

    @Override
    public boolean canBookmarkRecipe(RecipeBrowserRecipe recipe) {
        return browser != null && browser.canBookmark(recipe);
    }

    @Override
    public boolean isRecipeBookmarked(RecipeBrowserRecipe recipe) {
        return browser != null && browser.bookmarked(recipe);
    }

    @Override
    public void toggleRecipeBookmark(RecipeBrowserRecipe recipe) {
        if (browser != null) browser.toggleBookmark(recipe);
    }

    @Override
    public List<List<ItemStack>> recipeInputAlternatives(RecipeBrowserRecipe recipe) {
        return this.castRecipeLayout(recipe.layout()).getRecipeSlotsView().getSlotViews(RecipeIngredientRole.INPUT)
            .stream().map(slot -> slot.getItemStacks().filter(stack -> !stack.isEmpty()).toList()).toList();
    }

    @Override
    public boolean supportsTransfer(RecipeBrowserRecipe recipe) {
        var player = Minecraft.getInstance().player;
        if (player == null) return false;
        var category = this.castRecipeLayout(recipe.layout()).getRecipeCategory();
        return this.transferHandler(player.inventoryMenu, category).isPresent();
    }

    @Override
    public boolean supportsRecipeSorting() { return this.browser != null; }

    @Override
    public boolean isRecipeSortStageEnabled(RecipeBrowserSortStage stage) {
        return browser != null && browser.enabled(stage);
    }

    @Override
    public void toggleRecipeSortStage(RecipeBrowserSortStage stage) {
        if (browser != null) browser.toggleSort(stage);
    }

    @Override
    public boolean supportsNativeTransfer(AbstractContainerMenu menu) {
        return NativeCraftingJei.supports(menu)
            || menu instanceof NativeRecipeMenu.Network target && (aeJei || target instanceof RefinedRecipeTarget)
                && target.siu$hasRecipeTarget();
    }

    @Override
    public RecipeBrowserTransferPlan recipeTransferPlan(RecipeBrowserRecipe recipe, AbstractContainerMenu menu) {
        if (recipe == null || menu == null) {
            this.debugTransfer("plan-null-input", "plan skipped reason=null-input recipe={} menu={}", recipe == null ? "null" : recipe.uid(), this.describeMenu(menu));
            return null;
        }

        IRecipeLayoutDrawable<?> layout = this.castRecipeLayout(recipe.layout());
        IRecipeCategory<?> category = layout.getRecipeCategory();
        IRecipeTransferHandler<AbstractContainerMenu, Object> handler = this.transferHandler(menu, category).orElse(null);
        if (handler == null) {
            this.debugTransfer(
                "no-handler|" + recipe.uid() + "|" + this.describeMenu(menu) + "|" + this.describeCategory(category),
                "plan skipped reason=no-handler recipe={} menu={} category={}",
                recipe.uid(),
                this.describeMenu(menu),
                this.describeCategory(category)
            );
            return null;
        }

        if (NativeCraftingJei.supports(menu)) return NativeCraftingJei.plan(menu, layout, handler);
        if (supportsNativeTransfer(menu)) return NativeJeiTransfers.plan(this, recipe, menu, handler,
                NativeTransferTooltip::lines,
                error -> (graphics, x, y, mouseX, mouseY) -> error.showError(
                        graphics.unwrap(), mouseX, mouseY, layout.getRecipeSlotsView(), x, y));
        Object rawRecipe = layout.getRecipe();
        List<IRecipeSlotView> inputSlots = layout.getRecipeSlotsView().getSlotViews(RecipeIngredientRole.INPUT);
        TransferPlanSlots transferSlots = this.transferPlanSlots(handler, menu, rawRecipe, inputSlots);
        if (transferSlots.recipeSlots().isEmpty() || transferSlots.mappings().isEmpty()) {
            this.debugTransfer(
                "no-slots|" + recipe.uid() + "|" + this.describeMenu(menu) + "|" + handler.getClass().getName(),
                "plan skipped reason=no-transfer-slots recipe={} menu={} handler={} inputSlots={} recipeSlots={} mappings={}",
                recipe.uid(),
                this.describeMenu(menu),
                handler.getClass().getName(),
                inputSlots.size(),
                transferSlots.recipeSlots().size(),
                transferSlots.mappings().size()
            );
            return null;
        }

        Rect2i button = layout.getRecipeTransferButtonArea();
        if (button.getWidth() <= 0 || button.getHeight() <= 0) {
            this.debugTransfer(
                "bad-button|" + recipe.uid() + "|" + this.describeMenu(menu) + "|" + button.getWidth() + "x" + button.getHeight(),
                "plan skipped reason=bad-button-rect recipe={} menu={} rect={}x{}+{},{}",
                recipe.uid(),
                this.describeMenu(menu),
                button.getWidth(),
                button.getHeight(),
                button.getX(),
                button.getY()
            );
            return null;
        }

        List<Integer> recipeSlotIds = transferSlots.recipeSlots()
            .stream()
            .map(slot -> slot.index)
            .distinct()
            .toList();
        List<RecipeBrowserTransferSlot> requirements = new ArrayList<>();
        for (TransferSlotMapping mapping : transferSlots.mappings()) {
            IRecipeSlotView inputSlot = inputSlots.get(mapping.inputIndex());
            if (inputSlot.isEmpty()) {
                continue;
            }

            List<ItemStack> alternatives = inputSlot.getItemStacks()
                .filter(stack -> !stack.isEmpty())
                .map(stack -> stack.copyWithCount(Math.max(1, stack.getCount())))
                .toList();
            if (alternatives.isEmpty()) {
                this.debugTransfer(
                    "empty-alternatives|" + recipe.uid() + "|" + this.describeMenu(menu) + "|" + mapping.inputIndex(),
                    "plan skipped reason=empty-alternatives recipe={} menu={} inputIndex={} targetSlot={}",
                    recipe.uid(),
                    this.describeMenu(menu),
                    mapping.inputIndex(),
                    mapping.targetSlot().index
                );
                return null;
            }

            requirements.add(new RecipeBrowserTransferSlot(mapping.inputIndex(), mapping.targetSlot().index, alternatives));
        }

        if (requirements.isEmpty()) {
            this.debugTransfer(
                "empty-requirements|" + recipe.uid() + "|" + this.describeMenu(menu),
                "plan skipped reason=empty-requirements recipe={} menu={} inputSlots={} mappings={}",
                recipe.uid(),
                this.describeMenu(menu),
                inputSlots.size(),
                transferSlots.mappings().size()
            );
            return null;
        }

        return new RecipeBrowserTransferPlan(
            new RecipeBrowserTransferRect(button.getX(), button.getY(), button.getWidth(), button.getHeight()),
            recipeSlotIds,
            requirements
        );
    }

    @Override
    public RecipeBrowserEntry recipeIngredientAt(RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY) {
        IRecipeLayoutDrawable<?> layout = this.castRecipeLayout(recipe.layout());
        layout.setPosition(x, y);
        Optional<IRecipeSlotDrawable> slot = layout
            .getSlotUnderMouse(mouseX, mouseY)
            .map(slotUnderMouse -> slotUnderMouse.slot());
        if (slot.isEmpty()) {
            return null;
        }

        Optional<ITypedIngredient<?>> displayed = slot.get().getDisplayedIngredient();
        if (displayed.isPresent()) {
            return this.wrapTypedIngredient(displayed.get());
        }

        return slot.get()
            .getAllIngredients()
            .filter(ingredient -> ingredient != null)
            .findFirst()
            .map(this::wrapTypedIngredient)
            .orElse(null);
    }

    @Override public List<com.salts_inventory_update.api.client.desktop.DesktopWindowBounds> recipeIngredientBounds(RecipeBrowserRecipe recipe,int x,int y) {
        var layout=this.castRecipeLayout(recipe.layout());layout.setPosition(x,y);
        var result=new ArrayList<com.salts_inventory_update.api.client.desktop.DesktopWindowBounds>();
        for(var view:layout.getRecipeSlotsView().getSlotViews()) if(!view.isEmpty() && view instanceof IRecipeSlotDrawable slot) {
            var rect=slot.getAreaIncludingBackground();
            var artwork=new com.salts_inventory_update.api.client.desktop.DesktopWindowBounds(rect.getX(),rect.getY(),rect.getWidth(),rect.getHeight());
            var cached=controllerHitBounds.get(slot);
            if(cached==null || !cached.artwork().equals(artwork)) {
                cached=new HitGeometry(artwork,RecipeHitBounds.find(artwork,slot::isMouseOver));controllerHitBounds.put(slot,cached);
            }
            var hit=cached.hit();
            if(hit!=null) result.add(new com.salts_inventory_update.api.client.desktop.DesktopWindowBounds(x+hit.x(),y+hit.y(),hit.width(),hit.height()));
        }
        return List.copyOf(result);
    }

    @Override
    public boolean handleRecipeMouseScrolled(RecipeBrowserRecipe recipe, int x, int y, double mouseX, double mouseY, double scrollX, double scrollY) {
        IRecipeLayoutDrawable<?> layout = this.castRecipeLayout(recipe.layout());
        layout.setPosition(x, y);
        IJeiInputHandler inputHandler = layout.getInputHandler();
        return inputHandler.handleMouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean handleRecipeMouseClicked(RecipeBrowserRecipe recipe, int x, int y, MouseButtonEvent event, boolean doubleClick) {
        IRecipeLayoutDrawable<?> layout = this.castRecipeLayout(recipe.layout());
        layout.setPosition(x, y);
        IJeiInputHandler inputHandler = layout.getInputHandler();
        return inputHandler.handleInput(event.x(), event.y(), new RecipeMouseInput(event, true));
    }

    @Override
    public boolean handleRecipeMouseReleased(RecipeBrowserRecipe recipe, int x, int y, MouseButtonEvent event) {
        IRecipeLayoutDrawable<?> layout = this.castRecipeLayout(recipe.layout());
        layout.setPosition(x, y);
        IJeiInputHandler inputHandler = layout.getInputHandler();
        return inputHandler.handleInput(event.x(), event.y(), new RecipeMouseInput(event, false));
    }

    @Override
    public boolean handleRecipeMouseDragged(RecipeBrowserRecipe recipe, int x, int y, MouseButtonEvent event, double dragX, double dragY) {
        IRecipeLayoutDrawable<?> layout = this.castRecipeLayout(recipe.layout());
        layout.setPosition(x, y);
        IJeiInputHandler inputHandler = layout.getInputHandler();
        InputConstants.Key key = InputConstants.Type.MOUSE.getOrCreate(event.button());
        return inputHandler.handleMouseDragged(event.x(), event.y(), key, dragX, dragY);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private Optional<IRecipeTransferHandler<AbstractContainerMenu, Object>> transferHandler(AbstractContainerMenu menu, IRecipeCategory<?> category) {
        return (Optional) this.runtime.getRecipeTransferManager().getRecipeTransferHandler(menu, (IRecipeCategory) category);
    }

    private TransferPlanSlots transferPlanSlots(
        IRecipeTransferHandler<AbstractContainerMenu, Object> handler,
        AbstractContainerMenu menu,
        Object recipe,
        List<IRecipeSlotView> inputSlots
    ) {
        if (menu instanceof InventoryMenu && recipe instanceof RecipeHolder<?> holder
            && holder.value() instanceof CraftingRecipe crafting) {
            // JEI displays a 3x3 layout even for a 2x2 player recipe. Shapeless inputs can be
            // anywhere in that display. The server rebuilds the actual shape from the recipe.
            if (!crafting.canCraftInDimensions(2, 2)) return TransferPlanSlots.EMPTY;
            List<Slot> grid = this.menuSlotRange(menu, 1, 4);
            if (grid.size() != 4) return TransferPlanSlots.EMPTY;
            List<TransferSlotMapping> mappings = new ArrayList<>();
            for (int i = 0; i < inputSlots.size(); i++) {
                if (inputSlots.get(i).isEmpty()) continue;
                if (mappings.size() == grid.size()) return TransferPlanSlots.EMPTY;
                mappings.add(new TransferSlotMapping(i, grid.get(mappings.size())));
            }
            return new TransferPlanSlots(grid, mappings);
        }
        IRecipeTransferInfo<AbstractContainerMenu, Object> transferInfo = this.transferInfo(handler);
        if (transferInfo != null) {
            if (!this.canHandleTransfer(transferInfo, menu, recipe)) {
                this.debugTransfer(
                    "can-handle-false|" + this.describeMenu(menu) + "|" + handler.getClass().getName(),
                    "slot lookup failed reason=can-handle-false menu={} handler={} transferInfo={} recipeClass={}",
                    this.describeMenu(menu),
                    handler.getClass().getName(),
                    transferInfo.getClass().getName(),
                    recipe == null ? "null" : recipe.getClass().getName()
                );
                return TransferPlanSlots.EMPTY;
            }

            List<Slot> recipeSlots = this.transferRecipeSlots(transferInfo, menu, recipe);
            if (recipeSlots.isEmpty() || inputSlots.size() > recipeSlots.size()) {
                this.debugTransfer(
                    "slot-mismatch|" + this.describeMenu(menu) + "|" + handler.getClass().getName() + "|" + inputSlots.size() + "|" + recipeSlots.size(),
                    "slot lookup failed reason=slot-mismatch menu={} handler={} transferInfo={} inputSlots={} recipeSlots={}",
                    this.describeMenu(menu),
                    handler.getClass().getName(),
                    transferInfo.getClass().getName(),
                    inputSlots.size(),
                    recipeSlots.size()
                );
                return TransferPlanSlots.EMPTY;
            }

            List<TransferSlotMapping> mappings = new ArrayList<>();
            for (int i = 0; i < inputSlots.size(); i++) {
                mappings.add(new TransferSlotMapping(i, recipeSlots.get(i)));
            }
            return new TransferPlanSlots(recipeSlots, mappings);
        }

        TransferPlanSlots fallback = this.fallbackVanillaTransferPlanSlots(menu, inputSlots);
        if (fallback == TransferPlanSlots.EMPTY || fallback.recipeSlots().isEmpty() || fallback.mappings().isEmpty()) {
            this.debugTransfer(
                "fallback-empty|" + this.describeMenu(menu) + "|" + handler.getClass().getName() + "|" + inputSlots.size(),
                "slot lookup failed reason=fallback-empty menu={} handler={} inputSlots={} menuSlots={}",
                this.describeMenu(menu),
                handler.getClass().getName(),
                inputSlots.size(),
                menu.slots.size()
            );
        }
        return fallback;
    }

    private TransferPlanSlots fallbackVanillaTransferPlanSlots(AbstractContainerMenu menu, List<IRecipeSlotView> inputSlots) {
        if (menu instanceof CraftingMenu) {
            return this.rangeTransferPlanSlots(menu, inputSlots, 1, 9);
        }
        if (menu instanceof CrafterMenu) {
            return this.rangeTransferPlanSlots(menu, inputSlots, 0, 9);
        }
        if (menu instanceof InventoryMenu) {
            return this.playerInventoryCraftingTransferPlanSlots(menu, inputSlots);
        }
        return TransferPlanSlots.EMPTY;
    }

    private TransferPlanSlots rangeTransferPlanSlots(AbstractContainerMenu menu, List<IRecipeSlotView> inputSlots, int slotStart, int slotCount) {
        List<Slot> recipeSlots = this.menuSlotRange(menu, slotStart, slotCount);
        if (recipeSlots.size() != slotCount || inputSlots.size() > recipeSlots.size()) {
            return TransferPlanSlots.EMPTY;
        }

        List<TransferSlotMapping> mappings = new ArrayList<>();
        for (int i = 0; i < inputSlots.size(); i++) {
            mappings.add(new TransferSlotMapping(i, recipeSlots.get(i)));
        }
        return new TransferPlanSlots(recipeSlots, mappings);
    }

    private TransferPlanSlots playerInventoryCraftingTransferPlanSlots(AbstractContainerMenu menu, List<IRecipeSlotView> inputSlots) {
        List<Slot> recipeSlots = this.menuSlotRange(menu, 1, 4);
        if (recipeSlots.size() != 4) {
            return TransferPlanSlots.EMPTY;
        }

        int[] playerGridInputIndexes = { 0, 1, 3, 4 };
        Set<Integer> mappedInputIndexes = new LinkedHashSet<>();
        for (int inputIndex : playerGridInputIndexes) {
            mappedInputIndexes.add(inputIndex);
        }

        for (int i = 0; i < inputSlots.size(); i++) {
            if (!mappedInputIndexes.contains(i) && !inputSlots.get(i).isEmpty()) {
                return TransferPlanSlots.EMPTY;
            }
        }

        List<TransferSlotMapping> mappings = new ArrayList<>();
        for (int i = 0; i < playerGridInputIndexes.length; i++) {
            int inputIndex = playerGridInputIndexes[i];
            if (inputIndex < inputSlots.size()) {
                mappings.add(new TransferSlotMapping(inputIndex, recipeSlots.get(i)));
            }
        }
        return new TransferPlanSlots(recipeSlots, mappings);
    }

    private List<Slot> menuSlotRange(AbstractContainerMenu menu, int slotStart, int slotCount) {
        if (slotStart < 0 || slotCount <= 0 || slotStart + slotCount > menu.slots.size()) {
            return List.of();
        }
        return List.copyOf(menu.slots.subList(slotStart, slotStart + slotCount));
    }

    @SuppressWarnings("unchecked")
    private IRecipeTransferInfo<AbstractContainerMenu, Object> transferInfo(Object handler) {
        return this.transferInfo(handler, Collections.newSetFromMap(new IdentityHashMap<>()));
    }

    @SuppressWarnings("unchecked")
    private IRecipeTransferInfo<AbstractContainerMenu, Object> transferInfo(Object handler, Set<Object> seen) {
        if (handler == null || !seen.add(handler)) {
            return null;
        }

        Object transferInfo = this.field(handler, "transferInfo");
        if (transferInfo instanceof IRecipeTransferInfo<?, ?> info) {
            return (IRecipeTransferInfo<AbstractContainerMenu, Object>) info;
        }

        Object assignableTransferInfo = this.fieldAssignable(handler, IRecipeTransferInfo.class);
        if (assignableTransferInfo instanceof IRecipeTransferInfo<?, ?> info) {
            return (IRecipeTransferInfo<AbstractContainerMenu, Object>) info;
        }

        Object nestedHandler = this.field(handler, "handler");
        if (nestedHandler != null && nestedHandler != handler) {
            IRecipeTransferInfo<AbstractContainerMenu, Object> nestedInfo = this.transferInfo(nestedHandler, seen);
            if (nestedInfo != null) {
                return nestedInfo;
            }
        }

        for (Object nested : this.fieldsAssignable(handler, IRecipeTransferHandler.class)) {
            IRecipeTransferInfo<AbstractContainerMenu, Object> nestedInfo = this.transferInfo(nested, seen);
            if (nestedInfo != null) {
                return nestedInfo;
            }
        }

        return null;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean canHandleTransfer(IRecipeTransferInfo<AbstractContainerMenu, Object> transferInfo, AbstractContainerMenu menu, Object recipe) {
        return ((IRecipeTransferInfo) transferInfo).canHandle(menu, recipe);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private List<Slot> transferRecipeSlots(IRecipeTransferInfo<AbstractContainerMenu, Object> transferInfo, AbstractContainerMenu menu, Object recipe) {
        return ((IRecipeTransferInfo) transferInfo).getRecipeSlots(menu, recipe);
    }

    private IIngredientManager manager() {
        return this.runtime.getIngredientManager();
    }

    private IIngredientFilter filter() {
        return this.runtime.getIngredientFilter();
    }

    private IRecipeManager recipeManager() {
        return this.runtime.getRecipeManager();
    }

    private boolean matchesJeiKey(IJeiKeyMapping mapping, int key) {
        if (mapping == null || mapping.isUnbound() || key == InputConstants.UNKNOWN.getValue()) {
            return false;
        }
        return mapping.isActiveAndMatches(InputConstants.Type.KEYSYM.getOrCreate(key));
    }

    private <T> RecipeBrowserEntry tabIcon(IIngredientType<T> type) {
        return this.manager()
            .getAllIngredients(type)
            .stream()
            .findFirst()
            .map(ingredient -> new RecipeBrowserEntry(type.getUid(), type, ingredient))
            .orElse(null);
    }

    private IIngredientType<?> type(RecipeBrowserTab tab) {
        if (tab == null) {
            return null;
        }
        return this.manager().getIngredientTypeForUid(tab.uid()).orElse(null);
    }

    private <T> List<RecipeBrowserEntry> filteredEntries(IIngredientType<T> type) {
        return new JeiIngredients(type.getUid(), type, this.filter().getFilteredIngredients(type));
    }

    private RecipeBrowserCategory wrapCategory(IRecipeCategory<?> category) {
        return new RecipeBrowserCategory(
            category.getRecipeType().getUid().toString(),
            category.getTitle(),
            category.getWidth(),
            category.getHeight(),
            category
        );
    }

    private <R> List<RecipeBrowserRecipe> recipesUnchecked(IFocusGroup focusGroup, RecipeBrowserCategory category) {
        IRecipeCategory<R> recipeCategory = this.castCategory(category.category());
        List<R> recipes = this.recipeManager()
            .createRecipeLookup(recipeCategory.getRecipeType())
            .limitFocus(focusGroup.getAllFocuses())
            .get()
            .toList();
        List<RecipeBrowserRecipe> entries = new ArrayList<>(recipes.size());
        for (int i = 0; i < recipes.size(); i++) {
            R recipe = recipes.get(i);
            Optional<IRecipeLayoutDrawable<R>> layout = this.recipeManager().createRecipeLayoutDrawable(recipeCategory, recipe, focusGroup);
            if (layout.isEmpty()) {
                continue;
            }
            Object recipeId = recipe instanceof RecipeHolder<?> holder && holder.value() instanceof CraftingRecipe
                ? holder.id() : recipeCategory.getRegistryName(recipe);
            String stableRecipeId = recipeId == null ? null : recipeId.toString();
            String uid = category.uid() + ":" + (stableRecipeId == null ? i : stableRecipeId);
            Rect2i rect = layout.get().getRectWithBorder();
            entries.add(new RecipeBrowserRecipe(
                uid,
                category.uid(),
                stableRecipeId,
                rect.getWidth(),
                rect.getHeight(),
                recipe,
                layout.get(),
                NativeRecipeButton.create(this.recipeManager(), layout.get(), PluginButton::new)
            ));
        }
        RecipeOrder.sort(entries, this, this::itemInputs);
        return entries;
    }

    private List<List<ItemStack>> itemInputs(RecipeBrowserRecipe entry) {
        var layout = this.castRecipeLayout(entry.layout());
        var slots = layout.getRecipeSlotsView().getSlotViews(RecipeIngredientRole.INPUT);
        List<List<ItemStack>> inputs = new ArrayList<>(slots.size());
        for (IRecipeSlotView slot : slots) {
            var options = slot.getItemStacks().filter(stack -> !stack.isEmpty()).toList();
            if (!options.isEmpty()) inputs.add(options);
        }
        return inputs;
    }

    private RecipeBrowserEntry wrapTypedIngredient(ITypedIngredient<?> ingredient) {
        return new RecipeBrowserEntry(ingredient.getType().getUid(), ingredient.getType(), ingredient.getIngredient());
    }

    private <T> void renderUnchecked(GuiGraphicsExtractor graphics, RecipeBrowserEntry entry, int x, int y) {
        IIngredientType<T> type = this.castType(entry.type());
        T ingredient = this.castIngredient(entry.ingredient());
        IIngredientRenderer<T> renderer = this.manager().getIngredientRenderer(type);
        int renderX = x + Math.max(0, (16 - renderer.getWidth()) / 2);
        int renderY = y + Math.max(0, (16 - renderer.getHeight()) / 2);
        renderer.render(graphics.unwrap(), ingredient, renderX, renderY);
    }

    private <T> List<Component> tooltipUnchecked(RecipeBrowserEntry entry) {
        IIngredientType<T> type = this.castType(entry.type());
        T ingredient = this.castIngredient(entry.ingredient());
        IIngredientRenderer<T> renderer = this.manager().getIngredientRenderer(type);
        TooltipFlag flag = Minecraft.getInstance().options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL;
        var lines = renderer.getTooltip(ingredient, flag);
        var owner = this.<T>typedIngredient(entry).flatMap(this.runtime.getJeiHelpers().getModIdHelper()::getModNameForTooltip);
        return JeiIngredients.withOwner(lines, owner);
    }

    private <T> IFocusGroup focusGroup(RecipeBrowserEntry entry, RecipeBrowserMode mode) {
        if (entry == null || mode == null || mode == RecipeBrowserMode.INGREDIENTS) {
            return null;
        }
        IIngredientType<T> type = this.castType(entry.type());
        T ingredient = this.castIngredient(entry.ingredient());
        var factory = this.runtime.getJeiHelpers().getFocusFactory();
        if (mode == RecipeBrowserMode.RECIPES) {
            return factory.createFocusGroup(List.of(factory.createFocus(RecipeIngredientRole.OUTPUT, type, ingredient)));
        }
        // JEI's Uses key includes stations, even when the recipe consumes only other ingredients.
        return factory.createFocusGroup(List.of(
            factory.createFocus(RecipeIngredientRole.INPUT, type, ingredient),
            factory.createFocus(RecipeIngredientRole.CATALYST, type, ingredient)));
    }

    private <T> Optional<ITypedIngredient<T>> typedIngredient(RecipeBrowserEntry entry) {
        if (entry == null || entry.type() == null || entry.ingredient() == null) {
            return Optional.empty();
        }
        IIngredientType<T> type = this.castType(entry.type());
        T ingredient = this.castIngredient(entry.ingredient());
        return this.manager().createTypedIngredient(type, ingredient, true);
    }

    private Object field(Object target, String fieldName) {
        if (target == null) {
            return null;
        }
        for (Class<?> owner = target.getClass(); owner != null && owner != Object.class; owner = owner.getSuperclass()) {
            try {
                Field field = owner.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(target);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // Try the next class in the hierarchy.
            }
        }
        return null;
    }

    private Object fieldAssignable(Object target, Class<?> type) {
        List<Object> values = this.fieldsAssignable(target, type);
        return values.isEmpty() ? null : values.getFirst();
    }

    private List<Object> fieldsAssignable(Object target, Class<?> type) {
        if (target == null || type == null) {
            return List.of();
        }

        List<Object> values = new ArrayList<>();
        for (Class<?> owner = target.getClass(); owner != null && owner != Object.class; owner = owner.getSuperclass()) {
            for (Field field : owner.getDeclaredFields()) {
                if (!type.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(target);
                    if (value != null && value != target) {
                        values.add(value);
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // Ignore inaccessible implementation details.
                }
            }
        }
        return values;
    }

    @SuppressWarnings("unchecked")
    private <T> IIngredientType<T> castType(Object type) {
        return (IIngredientType<T>) type;
    }

    @SuppressWarnings("unchecked")
    private <T> IRecipeCategory<T> castCategory(Object category) {
        return (IRecipeCategory<T>) category;
    }

    @SuppressWarnings("unchecked")
    private <T> IRecipeLayoutDrawable<T> castRecipeLayout(Object layout) {
        return (IRecipeLayoutDrawable<T>) layout;
    }

    @SuppressWarnings("unchecked")
    private <T> T castIngredient(Object ingredient) {
        return (T) ingredient;
    }

    private String titleFor(IIngredientType<?> type) {
        if (type == VanillaTypes.ITEM_STACK) {
            return "Items";
        }
        String uid = type.getUid();
        int separator = uid.indexOf(':');
        if (separator >= 0 && separator + 1 < uid.length()) {
            uid = uid.substring(separator + 1);
        }
        if (uid.contains("fluid")) {
            return "Fluids";
        }
        String normalized = uid.replace('_', ' ').replace('-', ' ').trim();
        if (normalized.isEmpty()) {
            normalized = type.getUid();
        }
        String[] words = normalized.toLowerCase(Locale.ROOT).split(" ");
        StringBuilder title = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (!title.isEmpty()) {
                title.append(' ');
            }
            title.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return title.isEmpty() ? type.getUid() : title.toString();
    }

    private void debugTransfer(String key, String message, Object... args) {
        if (!JEI_TRANSFER_DEBUG) {
            return;
        }

        long now = System.currentTimeMillis();
        if (key.equals(this.lastTransferDebugKey) && now - this.lastTransferDebugAt < 2_000L) {
            return;
        }
        this.lastTransferDebugKey = key;
        this.lastTransferDebugAt = now;
        CompatibilityLog.warn("JEI_TRANSFER_DIAG " + message, args);
    }

    private String describeCategory(IRecipeCategory<?> category) {
        if (category == null) {
            return "none";
        }
        return category.getClass().getName()
            + "/type="
            + category.getRecipeType().getUid()
            + "/recipeClass="
            + category.getRecipeType().getRecipeClass().getName();
    }

    private String describeMenu(@Nullable AbstractContainerMenu menu) {
        if (menu == null) {
            return "none";
        }

        return menu.getClass().getName()
            + "/type="
            + this.safeMenuKey(menu)
            + "/containerId="
            + menu.containerId
            + "/slots="
            + menu.slots.size();
    }

    private String safeMenuKey(AbstractContainerMenu menu) {
        try {
            MenuType<?> menuType = menu.getType();
            ResourceLocation key = BuiltInRegistries.MENU.getKey(menuType);
            return key == null ? "unknown" : key.toString();
        } catch (RuntimeException ignored) {
            return "unknown";
        }
    }

    private record TransferPlanSlots(List<Slot> recipeSlots, List<TransferSlotMapping> mappings) {
        private static final TransferPlanSlots EMPTY = new TransferPlanSlots(List.of(), List.of());
    }

    private record TransferSlotMapping(int inputIndex, Slot targetSlot) {
    }

    private static final class PluginButton extends NativeRecipeButton {
        PluginButton(java.util.function.Supplier<mezz.jei.api.gui.buttons.IIconButtonController> factory) {
            super(factory);
        }

        @Override
        public void render(GuiGraphicsExtractor graphics, int x, int y, int size, int mouseX, int mouseY, float tickProgress) {
            if (icon != null) icon.draw(graphics.unwrap(), x + (size - icon.getWidth()) / 2, y + (size - icon.getHeight()) / 2);
            controller.drawExtras(graphics.unwrap(), new Rect2i(x, y, size, size), mouseX, mouseY, tickProgress);
        }

        @Override
        public boolean press(MouseButtonEvent event, boolean simulate) {
            return active() && controller.onPress(new RecipeMouseInput(event, simulate));
        }
    }

    private record RecipeMouseInput(MouseButtonEvent event, boolean simulate) implements IJeiUserInput {
        @Override
        public InputConstants.Key getKey() {
            return InputConstants.Type.MOUSE.getOrCreate(this.event.button());
        }

        @Override
        public int getModifiers() {
            return (this.event.hasShiftDown() ? 1 : 0) | (this.event.hasControlDown() ? 2 : 0) | (this.event.hasAltDown() ? 4 : 0);
        }

        @Override
        public boolean isSimulate() {
            return this.simulate;
        }

        @Override
        public boolean is(KeyMapping keyMapping) {
            return keyMapping.matchesMouse(this.event.button());
        }

        @Override
        public boolean is(IJeiKeyMapping keyMapping) {
            return keyMapping.isActiveAndMatches(this.getKey());
        }
    }
}
