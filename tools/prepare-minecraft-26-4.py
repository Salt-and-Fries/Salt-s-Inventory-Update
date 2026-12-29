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
        text = (text.replace('((RecipeBookPageAccessor) book.salts_inventory_update$getRecipeBookPage()).salts_inventory_update$getOverlay()', 'book.salts_inventory_update$getOverlay()')
                .replace('page.salts_inventory_update$getOverlay()', 'book.salts_inventory_update$getOverlay()')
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
                      r'com.salts_inventory_update.client.WidgetCoordinates.at(context.nativeGraphics(), \1, \2, () -> entry.widget().extractRenderState(context.nativeGraphics()));', text)
    if name == 'InventoryExpansionSlot':
        text = text.replace('super(inventory, index, x, y);', 'super(inventory, index, x, y, Slot.Section.INVENTORY);')
    if name == 'AutomaticNativeWindow':
        text = re.sub(r'c.state\(\).screen.extractBackground\(g, .*?;\s+c.state\(\).screen.extractRenderState\(g, .*?;',
                      '''com.salts_inventory_update.client.WidgetCoordinates.at(g, c.mouseX() - f.offsetX(), c.mouseY() - f.offsetY(), () -> {
                    c.state().screen.extractBackground(g);
                    c.state().screen.extractRenderState(g);
                });''', text)
    if name == 'NativeFrameBuffer':
        text = re.sub(r'state.screen.extract(Background|RenderState)\(graphics,.*?;', r'state.screen.extract\1(graphics);', text)
    if name == 'AutomaticGuiGraphicsMixin':
        text = (text.replace('Identifier;Z)V', 'Identifier;I)V').replace('Identifier;ZZ)V', 'Identifier;ZI)V')
                .replace('boolean separateTitle', 'int titleLines').replace('separateTitle', 'titleLines'))
    if name == 'AutomaticRecipeBookMixin':
        text = text.replace('{"extractRenderState", "extractTooltip"}', '"extractWidgetRenderState"')
        text = re.sub(r'    @Inject\(method = "isVisible".*?(?=    @Inject\(method = "mouseClicked")', '', text, flags=re.S)
    if name == 'MouseTweaksInputMixin':
        text = text.replace('Screen screen, double x, double y, ', 'Screen screen, ')
    if name == 'MouseTweaksScreenMixin':
        text = text.replace('Slot MT_getSlotUnderMouse(double x, double y) { return screen().mouseTweaksSlotAt(x,y); }',
                            '''net.minecraft.client.gui.components.inventory.SlotWidget MT_getHoveredSlot() {
        var mc = net.minecraft.client.Minecraft.getInstance();
        var mouse = mc.mouseHandler;
        var slot = screen().mouseTweaksSlotAt(mouse.getScaledXPos(mc.getWindow()), mouse.getScaledYPos(mc.getWindow()));
        return slot == null ? null : com.salts_inventory_update.client.WidgetCoordinates.slot(slot);
    }''').replace('onMouseScrolled(screen(),x,y,amount)', 'onMouseScrolled(screen(),amount)')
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
