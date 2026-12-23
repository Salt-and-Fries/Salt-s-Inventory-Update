package com.salts_inventory_update.compat.jei;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserNativeTransfer;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;
import com.salts_inventory_update.compat.nativewindows.StationJei;
import com.salts_inventory_update.compat.recipebrowser.RecipeOrder;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserCategory;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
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
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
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
import org.jspecify.annotations.Nullable;

final class RuntimeRecipeBrowserAccess implements RecipeBrowserNativeTransfer {
    private static final String AE_HANDLERS = "tamaized.ae2jeiintegration.integration.modules.jei.transfer.";
    private static final String UNIVERSAL = "mezz.jei.library.recipes.UniversalRecipeTransferHandlerAdapter";
    private static final ClassValue<Field> UNIVERSAL_HANDLER = new ClassValue<>() {
        @Override protected Field computeValue(Class<?> adapter) {
            try {
                Field field = adapter.getDeclaredField("universalRecipeTransferHandler");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException failure) {
                throw new IllegalStateException("Cannot identify the JEI universal transfer provider", failure);
            }
        }
    };
    private final boolean aeJei = DesktopEnvironment.isModLoaded("ae2jeiintegration");
    private record HitGeometry(com.salts_inventory_update.api.client.desktop.DesktopWindowBounds artwork,
                               com.salts_inventory_update.api.client.desktop.DesktopWindowBounds hit) { }
    private final java.util.Map<IRecipeSlotDrawable,HitGeometry> controllerHitBounds=new java.util.WeakHashMap<>();
    private static final String FAVORITES_TAB_UID = "salts_inventory_update:jei_favorites";
    private static final String RECENT_TAB_UID = "salts_inventory_update:jei_recent";
    private static final int RECENT_HISTORY_LIMIT = 64;
    private static final boolean JEI_TRANSFER_DEBUG = Boolean.getBoolean("salts_inventory_update.jeiTransferDebug");
    private final IJeiRuntime runtime;
    private final List<RecipeBrowserEntry> recentEntries = new ArrayList<>();
    private String lastTransferDebugKey = "";
    private long lastTransferDebugAt;

    RuntimeRecipeBrowserAccess(IJeiRuntime runtime) {
        this.runtime = runtime;
    }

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
        // Core defaults to the first ingredient tab unless the player pinned another one.
        // Pack-specific types can sort before Minecraft and hide ordinary item searches.
        types.sort(Comparator.comparingInt((IIngredientType<?> type) -> type == VanillaTypes.ITEM_STACK ? 0 : 1)
                .thenComparing(IIngredientType::getUid));
        List<RecipeBrowserTab> tabs = new ArrayList<>();
        tabs.add(new RecipeBrowserTab(FAVORITES_TAB_UID, Component.literal("Favorites"), null, RecipeBrowserTabKind.FAVORITES));
        tabs.add(new RecipeBrowserTab(RECENT_TAB_UID, Component.literal("Recent"), null, RecipeBrowserTabKind.RECENT));
        for (IIngredientType<?> type : types) {
            if (!this.hasIngredients(type)) {
                continue;
            }
            String uid = type.getUid();
            tabs.add(new RecipeBrowserTab(uid, Component.literal(this.titleFor(type)), this.tabIcon(type)));
        }
        return tabs;
    }

    @Override
    public List<RecipeBrowserEntry> filteredEntries(RecipeBrowserTab tab) {
        if (tab != null && tab.kind() == RecipeBrowserTabKind.FAVORITES) {
            return this.elementEntries(this.bookmarkList());
        }
        if (tab != null && tab.kind() == RecipeBrowserTabKind.RECENT) {
            return this.recentEntries();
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
    public void addLookupHistory(RecipeBrowserEntry entry) {
        this.addRecentEntry(entry);
        Object lookupHistory = this.lookupHistory();
        Object bookmark = this.createIngredientBookmark(entry);
        if (lookupHistory != null && bookmark != null) {
            this.invoke(lookupHistory, "add", new Class<?>[] { this.classForName("mezz.jei.gui.bookmarks.IBookmark") }, bookmark);
        }
    }

    @Override
    public List<RecipeBrowserCategory> recipeCategories(RecipeBrowserEntry entry, RecipeBrowserMode mode) {
        IFocus<?> focus = this.focus(entry, mode);
        if (focus == null) {
            return List.of();
        }
        return this.recipeManager()
            .createRecipeCategoryLookup()
            .limitFocus(List.of(focus))
            .get()
            .map(this::wrapCategory)
            .toList();
    }

    @Override
    public List<RecipeBrowserRecipe> recipes(RecipeBrowserEntry entry, RecipeBrowserMode mode, RecipeBrowserCategory category) {
        IFocus<?> focus = this.focus(entry, mode);
        if (focus == null) {
            return List.of();
        }
        IFocusGroup focusGroup = this.runtime.getJeiHelpers().getFocusFactory().createFocusGroup(List.of(focus));
        return this.recipesUnchecked(focus, focusGroup, category);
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
        this.castCategory(category.category()).getIcon().draw(graphics.unwrap(), x, y);
    }

    @Override
    public void renderRecipe(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY) {
        IRecipeLayoutDrawable<?> layout = this.castRecipeLayout(recipe.layout());
        layout.setPosition(x, y);
        layout.drawRecipe(graphics.unwrap(), mouseX, mouseY);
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
        for (int inputIndex : inputIndexes) {
            if (inputIndex >= 0 && inputIndex < inputSlots.size()) {
                inputSlots.get(inputIndex).drawHighlight(graphics.unwrap(), color);
            }
        }
    }

    @Override
    public void tickRecipe(RecipeBrowserRecipe recipe) {
        this.castRecipeLayout(recipe.layout()).tick();
    }

    @Override
    public boolean canBookmarkRecipe(RecipeBrowserRecipe recipe) {
        return this.createRecipeBookmark(recipe) != null;
    }

    @Override
    public boolean isRecipeBookmarked(RecipeBrowserRecipe recipe) {
        Object bookmarkList = this.bookmarkList();
        Object bookmark = this.createRecipeBookmark(recipe);
        return bookmarkList != null && bookmark != null && this.invokeBoolean(bookmarkList, "contains", false, this.classForName("mezz.jei.gui.bookmarks.IBookmark"), bookmark);
    }

    @Override
    public void toggleRecipeBookmark(RecipeBrowserRecipe recipe) {
        Object bookmarkList = this.bookmarkList();
        Object bookmark = this.createRecipeBookmark(recipe);
        if (bookmarkList != null && bookmark != null) {
            this.invoke(bookmarkList, "toggleBookmark", new Class<?>[] { this.classForName("mezz.jei.gui.bookmarks.IBookmark") }, bookmark);
        }
    }

    @Override
    public boolean isRecipeSortStageEnabled(RecipeBrowserSortStage stage) {
        Object recipeSorterStage = this.recipeSorterStage(stage);
        Object sorterStages = this.invoke(this.clientConfig(), "getRecipeSorterStages");
        return recipeSorterStage != null && sorterStages instanceof Collection<?> collection && collection.contains(recipeSorterStage);
    }

    @Override
    public void toggleRecipeSortStage(RecipeBrowserSortStage stage) {
        Object recipeSorterStage = this.recipeSorterStage(stage);
        if (recipeSorterStage == null) {
            return;
        }

        Object clientConfig = this.clientConfig();
        Class<?> stageClass = recipeSorterStage.getClass();
        if (this.isRecipeSortStageEnabled(stage)) {
            this.invoke(clientConfig, "disableRecipeSorterStage", new Class<?>[] { stageClass }, recipeSorterStage);
        } else {
            this.invoke(clientConfig, "enableRecipeSorterStage", new Class<?>[] { stageClass }, recipeSorterStage);
        }
    }

    @Override
    public boolean supportsNativeTransfer(AbstractContainerMenu menu) {
        return StationJei.supports(menu)
            || aeJei && menu instanceof NativeRecipeMenu target && target.siu$hasRecipeTarget();
    }

    private @Nullable RecipeBrowserTransferPlan nativeTransferPlan(AbstractContainerMenu menu,
            IRecipeLayoutDrawable<?> layout, IRecipeTransferHandler<AbstractContainerMenu, Object> handler) {
        String name = nativeHandlerName(handler);
        if (!(name.equals(AE_HANDLERS + "UseCraftingRecipeTransfer")
                || name.equals(AE_HANDLERS + "EncodePatternTransferHandler"))) return null;
        var player = Minecraft.getInstance().player;
        var rect = layout.getRecipeTransferButtonArea();
        if (player == null || rect.getWidth() <= 0 || rect.getHeight() <= 0) return null;
        var slots = layout.getRecipeSlotsView();
        var recipe = layout.getRecipe();
        // The native handler knows the ME network and virtual pattern slots.
        // JEI's preview never performs transfers or sends an action.
        var preview = handler.transferRecipe(menu, recipe, slots, player, false, false);
        if (preview != null && preview.getType() == IRecipeTransferError.Type.INTERNAL) return null;
        var action = new Action(preview == null || preview.getType().allowsTransfer,
                () -> nativeTransferTooltip(preview, name), maximum -> {
            if (player != Minecraft.getInstance().player || !supportsNativeTransfer(menu)) return;
            ((NativeRecipeMenu) menu).siu$invokeRecipeTransfer(() ->
                    handler.transferRecipe(menu, recipe, slots, player, maximum, true));
        });
        return new RecipeBrowserTransferPlan(new RecipeBrowserTransferRect(rect.getX(), rect.getY(),
                rect.getWidth(), rect.getHeight()), List.of(), List.of(), action);
    }

    private static String nativeHandlerName(IRecipeTransferHandler<?, ?> handler) {
        // AE2's encoder is universal. Inspect its owner, then preview and
        // activate through the same adapter that JEI returned for this menu.
        if (!handler.getClass().getName().equals(UNIVERSAL)) return handler.getClass().getName();
        try {
            return UNIVERSAL_HANDLER.get(handler.getClass()).get(handler).getClass().getName();
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot read the JEI universal transfer provider", failure);
        }
    }

    private List<Component> nativeTransferTooltip(@Nullable IRecipeTransferError preview, String handler) {
        // The pack JEI exposes its builder through IGuiHelper. The older JEI
        // compile target has the same builder interface but no factory yet.
        if (preview != null && invoke(runtime.getJeiHelpers().getGuiHelper(), "createTooltipBuilder") instanceof ITooltipBuilder builder) {
            preview.getTooltip(builder);
            var lines = new ArrayList<Component>();
            for (var line : builder.getLines()) {
                line.left().ifPresent(text -> lines.add(text instanceof Component component
                        ? component : Component.literal(text.getString())));
            }
            if (!lines.isEmpty()) return lines;
        }
        var label = Component.translatable(handler.equals(AE_HANDLERS + "EncodePatternTransferHandler")
                ? "ae2.rei_jei_integration.encode_pattern" : "jei.tooltip.transfer");
        if (preview != null && !preview.getType().allowsTransfer) label.withStyle(net.minecraft.ChatFormatting.RED);
        return List.of(label);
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

        if (StationJei.supports(menu)) return StationJei.plan(menu, layout, handler);
        if (supportsNativeTransfer(menu)) return nativeTransferPlan(menu, layout, handler);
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

    private boolean hasIngredients(IIngredientType<?> type) {
        return !this.manager().getAllIngredients(type).isEmpty();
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
        List<T> ingredients = this.filter().getFilteredIngredients(type);
        List<RecipeBrowserEntry> entries = new ArrayList<>(ingredients.size());
        String uid = type.getUid();
        for (T ingredient : ingredients) {
            entries.add(new RecipeBrowserEntry(uid, type, ingredient));
        }
        return entries;
    }

    private List<RecipeBrowserEntry> recentEntries() {
        List<RecipeBrowserEntry> entries = new ArrayList<>(this.elementEntries(this.lookupHistory()));
        for (RecipeBrowserEntry recentEntry : this.recentEntries) {
            if (entries.stream().noneMatch(entry -> this.sameRecentEntry(entry, recentEntry))) {
                entries.add(recentEntry);
            }
        }
        return entries;
    }

    private void addRecentEntry(RecipeBrowserEntry entry) {
        if (entry == null || entry.type() == null || entry.ingredient() == null) {
            return;
        }

        this.recentEntries.removeIf(existing -> this.sameRecentEntry(existing, entry));
        this.recentEntries.add(0, entry);
        while (this.recentEntries.size() > RECENT_HISTORY_LIMIT) {
            this.recentEntries.remove(this.recentEntries.size() - 1);
        }
    }

    private boolean sameRecentEntry(RecipeBrowserEntry left, RecipeBrowserEntry right) {
        if (left == null || right == null || !Objects.equals(left.typeUid(), right.typeUid())) {
            return false;
        }

        Object leftBookmark = this.createIngredientBookmark(left);
        Object rightBookmark = this.createIngredientBookmark(right);
        if (leftBookmark != null && rightBookmark != null) {
            return leftBookmark.equals(rightBookmark);
        }
        return Objects.equals(left.ingredient(), right.ingredient());
    }

    private List<RecipeBrowserEntry> elementEntries(Object source) {
        Object elements = this.invoke(source, "getElements");
        if (!(elements instanceof Iterable<?> iterable)) {
            return List.of();
        }

        List<RecipeBrowserEntry> entries = new ArrayList<>();
        for (Object element : iterable) {
            Object typedIngredient = this.invoke(element, "getTypedIngredient");
            if (!(typedIngredient instanceof ITypedIngredient<?> ingredient)) {
                continue;
            }
            Object bookmark = this.invoke(element, "getBookmark");
            Object opaque = bookmark instanceof Optional<?> optional ? optional.orElse(null) : null;
            entries.add(this.wrapTypedIngredient(ingredient, opaque));
        }
        return entries;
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

    private <R> List<RecipeBrowserRecipe> recipesUnchecked(IFocus<?> focus, IFocusGroup focusGroup, RecipeBrowserCategory category) {
        IRecipeCategory<R> recipeCategory = this.castCategory(category.category());
        List<R> recipes = this.recipeManager()
            .createRecipeLookup(recipeCategory.getRecipeType())
            .limitFocus(List.of(focus))
            .get()
            .toList();
        List<RecipeBrowserRecipe> entries = new ArrayList<>(recipes.size());
        for (int i = 0; i < recipes.size(); i++) {
            R recipe = recipes.get(i);
            Optional<IRecipeLayoutDrawable<R>> layout = this.recipeManager().createRecipeLayoutDrawable(recipeCategory, recipe, focusGroup);
            if (layout.isEmpty()) {
                continue;
            }
            Object recipeId = recipeCategory.getRegistryName(recipe);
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
                layout.get()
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
        return this.wrapTypedIngredient(ingredient, null);
    }

    private RecipeBrowserEntry wrapTypedIngredient(ITypedIngredient<?> ingredient, Object opaque) {
        return new RecipeBrowserEntry(ingredient.getType().getUid(), ingredient.getType(), ingredient.getIngredient(), opaque);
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
        return renderer.getTooltip(ingredient, flag);
    }

    private <T> IFocus<T> focus(RecipeBrowserEntry entry, RecipeBrowserMode mode) {
        if (entry == null || mode == null || mode == RecipeBrowserMode.INGREDIENTS) {
            return null;
        }
        IIngredientType<T> type = this.castType(entry.type());
        T ingredient = this.castIngredient(entry.ingredient());
        RecipeIngredientRole role = mode == RecipeBrowserMode.RECIPES ? RecipeIngredientRole.OUTPUT : RecipeIngredientRole.INPUT;
        return this.runtime.getJeiHelpers().getFocusFactory().createFocus(role, type, ingredient);
    }

    private Object bookmarkList() {
        return this.field(this.runtime.getBookmarkOverlay(), "bookmarkList");
    }

    private Object lookupHistory() {
        Object overlay = this.runtime.getBookmarkOverlay();
        Object lookupHistoryOverlay = this.field(overlay, "lookupHistoryOverlay");
        return this.invoke(lookupHistoryOverlay, "getLookupHistory");
    }

    private Object clientConfig() {
        Object configs = this.invokeStatic("mezz.jei.common.Internal", "getJeiClientConfigs");
        return this.invoke(configs, "getClientConfig");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object recipeSorterStage(RecipeBrowserSortStage stage) {
        Class<?> stageClass = this.classForName("mezz.jei.common.config.RecipeSorterStage");
        if (stageClass == null || !stageClass.isEnum()) {
            return null;
        }
        try {
            return Enum.valueOf((Class<? extends Enum>) stageClass.asSubclass(Enum.class), stage.name());
        } catch (IllegalArgumentException | ClassCastException ignored) {
            return null;
        }
    }

    private Object createIngredientBookmark(RecipeBrowserEntry entry) {
        Optional<? extends ITypedIngredient<?>> typedIngredient = this.typedIngredient(entry);
        if (typedIngredient.isEmpty()) {
            return null;
        }
        return this.invokeStatic(
            "mezz.jei.gui.bookmarks.IngredientBookmark",
            "create",
            new Class<?>[] { this.classForName("mezz.jei.api.ingredients.ITypedIngredient"), this.classForName("mezz.jei.api.runtime.IIngredientManager") },
            typedIngredient.get(),
            this.manager()
        );
    }

    private Object createRecipeBookmark(RecipeBrowserRecipe recipe) {
        if (recipe == null || recipe.layout() == null) {
            return null;
        }
        return this.invokeStatic(
            "mezz.jei.gui.bookmarks.RecipeBookmark",
            "create",
            new Class<?>[] { this.classForName("mezz.jei.api.gui.IRecipeLayoutDrawable"), this.classForName("mezz.jei.api.runtime.IIngredientManager") },
            recipe.layout(),
            this.manager()
        );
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

    private Object invoke(Object target, String methodName) {
        if (target == null) {
            return null;
        }
        try {
            Method method = target.getClass().getMethod(methodName);
            return method.invoke(target);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private Object invoke(Object target, String methodName, Class<?>[] parameterTypes, Object... args) {
        if (target == null || hasNull(parameterTypes)) {
            return null;
        }
        try {
            Method method = target.getClass().getMethod(methodName, parameterTypes);
            return method.invoke(target, args);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private boolean invokeBoolean(Object target, String methodName, boolean fallback) {
        Object value = this.invoke(target, methodName);
        return value instanceof Boolean bool ? bool : fallback;
    }

    private boolean invokeBoolean(Object target, String methodName, boolean fallback, Class<?> parameterType, Object arg) {
        Object value = this.invoke(target, methodName, new Class<?>[] { parameterType }, arg);
        return value instanceof Boolean bool ? bool : fallback;
    }

    private Object invokeStatic(String className, String methodName) {
        return this.invokeStatic(className, methodName, new Class<?>[0]);
    }

    private Object invokeStatic(String className, String methodName, Class<?>[] parameterTypes, Object... args) {
        if (hasNull(parameterTypes)) {
            return null;
        }
        try {
            Class<?> owner = Class.forName(className);
            Method method = owner.getMethod(methodName, parameterTypes);
            return method.invoke(null, args);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private Class<?> classForName(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException | RuntimeException ignored) {
            return null;
        }
    }

    private static boolean hasNull(Class<?>[] parameterTypes) {
        for (Class<?> parameterType : parameterTypes) {
            if (parameterType == null) {
                return true;
            }
        }
        return false;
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
