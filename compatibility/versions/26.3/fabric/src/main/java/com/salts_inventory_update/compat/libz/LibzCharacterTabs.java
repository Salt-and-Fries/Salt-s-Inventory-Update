package com.salts_inventory_update.compat.libz;

import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.function.Supplier;
import com.salts_inventory_update.api.client.desktop.*;
import net.minecraft.client.input.*;
import net.minecraft.client.renderer.RenderPipelines;
import com.salts_inventory_update.compat.nativewindows.mixin.NativeGuiScreenAccessor;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** LibZ's registered actions and complete native pages, hosted in one Character lifetime. */
public final class LibzCharacterTabs implements DesktopBuiltinAttachment {
    private static final List<LibzCharacterTabs> OWNERS = new ArrayList<>();
    private static LibzCharacterTabs invoking;
    private static volatile boolean initialized;
    private static final Identifier NUTRITION = Identifier.fromNamespaceAndPath("nutritionz", "textures/gui/icons.png");
    private DesktopWindowContext<AbstractContainerMenu, Void> context;
    private Screen page;
    private Object wantedTab;
    private final Map<Object,Long> pendingResponses = new LinkedHashMap<>();
    private final Map<Object,Integer> responseCounts = new HashMap<>();
    private long pendingUntil;
    private boolean disposed;
    private int width = 200, height = 215;
    private boolean attributesOpen;

    public static void initializeClient() {
        if (initialized) return;
        initialized = true;
        DesktopEnvironment.onRegistrationRollback(() -> initialized = false);
        DesktopClientApi.registerBuiltinAttachment(Identifier.fromNamespaceAndPath("salts_inventory_compat", "libz/character_tabs"),
            DesktopWorkspaceWindow.Kind.CHARACTER, LibzCharacterTabs::new);
        DesktopScreenInterceptors.registerNativeNavigation("salts_inventory_compat:inventory_pages", (root, incoming) -> {
            if (!(root instanceof InventoryScreen)) return false;
            if (incoming instanceof InventoryScreen) return true;
            if (DesktopEnvironment.isModLoaded("nutritionz") && incoming.getClass().getName().equals("net.nutritionz.screen.NutritionScreen")) return true;
            return DesktopEnvironment.isModLoaded("libz") && classFor("net.libz.api.Tab").isInstance(incoming)
                && call(incoming,"getParentScreenClass") == null;
        });
        DesktopScreenInterceptors.register("salts_inventory_compat:libz", (mc, incoming) -> {
            if (invoking != null) { invoking.destination(incoming); return true; }
            if (incoming == null) return false;
            for (var owner : List.copyOf(OWNERS)) {
                Object response = owner.pendingResponses.entrySet().stream()
                    .filter(e -> System.nanoTime() <= e.getValue() && selected(e.getKey(), incoming.getClass()))
                    .map(Map.Entry::getKey).findFirst().orElse(null);
                if (response == null) continue;
                int count = owner.responseCounts.getOrDefault(response,1);
                if (count > 1) { owner.responseCounts.put(response,count-1); return true; }
                if (response == owner.wantedTab && !owner.disposed && owner.context != null && owner.context.windowHandle().isOpen()
                        && DesktopClientApi.currentWorkspace().map(DesktopWorkspace::isNativeScreenActive).orElse(false)) {
                    owner.destination(incoming);
                }
                // Also retire a late server response after its owner was closed.
                owner.pendingResponses.remove(response);
                owner.responseCounts.remove(response);
                if (owner.wantedTab == response) owner.wantedTab = null;
                return true;
            }
            return false;
        });
        DesktopClientApi.onClientTick(mc -> {
            if (mc.player == null) OWNERS.clear();
            else {
                for (var owner : OWNERS) {
                    owner.pendingResponses.values().removeIf(until -> System.nanoTime() > until);
                    owner.responseCounts.keySet().retainAll(owner.pendingResponses.keySet());
                }
                OWNERS.removeIf(owner -> owner.disposed && owner.pendingResponses.isEmpty());
            }
        });
    }
    /** Suppress only the duplicate native strip during this hosted page's render. */
    public static boolean renderingPage() { return invoking != null; }
    public static boolean hosted(Object screen) { return invoking != null && invoking.page == screen; }

    public static float portraitScale() { return (float)invoking.scale(); }
    public static int portraitPosition(int local, boolean horizontal) {
        int origin = horizontal ? invoking.px(invoking.context) : invoking.py(invoking.context);
        return origin + Math.round(local * portraitScale());
    }

    // LevelZ 2 polls physical mouse coordinates while its portrait arrows are held.
    public static double portraitMouse(double raw, boolean horizontal) {
        if (invoking == null) return raw;
        var viewport = invoking.context.minecraft().getWindow();
        double ratio = horizontal ? (double)viewport.getScreenWidth()/viewport.getGuiScaledWidth()
            : (double)viewport.getScreenHeight()/viewport.getGuiScaledHeight();
        int origin = horizontal ? invoking.px(invoking.context) : invoking.py(invoking.context);
        return (raw - origin * ratio) / invoking.scale();
    }
    /** Replace only a native page's background frame; widgets retain their complete artwork. */
    public static boolean framelessBackground(GuiGraphicsExtractor graphics, Identifier texture, int x, int y,
            float u, float v, int w, int h, int textureWidth, int textureHeight) {
        if (invoking == null || u != 0 || v != 0 || w != invoking.width || Math.abs(h-invoking.height)>2) return false;
        boolean background = switch (texture.toString()) {
            case "levelz:textures/gui/skill_background.png", "levelz:textures/gui/skill_info_background.png",
                 "jobsaddon:textures/gui/jobs_background.png", "partyaddon:textures/gui/background.png",
                 "nutritionz:textures/gui/icons.png" -> true;
            default -> false;
        };
        if (!background) return false;
        // Sample the publisher's own panel color so resource packs still apply.
        // NutritionZ centers a fixed-size background two pixels below its canvas.
        // Cover the entire canvas too, avoiding a leftover native dimming strip.
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 4, 4, invoking.width, invoking.height, 1, 1, textureWidth, textureHeight);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x+4, y+4, 4, 4, w-8, h-8, textureWidth, textureHeight);
        return true;
    }
    private static Object call(Object owner, String name, Object... args) {
        Class<?> type = owner instanceof Class<?> c ? c : owner.getClass();
        for (var method : type.getMethods()) if (method.getName().equals(name) && method.getParameterCount() == args.length) {
            try { method.setAccessible(true); return method.invoke(owner instanceof Class<?> ? null : owner, args); }
            catch (IllegalArgumentException ignored) { }
            catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException runtime) throw runtime;
                throw new IllegalStateException(name, e.getCause());
            } catch (ReflectiveOperationException e) { throw new IllegalStateException(name, e); }
        }
        throw new IllegalArgumentException(name);
    }
    private static Object staticField(String type, String name) {
        try { return Class.forName(type).getField(name).get(null); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(type + "." + name, e); }
    }
    private List<?> tabs() {
        if (!DesktopEnvironment.isModLoaded("libz")) return List.of();
        Object config = staticField("net.libz.init.ConfigInit", "CONFIG");
        try { if (!config.getClass().getField("inventoryButton").getBoolean(config)) return List.of(); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        return ((List<?>) staticField("net.libz.LibzClient", "inventoryTabs")).stream()
            .filter(tab -> Boolean.TRUE.equals(call(tab, "shouldShow", context.minecraft()))).toList();
    }
    private static boolean selected(Object tab, Class<?> type) { return Boolean.TRUE.equals(call(tab, "isSelectedScreen", type)); }
    private boolean selected(Object tab) { return wantedTab == tab || wantedTab == null && selected(tab, page == null ? InventoryScreen.class : page.getClass()); }
    private void choose(Object tab) {
        if (wantedTab == tab) return;
        if (selected(tab, InventoryScreen.class)) { destination(null); return; }
        Class<?> current = page == null ? InventoryScreen.class : page.getClass();
        if (!Boolean.TRUE.equals(call(tab, "canClick", current, context.minecraft()))) return;
        context.windowHandle().cancelInput();
        wantedTab = tab; pendingUntil = System.nanoTime() + 10_000_000_000L;
        pendingResponses.put(tab,pendingUntil);
        responseCounts.merge(tab,1,Integer::sum);
        scoped(() -> { call(tab, "onClick", context.minecraft()); return null; });
    }
    private void destination(Screen next) {
        if (page == next && wantedTab == null) return;
        context.windowHandle().cancelInput();
        Screen old = page;
        page = next instanceof InventoryScreen ? null : next;
        attributesOpen = false;
        if (next != null && wantedTab != null && selected(wantedTab,next.getClass())) {
            pendingResponses.remove(wantedTab); responseCounts.remove(wantedTab);
        }
        wantedTab = null;
        if (old != null) old.removed();
        if (page != null) {
            boolean nutrition = page.getClass().getName().equals("net.nutritionz.screen.NutritionScreen");
            width = nutrition ? 176 : dimension(page, "backgroundWidth", 200);
            height = nutrition ? 144 : dimension(page, "backgroundHeight", 215);
            Screen target = page;
            scoped(() -> { target.init(width, height); return null; });
        }
    }
    private static int dimension(Screen screen, String field, int fallback) {
        for (Class<?> type = screen.getClass(); type != Screen.class && type != null; type = type.getSuperclass()) try {
            Field value = type.getDeclaredField(field); value.setAccessible(true);
            return Math.max(1, Math.min(1024, value.getInt(screen)));
        } catch (NoSuchFieldException absent) { }
          catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        return fallback;
    }
    private <T> T scoped(Supplier<T> action) {
        Minecraft mc = context.minecraft(); Screen oldScreen = mc.gui.screen(); var previous = invoking;
        invoking = this;
        var accessor = (NativeGuiScreenAccessor) mc.gui;
        if (page != null) accessor.salts_inventory_compat$nativeScreen(page);
        try { return action.get(); }
        finally { accessor.salts_inventory_compat$nativeScreen(oldScreen); invoking = previous; }
    }
    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> c) { context = c; OWNERS.add(this); }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        disposed = true;
        if (page != null) { page.removed(); page = null; }
        if (pendingResponses.isEmpty()) OWNERS.remove(this);
    }
    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (page != null) scoped(() -> { page.setFocused(null); return null; });
    }
    @Override public void cancelPointer(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (page != null) scoped(() -> { page.mouseReleased(new MouseButtonEvent(-1000,-1000,new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0))); page.setDragging(false); return null; });
    }
    @Override public void keyboardFocusChanged(DesktopWindowContext<AbstractContainerMenu, Void> c, boolean focused) {
        if (!focused && page != null) scoped(() -> { page.setFocused(null); return null; });
    }
    @Override public boolean isolatesContent() { return page != null || wantedTab != null; }
    @Override public boolean replacesContent(DesktopWindowContext<AbstractContainerMenu, Void> c) { return isolatesContent(); }
    @Override public Optional<DesktopWindowSize> windowSize() {
        return isolatesContent() ? Optional.of(DesktopWindowSize.of(Math.max(176,(int)Math.ceil(canvasWidth()*scale())+8),
            (int)Math.ceil(height*scale())+26)) : Optional.empty();
    }
    // LevelZ attaches an 82px attributes tray with a 2px gap. Keep the native
    // origin fixed so both the main grid and the tray receive local coordinates.
    private int canvasWidth() { return width + (attributesOpen ? 84 : 0); }
    private void updateTray() {
        if (page == null || !page.getClass().getName().equals("net.levelz.screen.LevelScreen")) return;
        try {
            Field field = page.getClass().getDeclaredField("showAttributes");
            field.setAccessible(true);
            attributesOpen = field.getBoolean(page);
        } catch (NoSuchFieldException absent) {
            attributesOpen = false;
        } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
    }
    private double scale() {
        if (context == null) return 1;
        var viewport = context.minecraft().getWindow();
        return Math.min(1,Math.max(.1,Math.min((viewport.getGuiScaledWidth()-8.0)/canvasWidth(),
            (viewport.getGuiScaledHeight()-49.0)/height)));
    }
    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        context = c;
        if (wantedTab != null && System.nanoTime() > pendingUntil) wantedTab = null;
        if (page != null) scoped(() -> { page.tick(); return null; });
    }
    private int px(DesktopWindowContext<?,?> c) { return c.contentX() + 4; }
    private int py(DesktopWindowContext<?,?> c) { return c.contentY() + 4; }
    @Override public void renderContent(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        context = c;
        if (page == null) { c.text(Component.translatable("connect.joining"), px(c)+8, py(c)+8, 0xff404040, false); return; }
        double scale = scale();
        c.withTransform(px(c), py(c), (float)scale, () -> scoped(() -> {
            int x = (int)((c.mouseX()-px(c))/scale), y = (int)((c.mouseY()-py(c))/scale);
            float delta = c.minecraft().getDeltaTracker().getGameTimeDeltaPartialTick(false);
            // Modern Screen separates the background pass from the widgets.
            if (!page.getClass().getName().equals("net.nutritionz.screen.NutritionScreen"))
                page.extractBackground(c.nativeGraphics(), x, y, delta);
            page.extractRenderState(c.nativeGraphics(), x, y, delta);
            return null;
        }));
    }
    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        context = c;
        if (!isolatesContent() && DesktopEnvironment.isModLoaded("nutritionz")) {
            var button = nutritionButton(c);
            boolean hover = contains(button,c.mouseX(),c.mouseY());
            c.texture(NUTRITION, button.x(),button.y(),hover?185:176,10,9,9,9,9,256,256);
        }
        var visible = tabs();
        if (visible.isEmpty()) return;
        Object background = staticField("net.libz.LibzClient", "inventoryTabBackground");
        if (background == null) background = staticField("net.libz.LibzClient", "DEFAULT_TAB_BACKGROUND");
        int x = c.windowX(); int i = 0;
        for (Object tab : visible) {
            boolean active = selected(tab), first = i++ == 0;
            int h = (int)call(background, "getHeight", first, active);
            c.texture((Identifier)call(background, "texture"), x, c.windowY() - (active ? 23 : 21),
                (int)call(background, "getU", first, active), (int)call(background, "v"), 24, h, 24, h,
                (int)call(background, "textureWidth"), (int)call(background, "textureHeight"));
            Identifier icon = (Identifier) call(tab, "getTexture");
            if (icon != null) c.texture(icon, x+5, c.windowY()-16, 0,0,14,14,14,14,14,14);
            else { ItemStack item = (ItemStack) call(tab, "getItemStack", c.minecraft()); if (item != null) c.item(item,x+4,c.windowY()-17); }
            x += 25;
        }
    }
    private Object tabAt(DesktopWindowContext<?,?> c, double x, double y) {
        int offset = 0;
        for (Object tab : tabs()) {
            if (x >= c.windowX()+offset && x < c.windowX()+offset+24 && y >= c.windowY()-23 && y < c.windowY()+4) return tab;
            offset += 25;
        }
        return null;
    }
    private boolean inside(DesktopWindowContext<?,?> c, double x, double y) {
        return x >= px(c) && y >= py(c) && x < px(c)+canvasWidth()*scale() && y < py(c)+height*scale();
    }
    private DesktopWindowBounds nutritionButton(DesktopWindowContext<?,?> c) {
        return new DesktopWindowBounds(c.contentX()+162,c.contentY()+5,9,9);
    }
    private static boolean contains(DesktopWindowBounds b,double x,double y) {
        return x>=b.x() && y>=b.y() && x<b.x()+b.width() && y<b.y()+b.height();
    }
    private void openNutrition() {
        call(classFor("net.nutritionz.network.NutritionClientPacket"), "writeC2SNutritionPacket");
        try {
            destination((Screen)classFor("net.nutritionz.screen.NutritionScreen")
                .getConstructor(Component.class).newInstance(Component.translatable("screen.nutritionz")));
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("NutritionZ screen",e); }
    }
    private static Class<?> classFor(String name) {
        try { return Class.forName(name); }
        catch (ClassNotFoundException e) { throw new IllegalStateException(name,e); }
    }
    private MouseButtonEvent local(DesktopWindowContext<?,?> c, MouseButtonEvent e) {
        return new MouseButtonEvent((e.x()-px(c))/scale(), (e.y()-py(c))/scale(), new MouseButtonInfo(e.button(), e.modifiers()));
    }
    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent e, boolean twice) {
        context = c; Object tab = tabAt(c,e.x(),e.y());
        if (tab != null) { if (e.button() == InputConstants.MOUSE_BUTTON_LEFT) choose(tab); return true; }
        if (!isolatesContent() && DesktopEnvironment.isModLoaded("nutritionz") && contains(nutritionButton(c),e.x(),e.y())) {
            if (e.button() == InputConstants.MOUSE_BUTTON_LEFT) openNutrition();
            return true;
        }
        if (page == null || !inside(c,e.x(),e.y())) return false;
        boolean handled = scoped(() -> page.mouseClicked(local(c,e),twice));
        updateTray();
        return handled;
    }
    @Override public boolean mouseReleased(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent e) {
        context=c;return page!=null && scoped(() -> page.mouseReleased(local(c,e)));
    }
    @Override public boolean mouseDragged(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent e, double dx, double dy) {
        context=c;return page!=null && scoped(() -> page.mouseDragged(local(c,e),dx/scale(),dy/scale()));
    }
    @Override public boolean mouseScrolled(DesktopInputContext<AbstractContainerMenu, Void> c,double x,double y,double dx,double dy) {
        context=c;return page!=null && inside(c,x,y) && scoped(() -> page.mouseScrolled((x-px(c))/scale(),(y-py(c))/scale(),dx,dy));
    }
    @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> c,KeyEvent e) {
        context=c;return page!=null && scoped(() -> page.keyPressed(e));
    }
    @Override public boolean keyReleased(DesktopInputContext<AbstractContainerMenu, Void> c,KeyEvent e) {
        context=c;return page!=null && scoped(() -> page.keyReleased(e));
    }
    @Override public boolean charTyped(DesktopInputContext<AbstractContainerMenu, Void> c,CharacterEvent e) {
        context=c;return page!=null && scoped(() -> page.charTyped(e));
    }
    private static boolean typing(GuiEventListener widget) {
        if (widget instanceof EditBox edit && edit.isFocused()) return true;
        return widget instanceof ContainerEventHandler container && container.getFocused()!=null && typing(container.getFocused());
    }
    @Override public boolean wantsTextInput(DesktopWindowContext<AbstractContainerMenu, Void> c) { return page!=null && typing(page); }
    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c,double x,double y) { return isolatesContent(); }
    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        context=c;var result=new ArrayList<DesktopWindowRegion>();
        for(int i=0;i<tabs().size();i++)result.add(DesktopWindowRegion.visualAndInteractive(i*25,-23,24,27).withRole(DesktopHitRole.CONTROL));
        if (!isolatesContent() && DesktopEnvironment.isModLoaded("nutritionz")) {
            var b=nutritionButton(c);
            result.add(DesktopWindowRegion.visualAndInteractive(b.x()-c.windowX(),b.y()-c.windowY(),9,9).withRole(DesktopHitRole.CONTROL));
        }
        return result;
    }
    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c,int x,int y) {
        context=c;
        if (!isolatesContent() && DesktopEnvironment.isModLoaded("nutritionz") && contains(nutritionButton(c),x,y)) {
            c.tooltip(Component.translatable("screen.nutritionz"),x,y);return true;
        }
        Object tab=tabAt(c,x,y);if(tab==null)return false;c.tooltip((Component)call(tab,"getTitle"),x,y);return true;
    }
}
