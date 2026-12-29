"""Adapt unchanged 26.3 Java trees to the 26.4 widget and extractor APIs."""
import re
import sys
from pathlib import Path


def port(name, text):
    text = (text.replace('net.minecraft.client.renderer.RenderPipelines', 'net.minecraft.client.gui.GuiPipeline')
            .replace('RenderPipelines.GUI_TEXTURED', 'GuiPipeline.TEXTURED')
            .replace('com.mojang.renderpearl.api.pipeline.RenderPipeline', 'net.minecraft.client.gui.GuiPipeline')
            .replace('com/mojang/renderpearl/api/pipeline/RenderPipeline', 'net/minecraft/client/gui/GuiPipeline')
            .replace('RenderGuiLayerEvent', 'RenderHudLayerEvent')
            .replace('net.minecraft.util.Mth.clamp(', 'Math.clamp(').replace('Mth.clamp(', 'Math.clamp(')
            .replace('new KeyEvent(key, scan, modifiers)', 'new KeyEvent(key, scan, modifiers, false)')
            .replace('.getNumberOfVisibleRecipes()', '.getVisibleRecipes().size()')
            .replace('row.control.visible = visible;', 'row.control.setVisible(visible);')
            .replace('boolean tooltipSeparateTitle', 'int tooltipSeparateTitle')
            .replace('tooltipSeparateTitle', 'tooltipTitleLines'))
    text = re.sub(r'\b(widget|w|widget\(\))\.visible\b(?!\()', r'\1.isVisible()', text)
    if name in {'InventoryDesktopScreen', 'SaltsInventoryConfigScreen', 'ForceContainersConfigScreen'}:
        text = text.replace('extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickProgress)',
                            'extractBackground(GuiGraphicsExtractor graphics)')
        text = text.replace('public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickProgress) {',
                            '''public void extractRenderState(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX(), mouseY = graphics.mouseY();
        float tickProgress = graphics.partialTicks();''')
        text = text.replace('super.extractRenderState(graphics, mouseX, mouseY, tickProgress)', 'super.extractRenderState(graphics)')
    if name == 'InventoryDesktopScreen':
        # MenuScreens no longer has a mutable SCREENS map. Route overrides at lookup
        # time and fetch the untouched constructor directly for a native window.
        text = re.sub(r'^ *import (?:java.lang.reflect.Field|com.salts_inventory_update.mixin.client.MenuScreensAccessor);\n'
                      r'|^ +private static .*(?:VANILLA_SCREEN_CONSTRUCTORS =|Field menuScreensField;).*\n'
                      r'|^ +VANILLA_SCREEN_CONSTRUCTORS.putIfAbsent.*\n', '', text, flags=re.M)
        restore = text.index('                MenuScreens.ScreenConstructor<?, ?> original = VANILLA_SCREEN_CONSTRUCTORS.get(menuType);')
        end_restore = text.index('\n            }\n            return !stillForced;', restore)
        text = text[:restore] + '                screens.remove(menuType);' + text[end_restore:]
        start = text.index('    private static Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> getMenuScreenConstructors()')
        end = text.index('    private static @Nullable MenuType<?> safeMenuType', start)
        text = text[:start] + '''    public static MenuScreens.ScreenConstructor<?, ?> nativeContainerConstructor(MenuType<?> type) {
        return DesktopMenuScreens.original(type);
    }

''' + text[end:]
        text = text.replace('getMenuScreenConstructors()', 'DesktopMenuScreens.overrides')
        text = text.replace('VANILLA_SCREEN_CONSTRUCTORS.get(menuType)', 'nativeContainerConstructor(menuType)')
        text = text.replace('package com.salts_inventory_update.client;', 'package com.salts_inventory_update.client;\nimport com.salts_inventory_update.api.client.gui.WidgetCoordinates;')
        text = (text.replace('((RecipeBookPageAccessor) book.salts_inventory_update$getRecipeBookPage()).salts_inventory_update$getOverlay()', 'book.salts_inventory_update$getOverlay()')
                .replace('page.salts_inventory_update$getOverlay()', 'book.salts_inventory_update$getOverlay()')
                .replace('book.salts_inventory_update$getTabButtons().forEach(collect);',
                         '''var bar = book.salts_inventory_update$getTabBar();
            if (bar != null) for (var child : bar.children())
                if (child instanceof net.minecraft.client.gui.components.AbstractWidget tab) collect.accept(tab);''')
                .replace('page.salts_inventory_update$listButtons(collect);', 'page.salts_inventory_update$getButtons().forEach(collect);')
                .replace('accessor.salts_inventory_update$getX()', 'overlay.getX()')
                .replace('accessor.salts_inventory_update$getY()', 'overlay.getY()')
                .replace('recipeBook.init(syntheticWidth, syntheticHeight, this.minecraft, false)', 'recipeBook.init(syntheticWidth, syntheticHeight, this.minecraft)')
                .replace('recipeBook.extractRenderState(graphics, mouseX, mouseY, tickProgress);',
                         'WidgetCoordinates.at(graphics, mouseX, mouseY, () -> recipeBook.extractRenderState(graphics));')
                .replace('recipeBook.extractTooltip(graphics, mouseX, mouseY, null);',
                         '// Native recipe widgets schedule their own tooltips during extraction.')
                .replace('window.recipeBook.slotClicked(hit.slot());', 'window.recipeBook.slotClicked(WidgetCoordinates.slot(hit.slot()));')
                .replace('hit.slot()), hit.x(), hit.y());', 'hit.slot()), hit.x(), hit.y(), hit.slot().getSection());')
                .replace('DyeColor.GRAY.getTextureDiffuseColor()', '0xFF474F52')
                .replace('extractRenderState(menu, graphics, partialTick, leftPos, topPos)', 'extractRenderState(menu, graphics, leftPos, topPos)')
                .replace('InventoryScreen.extractEntityInInventoryFollowsMouse(', 'WidgetCoordinates.entity('))
    if name == 'DesktopWidgetHost':
        text = re.sub(r'entry.widget\(\).extractRenderState\(context.nativeGraphics\(\), ([^,]+),\s+([^,]+), 0\);',
                      r'com.salts_inventory_update.api.client.gui.WidgetCoordinates.at(context.nativeGraphics(), \1, \2, () -> entry.widget().extractRenderState(context.nativeGraphics()));', text)
    if name == 'InventoryExpansionSlot':
        text = text.replace('super(inventory, index, x, y);', 'super(inventory, index, x, y, Slot.Section.INVENTORY);')
    if name == 'AutomaticNativeWindow':
        text = re.sub(r'c.state\(\).screen.extractBackground\(g, .*?;\s+c.state\(\).screen.extractRenderState\(g, .*?;',
                      '''com.salts_inventory_update.api.client.gui.WidgetCoordinates.at(g, c.mouseX() - f.offsetX(), c.mouseY() - f.offsetY(), () -> {
                    c.state().screen.extractBackground(g);
                    c.state().screen.extractRenderState(g);
                });''', text)
    if name in {'KitchenScreenMixin', 'TomsTradingWindows'}:
        text = text.replace('com.salts_inventory_update.compat.nativewindows.mixin.NativeHoverAccess', 'NativeHoverAccess')
        text = text.replace('NativeHoverAccess', 'com.salts_inventory_update.compat.nativewindows.NativeHoverOverride')
    if name == 'TradingPostWindows':
        text = (text.replace('return merchantScreen(menu).salts_inventory_compat$scrollOffset();',
                             '''var area = merchantScreen(menu).salts_inventory_compat$tradeArea();
        return area == null ? 0 : (int) (area.getScrollAmount() / 20);''')
                .replace('merchantScreen(menu).salts_inventory_compat$scrollOffset(Math.max(0,Math.min(maxScroll(menu),target)));',
                         '''var area = merchantScreen(menu).salts_inventory_compat$tradeArea();
        if (area != null) area.setScrollAmount(20 * Math.clamp(target, 0, maxScroll(menu)));''')
                .replace('merchantScreen(menu).salts_inventory_compat$selectedOffer(index);',
                         '''merchantScreen(menu).salts_inventory_compat$selectedOffer(index);
                    merchantScreen(menu).salts_inventory_compat$hasSelectedTrade(true);'''))
    if name == 'NativeFrameBuffer':
        text = re.sub(r'state.screen.extract(Background|RenderState)\(graphics,.*?;', r'state.screen.extract\1(graphics);', text)
    if name == 'AutomaticGuiGraphicsMixin':
        text = (text.replace('Identifier;Z)V', 'Identifier;I)V').replace('Identifier;ZZ)V', 'Identifier;ZI)V')
                .replace('boolean separateTitle', 'int titleLines').replace('separateTitle', 'titleLines'))
    if name == 'AutomaticRecipeBookMixin':
        text = text.replace('{"extractRenderState", "extractTooltip"}', '"extractWidgetRenderState"')
        text = re.sub(r'    @Inject\(method = "isVisible".*?(?=    @Inject\(method = "mouseClicked")', '', text, flags=re.S)
    if name == 'HudMixin':
        text = text.replace('GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci', 'CallbackInfo ci')
    if name == 'CompatibilityBootstrap':
        # No matching 26.4 Create Fly or Modern Dynamics release. The AE2 desktop
        # requires a precise native ABI which its 26.4.1 alpha no longer exposes.
        text = re.sub(r'^ +(?:if \(DesktopEnvironment.isModLoaded\("fabricloader"\)\) )?'
                      r'initialize\("(?:ae2|create|moderndynamics)",.*?;\n', '', text, flags=re.M)
    if name == 'MouseTweaksInputMixin':
        text = text.replace('Screen screen, double x, double y, ', 'Screen screen, ')
    if name == 'MouseTweaksScreenMixin':
        text = text.replace('Slot MT_getSlotUnderMouse(double x, double y) { return screen().mouseTweaksSlotAt(x,y); }',
                            '''net.minecraft.client.gui.components.inventory.SlotWidget MT_getHoveredSlot() {
        var mc = net.minecraft.client.Minecraft.getInstance();
        var mouse = mc.mouseHandler;
        var slot = screen().mouseTweaksSlotAt(mouse.getScaledXPos(mc.getWindow()), mouse.getScaledYPos(mc.getWindow()));
        return slot == null ? null : com.salts_inventory_update.api.client.gui.WidgetCoordinates.slot(slot);
    }''').replace('onMouseScrolled(screen(),x,y,amount)', 'onMouseScrolled(screen(),amount)')
    text = re.sub(r'\b(box|button|toggle|open|filter)\.visible\b(?!\()', r'\1.isVisible()', text)
    text = re.sub(r'(\w+)\.isVisible\(\) = ([^;]+);', r'\1.setVisible(\2);', text)
    text = (text.replace('button.isHoveredOrFocused()', '(button.isHovered() || button.isFocused())')
            .replace('new net.minecraft.client.input.KeyEvent(key,scan,modifiers)', 'new net.minecraft.client.input.KeyEvent(key,scan,modifiers,false)')
            .replace('new Slot(getContainer(),i,old.x,old.y)', 'new Slot(getContainer(),i,old.x,old.y,old.getSection())')
            .replace('original.getContainerSlot(), original.x, original.y);', 'original.getContainerSlot(), original.x, original.y, original.getSection());')
            .replace('.GUI_TEXTURED', '.TEXTURED')
            .replace('SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(action.event()),',
                     'SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(SoundEvent.createVariableRangeEvent(action.event())),'))
    text = re.sub(r'forUI\((SoundEvents\.(?:UI_BUTTON_CLICK|BOOK_PAGE_TURN)),\s*1(?:\.0F)?\)', r'forUI(\1)', text)
    if name in {'WorkspaceSoundOptionsMixin', 'WorkspaceControlsOptionsMixin'}:
        text = re.sub(r'Button\.visible = (true|false);', r'Button.setVisible(\1);', text)
    if name == 'WorkspaceOpacityVertexMixin':
        text = re.sub(r'state.pipeline\(\).getColorTargetStates\(\).*?isPresent\(\);',
                      'state.pipeline() == net.minecraft.client.gui.GuiPipeline.TEXTURED_PREMULTIPLIED_ALPHA;', text, flags=re.S)
    if name == 'OvenPower':
        text = (text.replace('int last', 'long last').replace('int stored', 'long stored')
                .replace('Integer.BYTES', 'Long.BYTES').replace('putInt(', 'putLong(').replace('getInt()', 'getLong()'))
    if name == 'NativeTransferTooltip':
        text = text.replace('text.getString()', 'text.getString(Integer.MAX_VALUE)')
    if name in {'CuriosDesktopMenu', 'CuriosIntegration', 'CuriosPanelDefinition'}:
        text = text.replace('canToggleRender()', 'canToggleRendering()').replace('getRenderStatus()', 'isCurioRendering()')
    if name in {'SophisticatedStorageCompat', 'SophisticatedBackpacksCompat'}:
        text = re.sub(r'MenuType<\w+> (limited|settings|limitedSettings) = Mod', r'var \1 = Mod', text)
    if name == 'AbstractContainerScreenAccessor':
        text = re.sub(r'    @Accessor\("hoveredSlot"\)\s+void .*?;\n', '', text)
        text = re.sub(r'    @Invoker\("extractTooltip"\)\s+void .*?;\n', '', text)
        text = text.replace('Set<Slot>', 'Set<net.minecraft.client.gui.components.inventory.SlotWidget>')
    if name == 'StorageScreenBaseMixin':
        text = text.replace('implements SophisticatedScreenAccess,', '''implements
        com.salts_inventory_update.compat.sophisticated.client.StorageWidgets, SophisticatedScreenAccess,''')
        text = text.replace('    @Shadow private Button sortButton;', '''    @Shadow private Slot hoveredSlot;
    @Override public void salts$hover(Slot slot) { hoveredSlot = slot; }
    @Invoker("slotWidget")
    public abstract net.minecraft.client.gui.components.inventory.SlotWidget salts$widget(Slot slot);
    @Shadow private Button sortButton;''')
        text = text.replace('((AbstractContainerScreenAccessor) (Object) this).salts_inventory_update$setHoveredSlot(',
                            'salts$hover(')
    if name == 'SettingsScreenMixin':
        # SettingsScreen now looks up its own hovered slot at the supplied pointer.
        text = re.sub(r'        \(\(AbstractContainerScreenAccessor\) \(Object\) this\).*?;\n', '', text, flags=re.S)
    if name == 'SophisticatedHostedScreenBridge':
        text = (text.replace('Set<Slot> quickCraftSlots', 'var quickCraftSlots')
                .replace('List<Slot> previousSlots', 'var previousSlots')
                .replace('if (nativeSlot != null) quickCraftSlots.add(nativeSlot);',
                         '''if (nativeSlot != null && screen instanceof StorageWidgets widgets) {
                    var widget = widgets.salts$widget(nativeSlot);
                    if (widget != null) quickCraftSlots.add(widget);
                }''')
                .replace('((AbstractContainerScreenAccessor) screen).salts_inventory_update$setHoveredSlot(slot);',
                         'if (screen instanceof StorageWidgets widgets) widgets.salts$hover(slot);'))
    if name == 'SophisticatedHostedScreenDefinition':
        text = text.replace('text.visible &&', 'text.isVisible() &&')
    if name == 'LockedCardSlot':
        text = text.replace('super(player.getInventory(), index, x, y);',
                            'super(player.getInventory(), index, x, y, index < 9 ? Section.HOTBAR : Section.INVENTORY);')
    if name in {'XyFabricatorInput', 'VitaeRoutingMixin'}:
        text = text.replace('    protected ' + name + '(',  '''    private net.minecraft.client.gui.components.inventory.SlotWidget salts$target;
    @Override protected net.minecraft.client.gui.components.inventory.SlotWidget getHoveredSlot() {
        return salts$target == null ? super.getHoveredSlot() : salts$target;
    }
    protected ''' + name + '(')
        text = text.replace('hoveredSlot = menu.getSlot(cell.menuSlotId());',
                            'salts$target = com.salts_inventory_update.api.client.gui.WidgetCoordinates.slot(menu.getSlot(cell.menuSlotId()));')
        text = text.replace('hoveredSlot', 'salts$target')
    if name == 'PowahChrome':
        text = text.replace('import net.minecraft.client.renderer.texture.DynamicTexture;',
                            'import net.minecraft.client.renderer.texture.ExternalTextureProvider;\nimport net.minecraft.client.renderer.texture.TextureResources;')
        text = text.replace('.register(frame,new DynamicTexture(()->"SIU Powah window",result));',
                            '.registerProvider(frame,new ExternalTextureProvider(TextureResources.from2dImage(()->"SIU Powah window",result)));')
    if name == 'LibzPortraitMixin':
        for axis in 'xy':
            text = text.replace(f'MouseHandler;{axis}pos()D', f'MouseHandler;getScaled{axis.upper()}Pos(Lcom/mojang/blaze3d/platform/Window;)D')
            text = text.replace(f'.mouseHandler.{axis}pos()', f'.mouseHandler.getScaled{axis.upper()}Pos(Minecraft.getInstance().getWindow())')
        text = re.sub(r'\(MouseHandler (\w+)\)', r'(MouseHandler \1, com.mojang.blaze3d.platform.Window window)', text)
    if name in {'JeiShelf', 'ReiShelf', 'RuntimeReiRecipeBrowserAccess', 'ReviewedNativeWindows', 'AdditionalLights',
                'TabbedGearTemplate', 'LibzCharacterTabs', 'TradingPostWindows'}:
        # Keep translated and masked hover coordinates on the same extractor used by the widget.
        def draw(m):
            widget, method, mc, graphics, x, y = m.groups()
            return ('com.salts_inventory_update.api.client.gui.WidgetCoordinates.at(' + graphics + ', ' + x + ', ' + y
                    + ', () -> ' + widget + '.' + method + '(' + (mc or '') + graphics + '));')
        text = re.sub(r'([\w.]+)\.(extractRenderState|extractBackground|draw|drawTooltips)\((Minecraft.getInstance\(\), )?'
                      r'(graphics|adapted|c.nativeGraphics\(\)|ReiGraphics.adapt\(graphics\)),\s*([^,;]+),\s*([^,;]+?)'
                      r'(?:,\s*(?:0(?:\.0)?[fF]?|delta|tickProgress|c.minecraft\(\).getDeltaTracker\(\).getGameTimeDeltaPartialTick\(false\)))?\);',
                      draw, text)
    return text


if __name__ == '__main__':
    source, overrides, destination = map(Path, sys.argv[1:])
    for path in source.rglob('*.java'):
        relative = path.relative_to(source)
        if (overrides / relative).is_file():
            continue
        target = destination / relative
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(port(path.stem, path.read_text(encoding='utf-8')), encoding='utf-8')
