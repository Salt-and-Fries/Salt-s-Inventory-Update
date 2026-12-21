package com.salts_inventory_update.controlify;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.controlify.config.ControlifyConfig;
import com.salts_inventory_update.controlify.input.*;
import com.salts_inventory_update.controlify.model.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Owns only presentation and inputs; Core continues to own every window and container session. */
public final class SaltsControlifyClient implements DesktopWorkspaceHost, ControllerWorkspaceActions {
    private static final Logger LOGGER = LoggerFactory.getLogger("salts_inventory_controlify");
    private static SaltsControlifyClient instance;
    private final ControlifyConfig config;
    private final RecipeFilterSettings recipeFilters;
    private final WorkspaceCraftFeedback craftFeedback = new WorkspaceCraftFeedback();
    private DesktopWorkspace desktop;
    private RadialWorkspace<UUID> model;
    private RadialInventoryScreen screen;
    private final WorkspaceAnimator<UUID> animator = new WorkspaceAnimator<>();
    private final WorkspacePresentationLayout layout = new WorkspacePresentationLayout();
    private final Map<UUID, DesktopWorkspaceWindow> windows = new LinkedHashMap<>();
    private final Map<UUID, DesktopWorkspaceWindow> windowView = Collections.unmodifiableMap(windows);
    private long tuckedAt;
    private WorkspaceLayout<UUID> lastTuckedPreviewFrame;
    private int lastTuckedPreviewWidth, lastTuckedPreviewHeight;
    private boolean renderingTuckedPreview;
    private boolean synchronizing;

    private SaltsControlifyClient(ControlifyConfig config) {
        this.config = config;
        Path path = Minecraft.getInstance().gameDirectory.toPath().resolve("config/salts_inventory_controlify_recipes.properties");
        RecipeFilterSettings loaded;
        try { loaded = RecipeFilterSettings.load(path); }
        catch (IOException failure) {
            LOGGER.warn("Could not read recipe-wheel preferences; using All", failure);
            loaded = new RecipeFilterSettings(path);
        }
        recipeFilters = loaded;
    }

    RecipeFilter recipeFilter() { return recipeFilters.filter(); }
    RecipeFilter cycleRecipeFilter() {
        try { recipeFilters.set(recipeFilters.filter().next()); }
        catch (IOException failure) { LOGGER.warn("Could not save recipe-wheel filter", failure); }
        return recipeFilters.filter();
    }

    public static void initialize() {
        if (instance != null) return;
        Path path = Minecraft.getInstance().gameDirectory.toPath().resolve("config/salts_inventory_controlify.properties");
        ControlifyConfig config;
        try {
            config = ControlifyConfig.load(path);
        } catch (IOException failure) {
            LOGGER.warn("Could not read controller preferences at {}. Using defaults for this session.", path, failure);
            config = ControlifyConfig.defaults(path);
        }
        instance = new SaltsControlifyClient(config);
        ControlifyInputBridge.initialize(instance, RadialInventoryScreen.class);
        WorkspaceUiSounds.initialize();
        DesktopClientApi.setWorkspaceHost(instance);
        DesktopClientApi.onClientTick(instance::tick);
        DesktopClientApi.onClientTick(WorkspaceUiSounds::tick);
    }

    @Override public boolean enabled() {
        return WorkspaceSearchKeyboard.activeFor(screen) || ControlifyInputBridge.usingController();
    }

    @Override public void opened(DesktopWorkspace workspace) {
        if (synchronizing) return;
        synchronizing = true;
        try {
            boolean changed = desktop == null || !desktop.isValid();
            desktop = workspace;
            UUID requested = null;
            for (var window : desktop.windows()) {
                var state = window.handle().state();
                if (state.inventoryFocused() || state.keyboardFocused()) requested = window.handle().instanceId();
            }
            desktop.forceInventoryHud(true);
            desktop.setContextualRecipePresentation(true);
            desktop.setCharacterEffectsPresentation(true);
            desktop.initialize(Minecraft.getInstance().getWindow().getGuiScaledWidth(), Minecraft.getInstance().getWindow().getGuiScaledHeight());
            Set<UUID> before = new LinkedHashSet<>(windows.keySet());
            var inventory = desktop.ensureWindow(DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY);
            var character = desktop.ensureWindow(DesktopWorkspaceWindow.Kind.CHARACTER);
            desktop.protectWindow(inventory.instanceId());
            desktop.protectWindow(character.instanceId());
            if (changed || model == null || !model.playerInventory().equals(inventory.instanceId())
                    || !model.character().equals(character.instanceId())) {
                WorkspaceSearchKeyboard.resetFor(screen);
                if (screen != null && !changed) {
                    desktop.cancelInput();
                    screen.resetControllerState();
                }
                lastTuckedPreviewFrame = null;
                craftFeedback.reset(); WorkspaceUiSounds.reset();
                model = new RadialWorkspace<>(inventory.instanceId(), character.instanceId());
                animator.reset(); windows.clear(); before.clear(); screen = null;
            }
            UUID focused = model.focused(), selected = model.selected();
            syncWindows();
            UUID newest = requested != null && windows.containsKey(requested) ? requested : inventory.instanceId();
            for (var entry : windows.entrySet()) {
                if (!before.contains(entry.getKey()) && entry.getValue().kind() == DesktopWorkspaceWindow.Kind.OTHER) newest = entry.getKey();
            }
            if (!tuckedAway()) {
                model.open(newest);
                if (screen != null && (!focused.equals(model.focused()) || !selected.equals(model.selected()))) cancelInput();
                if (WorkspacePlatform.screen() != screen) WorkspaceUiSounds.play(WorkspaceUiSounds.Action.OPEN);
                show();
            }
            updateTransferPair();
        } finally { synchronizing = false; }
    }

    private void syncWindows() {
        List<DesktopWorkspaceWindow> snapshot = desktop.windows();
        windows.clear();
        for (var window : snapshot) {
            if (!window.handle().state().visible()) desktop.restoreWindow(window.handle().instanceId());
            windows.put(window.handle().instanceId(), window);
            model.register(window.handle().instanceId(), window.closable());
        }
        model.retain(windows.keySet());
    }

    private void tick(Minecraft minecraft) {
        if (desktop == null) {
            if (enabled()) DesktopClientApi.currentWorkspace().filter(DesktopWorkspace::isNativeScreenActive).ifPresent(this::opened);
            return;
        }
        if (!desktop.isValid() || minecraft.player == null) {
            craftFeedback.reset(); WorkspaceUiSounds.reset();
            desktop.setContextualRecipePresentation(false);
            desktop.setCharacterEffectsPresentation(false);
            if (screen != null && (WorkspacePlatform.screen() == screen || WorkspaceSearchKeyboard.activeFor(screen)))
                WorkspacePlatform.setScreen(null);
            WorkspaceSearchKeyboard.resetFor(screen);
            lastTuckedPreviewFrame = null;
            desktop = null; model = null; windows.clear(); screen = null; animator.reset();
            ControlifyInputBridge.reset();
            return;
        }
        if (!workspaceActive()) {
            if (desktop.isNativeScreenActive() && enabled()) opened(desktop);
            return;
        }
        WorkspaceSearchKeyboard.reconcile(screen);
        if (!enabled()) {
            var focused = tuckedAway() ? null : windows.get(model.focused());
            model.deactivate();
            releasePresentation();
            if (WorkspacePlatform.screen() == screen) WorkspacePlatform.setScreen(null);
            if (focused != null) focused.handle().focus();
            windows.clear();
            return;
        }
        UUID focused = model.focused(), selected = model.selected();
        syncWindows();
        if (!focused.equals(model.focused()) || !selected.equals(model.selected())) {
            cancelInput();
            updateTransferPair();
        }
        craftFeedback.tick(desktop, windows);
        if (WorkspacePlatform.screen() == null && !tuckedAway()) show();
        if (tuckedAway()) desktop.tick();
    }

    private void releasePresentation() {
        WorkspaceSearchKeyboard.resetFor(screen);
        craftFeedback.reset();
        WorkspaceUiSounds.reset();
        desktop.transferPair(null, null);
        desktop.forceInventoryHud(false);
        desktop.setContextualRecipePresentation(false);
        desktop.setCharacterEffectsPresentation(false);
        lastTuckedPreviewFrame = null;
        animator.reset();
    }

    private void show() {
        Minecraft minecraft = Minecraft.getInstance();
        if (screen == null) screen = new RadialInventoryScreen(this, minecraft.player.inventoryMenu, minecraft.player.getInventory());
        // A temporary native screen may have consumed Back or trigger releases.
        ControlifyInputBridge.workspaceOpened();
        if (WorkspacePlatform.screen() != screen) WorkspacePlatform.setScreen(screen);
    }

    private void updateTransferPair() {
        if (model != null) desktop.transferPair(model.focused(), model.selected());
    }

    private Map<UUID, WindowSize> presentationSizes() {
        Map<UUID, WindowSize> sizes = new LinkedHashMap<>();
        windows.forEach((id, window) -> {
            if (!window.handle().isOpen()) return;
            var bounds = desktop.presentationBounds(id);
            sizes.put(id, new WindowSize(Math.max(1, bounds.width()), Math.max(1, bounds.height())));
        });
        return sizes;
    }

    WorkspaceLayout<UUID> animatedLayout(int width, int height) {
        return animatedLayout(width, height, presentationSizes());
    }

    private WorkspaceLayout<UUID> animatedLayout(int width, int height, Map<UUID, WindowSize> sizes) {
        var frame = animator.animate(layout.compute(model, sizes, Math.max(1, width), Math.max(1, height), 1),
                System.nanoTime(), config.animationsEnabled(), 220);
        frame = layout.constrainRadial(model, sizes, frame, Math.max(1, width), Math.max(1, height));
        if (renderingTuckedPreview) {
            lastTuckedPreviewFrame = frame;
            lastTuckedPreviewWidth = width; lastTuckedPreviewHeight = height;
        }
        return frame;
    }

    static SaltsControlifyClient instance() { return instance; }

    void renderTuckedPreview(java.util.function.Consumer<RadialInventoryScreen> render) {
        if (!config.animationsEnabled() || System.nanoTime() - tuckedAt > 260_000_000L || screen == null) return;
        renderingTuckedPreview = true;
        try { render.accept(screen); }
        finally { renderingTuckedPreview = false; }
    }

    /** Retained windows can be restored by the native inventory action during tucked gameplay. */
    public static boolean tuckedWindowsAvailable() {
        return instance != null && instance.tuckedAway() && instance.enabled()
                && WorkspacePlatform.screen() == null && instance.desktop.isValid();
    }

    /** Clearance in current GUI coordinates, independent of Controlify's optional guide scale. */
    public static int tuckedGuideInset(int width, int height) {
        if (!tuckedWindowsAvailable() || width <= 0 || height <= 0) return 0;
        double tabsBottom = TuckedWindowTabs.reservedBottom(width, instance.windows);
        WorkspaceLayout<UUID> departing = null;
        Map<UUID, WindowSize> sizes = Map.of();
        // Sample the same retargetable animation as the departing panes. A fixed tab-height
        // offset would still cover the native guide while large panes cross the top band.
        if (instance.config.animationsEnabled() && System.nanoTime() - instance.tuckedAt <= 260_000_000L
                && instance.screen != null) {
            sizes = instance.presentationSizes();
            departing = instance.animatedLayout(width, height, sizes);
        }
        int inset = TuckedGuideReservation.inset(width, height, tabsBottom, departing, sizes);
        // The guide can extract before or after our overlay within a HUD frame. Reserve the
        // last drawn departing geometry too, so a later animation sample cannot undercut it.
        if (departing != null && instance.lastTuckedPreviewWidth == width && instance.lastTuckedPreviewHeight == height)
            inset = Math.max(inset, TuckedGuideReservation.inset(width, height, tabsBottom, instance.lastTuckedPreviewFrame, sizes));
        return inset;
    }

    DesktopWorkspace desktop() { return desktop; }
    boolean ownsScreen(RadialInventoryScreen candidate) { return screen == candidate; }

    /** An interrupted wheel must not commit its last highlight when the workspace returns. */
    void screenRemoved(RadialInventoryScreen candidate) {
        if (!ownsScreen(candidate)) return;
        model.cancelRadial();
        desktop.cancelInput();
        candidate.resetControllerState();
    }

    /** A drag belongs to both the desktop and the screen that captured the press. */
    void cancelInput() {
        if (screen != null) screen.clearPointer();
        desktop.cancelInput();
    }

    Map<UUID, DesktopWorkspaceWindow> windows() { return windowView; }
    RadialWorkspace<UUID> model() { return model; }
    ControlifyConfig config() { return config; }
    public static ControlifyConfig preferences() { return instance.config; }
    @Override public boolean toggleWindowWheel() { return config.toggleWindowWheel(); }
    @Override public boolean toggleRecipeWheel() { return config.toggleRecipeWheel(); }
    WorkspaceCraftFeedback craftFeedback() { return craftFeedback; }

    @Override public boolean workspaceActive() { return model != null && model.active(); }
    @Override public boolean radialActive() { return workspaceActive() && model.mode() == RadialWorkspace.Mode.RADIAL; }
    @Override public boolean tuckedAway() { return workspaceActive() && model.mode() == RadialWorkspace.Mode.TUCKED_AWAY; }
    @Override public void enterRadial() {
        if (model.beginRadial()) { cancelInput(); WorkspaceUiSounds.play(WorkspaceUiSounds.Action.OPEN); }
    }
    @Override public void radialDirection(float x, float y) {
        var previous = model.highlighted();
        boolean tuck = model.tuckHighlighted();
        model.pointStick(x, y, 0.18);
        if (!previous.equals(model.highlighted()) || tuck != model.tuckHighlighted())
            WorkspaceUiSounds.play(WorkspaceUiSounds.Action.FOCUS);
    }
    @Override public void releaseRadial() {
        UUID previous = model.selected();
        model.releaseRadial(); updateTransferPair();
        if (tuckedAway()) {
            craftFeedback.reset();
            WorkspaceUiSounds.play(WorkspaceUiSounds.Action.TUCK);
            tuckedAt = System.nanoTime();
            lastTuckedPreviewFrame = null;
            cancelInput();
            WorkspacePlatform.setScreen(null);
        } else if (!Objects.equals(previous, model.selected())) WorkspaceUiSounds.play(WorkspaceUiSounds.Action.CYCLE);
    }
    @Override public void cycleSelected(int steps) {
        if (model.cycleSelected(steps)) { cancelInput(); updateTransferPair(); WorkspaceUiSounds.play(WorkspaceUiSounds.Action.CYCLE); }
    }
    @Override public void swapFocused() {
        if (model.swapHighlighted()) { cancelInput(); updateTransferPair(); WorkspaceUiSounds.play(WorkspaceUiSounds.Action.CONFIRM); }
    }
    @Override public UUID focusedWindowId() { return model.focused(); }
    @Override public boolean sortFocused(boolean force) {
        boolean sorted = radialActive() && desktop != null && desktop.sortWindow(model.focused(), force);
        if (sorted) WorkspaceUiSounds.play(WorkspaceUiSounds.Action.SORT);
        return sorted;
    }
    @Override public void closeHighlighted() {
        model.highlighted().filter(model::closable).ifPresent(id -> {
            var window = windows.get(id);
            if (window != null && window.handle().available(DesktopWindowAction.USER_CLOSE)
                    && window.handle().close() && !window.handle().isOpen()) {
                model.remove(id); WorkspaceUiSounds.play(WorkspaceUiSounds.Action.CLOSE);
            }
        });
        syncWindows(); updateTransferPair();
    }
    @Override public void closeWorkspace() {
        boolean wasActive = workspaceActive();
        desktop.closeClosableWindows(); model.closeAll(); syncWindows();
        releasePresentation();
        if (screen != null) screen.resetControllerState();
        WorkspacePlatform.setScreen(null);
        if (wasActive) WorkspaceUiSounds.play(WorkspaceUiSounds.Action.CLOSE);
    }
    @Override public void restoreWorkspace() {
        if (model != null && model.restore()) {
            cancelInput(); show();
            WorkspaceUiSounds.play(WorkspaceUiSounds.Action.RESTORE);
        }
        else DesktopClientApi.openPlayerWorkspace();
    }
    @Override public void cancelControllerInput() {
        model.cancelRadial();
        // The search overlay owns its synthetic key releases and reconciles its opening device.
        if (screen != null && WorkspacePlatform.screen() == screen) {
            cancelInput();
            screen.resetControllerState();
        }
    }
}
