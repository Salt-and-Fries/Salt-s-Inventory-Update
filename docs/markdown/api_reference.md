# Public API signature reference — 0.1.7 / API 7

This inventory lists public consumer declarations from the shared API and the 26.3 native API. Signatures are reference notation, not standalone implementations. Record components supply their corresponding accessors and canonical constructor; enum values are listed. Bodies and private implementation members are omitted. The [API guide](desktop_window_api.md) specifies defaults, lifecycle, geometry, threading and ownership; the [transfer reference](recipe_transfer_api.md) specifies transfer validation and bounds.

The shared contracts apply to every supported target. Native declarations use 26.3 names/imports here. On 1.20.1/1.21.1, `Identifier` is `ResourceLocation` and input events use Salt’s legacy event package; 1.20.1 lacks typed payload codecs. Its [DesktopClientApi](../../versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopClientApi.java) additionally supplies `boolean sendNativePayload(Class<? extends AbstractContainerMenu> owner, ResourceLocation channel, Supplier<byte[]> encoder)` for legacy transports. It claims matching native input and its authenticated local dialogs. A true result prevents native replay even if the action could not be queued. Use `currentNativeMenu()` to scope legacy reads during a hosted native callback or authenticated dialog. The lookup returns null outside that context. `nativeGraphics()` is `GuiGraphics` through 1.21.11 and `GuiGraphicsExtractor` on 26.x. Slot action types are `ClickType` through 1.21.11 and `ContainerInput` on 26.x. Compile the examples on the matching target to resolve native binary differences.

Regenerate with `python tools/generate-api-reference.py`; verify without writing with `python tools/generate-api-reference.py --check`.

## DesktopChromeMetrics

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopChromeMetrics.java).

[Standard control placement and compression](desktop_window_api.md#matching-the-controls-on-salts-vanilla-windows) specifies ordering, full-title fit thresholds, the expanded-or-More/Close policy, trailing gap/right inset, title minimum and the supported mod-owned control subset.

```java
public record DesktopChromeMetrics(int titleBarHeight, int titleLeftPadding, int titleTextY, int controlWidth, int controlHeight, int controlGap, int controlRightInset, int controlTopInset, int resizeGripSize) {
    public static final DesktopChromeMetrics SALT = new DesktopChromeMetrics(16, 6, 5, 11, 11, 3, 2, 4, 9);
    public DesktopChromeMetrics(int titleBarHeight, int titleLeftPadding, int titleTextY, int controlWidth, int controlHeight, int controlGap, int controlRightInset, int controlTopInset, int resizeGripSize);
    public int controlsWidth(int count);
    public DesktopInsets contentInsets(int padding);
}
```

## DesktopControlState

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopControlState.java).

```java
public record DesktopControlState(DesktopWindowControl control, DesktopWindowBounds bounds, boolean hovered, boolean pressed, boolean enabled, boolean selected, boolean keyboardFocused) {
    public DesktopControlState(DesktopWindowControl control, DesktopWindowBounds bounds, boolean hovered, boolean pressed, boolean enabled, boolean selected);
}
```

## DesktopGestureEvent

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopGestureEvent.java).

```java
import java.util.Objects;
public record DesktopGestureEvent(long id, Outcome outcome, String reason) {
    public enum Outcome {
        STARTED, UPDATED, COMPLETED, CANCELLED
    }
    public DesktopGestureEvent(long id, Outcome outcome, String reason);
}
```

## DesktopGesturePhase

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopGesturePhase.java).

```java
public enum DesktopGesturePhase {
    NONE, PENDING, DISTRIBUTING
}
```

## DesktopHitRole

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopHitRole.java).

```java
public enum DesktopHitRole {
    NONE(0, 0, 0), MOVE(10, 0, 0), RESIZE_NORTH(20, 0, -1), RESIZE_SOUTH(20, 0, 1), RESIZE_WEST(20, -1, 0), RESIZE_EAST(20, 1, 0), RESIZE_NORTH_WEST(20, -1, -1), RESIZE_NORTH_EAST(20, 1, -1), RESIZE_SOUTH_WEST(20, -1, 1), RESIZE_SOUTH_EAST(20, 1, 1), CONTENT(5, 0, 0), SLOT(60, 0, 0), CONTROL(70, 0, 0), POPUP(80, 0, 0);
    public int priority();
    public boolean resizing();
    public int resizeX();
    public int resizeY();
}
```

## DesktopHudApi

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopHudApi.java).

```java
import com.salts_inventory_update.api.integration.DesktopDiagnostics;
import com.salts_inventory_update.api.integration.DesktopSubscription;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
public final class DesktopHudApi {
    public static synchronized DesktopSubscription register(String owner, int priority, DesktopHudLayoutProvider provider);
    public static DesktopHudLayout resolve(DesktopHudContext context, DesktopHudLayout base);
}
```

## DesktopHudContext

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopHudContext.java).

```java
public record DesktopHudContext(int viewportWidth, int viewportHeight, double guiScale) {
    public DesktopHudContext(int viewportWidth, int viewportHeight, double guiScale);
}
```

## DesktopHudLayout

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopHudLayout.java).

```java
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;
public record DesktopHudLayout(List<DesktopHudSlot> slots) {
    public DesktopHudLayout(List<DesktopHudSlot> slots);
    public static DesktopHudLayout standard(int width, int height, int offhandGap);
    public DesktopHudLayout mapSlots(UnaryOperator<DesktopHudSlot> mapper);
    public DesktopHudLayout transformed(DesktopTransform transform);
    public DesktopHudLayout translated(double x, double y);
}
```

## DesktopHudLayoutProvider

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopHudLayoutProvider.java).

```java
public interface DesktopHudLayoutProvider {
    DesktopHudLayout adapt(DesktopHudContext context, DesktopHudLayout layout);
}
```

## DesktopHudSlot

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopHudSlot.java).

```java
import java.util.Objects;
public record DesktopHudSlot(Kind kind, int index, DesktopTransform transform, boolean visible, boolean interactive) {
    public enum Kind {
        HOTBAR, OFFHAND, PLAYER_INVENTORY
    }
    public DesktopHudSlot(Kind kind, int index, DesktopTransform transform, boolean visible, boolean interactive);
    public boolean contains(double screenX, double screenY);
    public DesktopHudSlot withTransform(DesktopTransform next);
    public DesktopHudSlot withVisibility(boolean next);
    public DesktopHudSlot withInteraction(boolean next);
    public DesktopHudSlot transformed(DesktopTransform outer);
}
```

## DesktopInsets

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopInsets.java).

```java
public record DesktopInsets(int left, int top, int right, int bottom) {
    public static final DesktopInsets ZERO = new DesktopInsets(0, 0, 0, 0);
    public static final DesktopInsets SALT = new DesktopInsets(8, 24, 8, 8);
    public DesktopInsets(int left, int top, int right, int bottom);
    public int horizontal();
    public int vertical();
    public DesktopWindowSize surfaceSize(int contentWidth, int contentHeight);
    public int contentWidth(int surfaceWidth);
    public int contentHeight(int surfaceHeight);
}
```

## DesktopPopup

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopPopup.java).

```java
import java.util.List;
import java.util.Objects;
public record DesktopPopup(String id, List<DesktopWindowRegion> regions, boolean modal, boolean dismissOnOutside, boolean dismissOnEscape, boolean dismissOnFocusLoss) {
    public enum Dismissal {
        OUTSIDE_PRESS, ESCAPE, FOCUS_LOST
    }
    public DesktopPopup(String id, List<DesktopWindowRegion> regions, boolean modal, boolean dismissOnOutside, boolean dismissOnEscape, boolean dismissOnFocusLoss);
    public boolean contains(int ownerX, int ownerY, double mouseX, double mouseY);
}
```

## DesktopSurfaceControl

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopSurfaceControl.java).

[Standard control placement and compression](desktop_window_api.md#matching-the-controls-on-salts-vanilla-windows) specifies ordering, full-title fit thresholds, the expanded-or-More/Close policy, trailing gap/right inset, title minimum and the supported mod-owned control subset.

```java
import java.util.Objects;
public record DesktopSurfaceControl(DesktopWindowControl control, DesktopWindowBounds bounds) {
    public DesktopSurfaceControl(DesktopWindowControl control, DesktopWindowBounds bounds);
}
```

## DesktopSurfaceMode

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopSurfaceMode.java).

```java
public enum DesktopSurfaceMode {
    SALT, MOD_OWNED
}
```

## DesktopTransform

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopTransform.java).

```java
public record DesktopTransform(double x, double y, double scale) {
    public DesktopTransform(double x, double y, double scale);
    public double screenX(double localX);
    public double screenY(double localY);
    public double localX(double screenX);
    public double localY(double screenY);
    public int pixelX(double localX);
    public int pixelY(double localY);
}
```

## DesktopViewportPolicy

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopViewportPolicy.java).

```java
public enum DesktopViewportPolicy {
    CLAMP, PRESERVE, ADAPT
}
```

## DesktopWindowAction

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowAction.java).

```java
public enum DesktopWindowAction {
    FOCUS, USER_CLOSE, PIN, UNPIN, MOVE, RESIZE, LOCK, UNLOCK, MANAGEMENT_MENU
}
```

## DesktopWindowBounds

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowBounds.java).

```java
public record DesktopWindowBounds(int x, int y, int width, int height) {
    public DesktopWindowBounds(int x, int y, int width, int height);
    public DesktopWindowBounds resizeGesture(DesktopHitRole role, int deltaX, int deltaY, int minWidth, int minHeight, int maxWidth, int maxHeight);
}
```

## DesktopWindowControl

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowControl.java).

```java
public enum DesktopWindowControl {
    FOCUS, CLOSE, ELLIPSIS, LINK, LOCK, PIN, SORT_WINDOWS, RESIZE_GRIP, SORT_INVENTORY
}
```

## DesktopWindowEnvironment

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowEnvironment.java).

```java
public record DesktopWindowEnvironment(int viewportWidth, int viewportHeight, double guiScale, long resourceRevision) {
    public DesktopWindowEnvironment(int viewportWidth, int viewportHeight, double guiScale, long resourceRevision);
}
```

## DesktopWindowHandle

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowHandle.java).

```java
import java.util.UUID;
public interface DesktopWindowHandle {
    UUID instanceId();
    boolean isOpen();
    default int playerSlotAt(double x, double y);
    default boolean showsPointedBlockRegion(String regionId);
    boolean focus();
    boolean close();
    DesktopWindowState state();
    boolean available(DesktopWindowAction action);
    boolean request(DesktopWindowAction action);
    boolean moveTo(int x, int y);
    boolean resizeTo(int width, int height);
    boolean cancelInput();
    boolean schedule(Runnable action);
}
```

## DesktopWindowOptions

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowOptions.java).

```java
public record DesktopWindowOptions(boolean movable, boolean pinnable, boolean closable, boolean lockable, boolean managementMenu) {
    public static final DesktopWindowOptions DEFAULT = new DesktopWindowOptions(true, true, true, true, true);
    public static final DesktopWindowOptions DRAG_ONLY = new DesktopWindowOptions(true, false, false, false, false);
    public DesktopWindowOptions(boolean movable, boolean pinnable, boolean closable);
}
```

## DesktopWindowRegion

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowRegion.java).

```java
import java.util.Objects;
public record DesktopWindowRegion(int x, int y, int width, int height, boolean visual, boolean interactive, boolean constrainsWindow, DesktopHitRole role) {
    public DesktopWindowRegion(int x, int y, int width, int height, boolean visual, boolean interactive, boolean constrainsWindow, DesktopHitRole role);
    public static DesktopWindowRegion visual(int x, int y, int width, int height);
    public static DesktopWindowRegion interactive(int x, int y, int width, int height);
    public static DesktopWindowRegion visualAndInteractive(int x, int y, int width, int height);
    public static DesktopWindowRegion transientVisualAndInteractive(int x, int y, int width, int height);
    public DesktopWindowRegion withRole(DesktopHitRole hitRole);
    public DesktopWindowRegion transientRegion();
    public boolean contains(int windowX, int windowY, double mouseX, double mouseY);
}
```

## DesktopWindowSize

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowSize.java).

```java
public record DesktopWindowSize(int width, int height) {
    public DesktopWindowSize(int width, int height);
    public static DesktopWindowSize of(int width, int height);
}
```

## DesktopWindowState

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowState.java).

```java
import java.util.UUID;
public record DesktopWindowState(UUID instanceId, boolean open, int x, int y, int width, int height, boolean pinned, boolean locked, boolean keyboardFocused, boolean inventoryFocused, boolean visible) {
}
```

## DesktopWindowSurface

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowSurface.java).

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
public record DesktopWindowSurface(DesktopSurfaceMode mode, DesktopInsets insets, boolean bodyInteractive, List<DesktopWindowRegion> regions, DesktopViewportPolicy viewportPolicy) {
    public static final DesktopWindowSurface SALT = new DesktopWindowSurface(DesktopSurfaceMode.SALT, DesktopInsets.SALT, true, List.of(), DesktopViewportPolicy.CLAMP);
    public DesktopWindowSurface(DesktopSurfaceMode mode, DesktopInsets insets, boolean bodyInteractive, List<DesktopWindowRegion> regions, DesktopViewportPolicy viewportPolicy);
    public static DesktopWindowSurface modOwned(List<DesktopWindowRegion> regions);
    public DesktopWindowSurface withRegions(List<DesktopWindowRegion> additional);
    public DesktopHitRole hitRole(int windowX, int windowY, int width, int height, double mouseX, double mouseY);
    public boolean occludes(int windowX, int windowY, int width, int height, double mouseX, double mouseY);
}
```

## DesktopWindowTasks

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowTasks.java).

```java
import com.salts_inventory_update.api.integration.DesktopSubscription;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
public final class DesktopWindowTasks implements AutoCloseable {
    public DesktopWindowTasks(DesktopWindowHandle owner);
    public <T> DesktopSubscription watch(CompletionStage<T> source, Consumer<T> success, Consumer<Throwable> failure);
    public <T> DesktopSubscription submit(Executor executor, Function<BooleanSupplier, T> work, Consumer<T> success, Consumer<Throwable> failure);
    public boolean isClosed();
    @Override public void close();
}
```

## DesktopWorkspaceWindow

`com.salts_inventory_update.api.client.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWorkspaceWindow.java).

```java
public record DesktopWorkspaceWindow(DesktopWindowHandle handle, Kind kind, String title, boolean closable) {
    public enum Kind {
        PLAYER_INVENTORY, CHARACTER, STORAGE, CRAFTING, OTHER
    }
}
```

## DesktopScrollState

`com.salts_inventory_update.api.client.desktop.widget`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/widget/DesktopScrollState.java).

```java
public final class DesktopScrollState {
    public void layout(int rows, int rowHeight, int viewportHeight);
    public double offset();
    public double maxOffset();
    public void offset(double pixels);
    public boolean scroll(double pixels);
    public VisibleRows visibleRows(int overscan);
    public double rowY(int row);
    public int rowAt(double localY);
    public record VisibleRows(int first, int endExclusive) {
    }
}
```

## DesktopInventoryIdentity

`com.salts_inventory_update.api.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/desktop/DesktopInventoryIdentity.java).

```java
import java.util.Objects;
import java.util.UUID;
public final class DesktopInventoryIdentity {
    public static DesktopInventoryIdentity reference(Object inventory);
    public static DesktopInventoryIdentity persistent(String namespace, UUID sourceId);
    @Override public boolean equals(Object other);
    @Override public int hashCode();
}
```

## DesktopPayloadLimits

`com.salts_inventory_update.api.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/desktop/DesktopPayloadLimits.java).

```java
public final class DesktopPayloadLimits {
    public static final int MAX_CUSTOM_DATA_BYTES = com.salts_inventory_update.protocol.DesktopProtocol.MAX_CUSTOM_DATA_BYTES;
}
```

## DesktopDiagnostics

`com.salts_inventory_update.api.integration`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/integration/DesktopDiagnostics.java).

```java
import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
public final class DesktopDiagnostics {
    public enum Level {
        INFO, WARNING, ERROR
    }
    public record Event(Level level, String owner, String operation, String message, Throwable cause) {
    }
    public static void report(Level level, String owner, String operation, String message, Throwable cause);
    public static List<Event> snapshot();
    public static DesktopSubscription listen(Consumer<Event> listener);
}
```

## DesktopIntegration

`com.salts_inventory_update.api.integration`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/integration/DesktopIntegration.java).

```java
public interface DesktopIntegration {
    void register(DesktopIntegrationContext context);
}
```

## DesktopIntegrationContext

`com.salts_inventory_update.api.integration`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/integration/DesktopIntegrationContext.java).

```java
import java.util.Objects;
import java.util.function.Predicate;
public record DesktopIntegrationContext(String modId, Phase phase, Predicate<String> loadedMods) {
    public static final int API_VERSION = 7;
    public static final String DESCRIPTOR_PATH = "META-INF/salts_inventory_update.integration.properties";
    public DesktopIntegrationContext(String modId, Phase phase, Predicate<String> loadedMods);
    public boolean isModLoaded(String id);
    public enum Phase {
        COMMON, CLIENT
    }
}
```

## DesktopSubscription

`com.salts_inventory_update.api.integration`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/integration/DesktopSubscription.java).

```java
public interface DesktopSubscription extends AutoCloseable {
    @Override void close();
}
```

## DesktopCompanionLease

`com.salts_inventory_update.api.server.desktop`. Shared; no native Minecraft types. [Source](../../versions/common/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopCompanionLease.java).

```java
public interface DesktopCompanionLease extends AutoCloseable {
    int sessionId();
    boolean isOpen();
    @Override void close();
}
```

## DesktopBuiltinAttachment

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopBuiltinAttachment.java).

```java
import org.jspecify.annotations.Nullable;
import java.util.List;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.client.input.MouseButtonEvent;
public interface DesktopBuiltinAttachment {
    default boolean manualCreativeSearchFocus();
    default boolean clearCreativeSearchOnRightClick();
    default @Nullable Set<Item> creativeCategoryFilter( net.minecraft.world.item.CreativeModeTab tab);
    default @Nullable Runnable beginCreativeCatalog();
    default boolean inventoryKeyPressed(DesktopInputContext<AbstractContainerMenu, Void> c, int slotId, net.minecraft.client.input.KeyEvent event);
    default boolean inventoryOutsidePressed(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent event);
    default boolean inventoryMousePressed(DesktopInputContext<AbstractContainerMenu, Void> c, int slotId, MouseButtonEvent event);
    default boolean inventoryMouseDragged(DesktopInputContext<AbstractContainerMenu, Void> c, int slotId, MouseButtonEvent event);
    default boolean isolatesContent();
    default java.util.Optional<DesktopWindowSize> windowSize();
    default boolean mouseReleased(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent event);
    default boolean mouseDragged(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent event, double dx, double dy);
    default boolean mouseScrolled(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, double dx, double dy);
    default boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> c, net.minecraft.client.input.KeyEvent event);
    default boolean keyReleased(DesktopInputContext<AbstractContainerMenu, Void> c, net.minecraft.client.input.KeyEvent event);
    default boolean charTyped(DesktopInputContext<AbstractContainerMenu, Void> c, net.minecraft.client.input.CharacterEvent event);
    default boolean wantsTextInput(DesktopWindowContext<AbstractContainerMenu, Void> c);
    default void cancelPointer(DesktopWindowContext<AbstractContainerMenu, Void> c);
    default void keyboardFocusChanged(DesktopWindowContext<AbstractContainerMenu, Void> c, boolean focused);
    default boolean replacesContent(DesktopWindowContext<AbstractContainerMenu, Void> context);
    default void renderContent(DesktopRenderContext<AbstractContainerMenu, Void> context);
    default boolean requestsBuiltinSlot(int menuSlotId);
    default java.util.Optional<DesktopWindowBounds> builtinSlotBounds(DesktopWindowContext<AbstractContainerMenu, Void> context, int menuSlotId);
    default java.util.Optional<DesktopWindowBounds> recipeBookButtonBounds(DesktopWindowContext<AbstractContainerMenu, Void> context);
    default @Nullable DesktopSessionSlotHit embeddedSlotAt(DesktopSlotContext<AbstractContainerMenu, Void> context, double x, double y);
    default @Nullable DesktopSlotHit slotAt(DesktopSlotContext<AbstractContainerMenu, Void> context, double x, double y);
    default boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> context, double x, double y);
    default void opened(DesktopWindowContext<AbstractContainerMenu, Void> context);
    default void suspended(DesktopWindowContext<AbstractContainerMenu, Void> context);
    default void closed(DesktopWindowContext<AbstractContainerMenu, Void> context);
    default void tick(DesktopWindowContext<AbstractContainerMenu, Void> context);
    default void render(DesktopRenderContext<AbstractContainerMenu, Void> context);
    default boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> context, MouseButtonEvent event, boolean doubleClick);
    default boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> context, int mouseX, int mouseY);
    default List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> context);
}
```

## DesktopInputContext

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopInputContext.java).

```java
import net.minecraft.resources.Identifier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.ContainerInput;
public interface DesktopInputContext<T, S> extends DesktopWindowContext<T, S> {
    boolean shiftDown();
    boolean ctrlDown();
    boolean altDown();
    boolean mouseButtonDown(int button);
    boolean sendMenuButton(int buttonId);
    boolean sendRename(String name);
    boolean clickSlot(int menuSlotId, int button, ContainerInput input);
    boolean quickMoveSlot(int menuSlotId);
    enum TransferTarget {
        STORAGE, INVENTORY, HOTBAR
    }
    default boolean sendTransferPayload(int menuSlotId, Identifier channel, java.util.function.Function<TransferTarget, byte[]> payload);
    boolean toggleRecipeBook();
    boolean setRecipeBookSearch(String search);
    default boolean sendCraftingPayload(Identifier channel, byte[] data, java.util.function.Predicate<net.minecraft.world.inventory.AbstractContainerMenu> accepts);
    boolean sendPayload(Identifier channel, byte[] data);
    <P> boolean sendPayload(Identifier channel, P payload, StreamCodec<? super RegistryFriendlyByteBuf, P> codec);
}
```

## DesktopMouseButtons

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopMouseButtons.java).

```java
import com.mojang.blaze3d.platform.InputConstants;
public final class DesktopMouseButtons {
    public static int menuButton(int mouseButton);
}
```

## DesktopNativeRenderContext

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeRenderContext.java).

```java
import net.minecraft.client.gui.GuiGraphicsExtractor;
public interface DesktopNativeRenderContext {
    GuiGraphicsExtractor rawGraphics();
}
```

## DesktopRenderContext

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopRenderContext.java).

```java
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
public interface DesktopRenderContext<T, S> extends DesktopWindowContext<T, S>, DesktopNativeRenderContext {
    net.minecraft.client.gui.GuiGraphicsExtractor nativeGraphics();
    default void withClip(int x, int y, int width, int height, Runnable draw);
    default void withTransform(float x, float y, float scale, Runnable draw);
    int mouseX();
    int mouseY();
    void fill(int x1, int y1, int x2, int y2, int color);
    void text(String text, int x, int y, int color, boolean shadow);
    void scaledText(String text, int x, int y, int color, boolean shadow, float scale);
    void text(Component text, int x, int y, int color, boolean shadow);
    void sprite(Identifier sprite, int x, int y, int width, int height);
    void sprite(Identifier sprite, int sourceWidth, int sourceHeight, int sourceX, int sourceY, int x, int y, int width, int height);
    void texture(Identifier texture, int x, int y, int sourceX, int sourceY, int width, int height, int sourceWidth, int sourceHeight, int textureWidth, int textureHeight);
    void windowNineSlice(Identifier texture, int x, int y, int width, int height);
    void onePixelNineSlice(Identifier texture, int x, int y, int width, int height);
    void item(ItemStack stack, int x, int y);
    void item(ItemStack stack, int x, int y, int seed);
    void virtualItem(ItemStack stack, long count, int x, int y);
    void slot(int menuSlotId, int x, int y);
    void slot(Slot slot, int x, int y);
    void texturelessSlot(int menuSlotId, int x, int y);
    void slotBackground(int x, int y);
    void slotHighlight(int x, int y);
    void entityPreview(LivingEntity entity, int x0, int y0, int x1, int y1, int scale, float mouseScale);
    void tooltip(ItemStack stack, int mouseX, int mouseY);
    void tooltip(Component text, int mouseX, int mouseY);
    void tooltip(List<Component> lines, int mouseX, int mouseY);
}
```

## DesktopScreenInterceptors

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopScreenInterceptors.java).

```java
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
public final class DesktopScreenInterceptors {
    public static synchronized void register(String owner, BiPredicate<Minecraft, Screen> handler);
    public static synchronized void registerNativeNavigation(String owner, BiPredicate<Screen, Screen> related);
    public static boolean continuesNativeView(Screen root, Screen incoming);
    public static boolean dispatch(Minecraft minecraft, @Nullable Screen incoming);
}
```

## DesktopWorkspace

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWorkspace.java).

```java
import java.util.List;
import java.util.UUID;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
public interface DesktopWorkspace {
    List<DesktopWorkspaceWindow> windows();
    DesktopWindowHandle ensureWindow(DesktopWorkspaceWindow.Kind kind);
    void restoreWindow(UUID id);
    void initialize(int width, int height);
    void tick();
    void renderWindow(UUID id, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick);
    void renderWindowFrame(GuiGraphicsExtractor graphics, DesktopWindowBounds bounds, Component title);
    ItemStack previewIcon(UUID id);
    void renderCarried(GuiGraphicsExtractor graphics, int mouseX, int mouseY);
    void renderRecipeShelves(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int availableHeight);
    boolean recipeShelfAt(double x, double y);
    List<DesktopControllerTarget> recipeShelfTargets();
    boolean recipeShelfPointer(PointerAction action, double x, double y, int button, double dx, double dy);
    boolean editingRecipeSearch();
    boolean containsPointer(UUID id, double x, double y);
    boolean dismissOutsidePointer(UUID id, double x, double y);
    boolean pointer(UUID id, PointerAction action, double x, double y, int button, double deltaX, double deltaY);
    boolean keyPressed(int key, int scanCode, int modifiers);
    boolean keyReleased(int key, int scanCode, int modifiers);
    boolean charTyped(char character, int modifiers);
    boolean charTyped(int codepoint, int modifiers);
    boolean textInputActive(UUID id);
    List<DesktopWindowBounds> textInputBounds(UUID id);
    net.minecraft.world.inventory.Slot hoveredSlot(UUID id, double x, double y);
    List<DesktopSlotHit> visibleSlots(UUID id);
    List<DesktopWindowBounds> visibleControls(UUID id);
    List<DesktopControllerTarget> controllerTargets(UUID id);
    boolean scrollController(UUID id, double x, double y, int direction, boolean edgeOnly);
    boolean controllerScrollAvailable(UUID id, double x, double y);
    boolean creativeHotbarAt(UUID id, double x, double y, boolean stack);
    boolean creativeCatalogAt(UUID id, double x, double y);
    boolean creativeHotbarDeleteAt(UUID id, double x, double y);
    DesktopWindowBounds presentationBounds(UUID id);
    void clickAt(UUID id, double x, double y, int button, net.minecraft.world.inventory.ContainerInput type);
    void dropCarried(int button);
    ItemStack carriedStack();
    default java.util.Optional<DesktopInspection> inspectionAt(double x, double y);
    void cancelInput();
    void transferPair(UUID first, UUID second);
    boolean sortWindow(UUID source, boolean force);
    boolean canSortWindow(UUID source);
    DesktopContextualMenu contextualMenu(UUID id);
    boolean craftToWindow(UUID source, UUID destination, net.minecraft.world.item.crafting.display.RecipeDisplayId recipe);
    boolean craftStackToWindow(UUID source, UUID destination, net.minecraft.world.item.crafting.display.RecipeDisplayId recipe);
    boolean prepareCookingRecipe(UUID source, net.minecraft.world.item.crafting.display.RecipeDisplayId recipe);
    boolean beginRecipeHover(UUID source);
    boolean updateRecipeHover(UUID source, net.minecraft.world.item.crafting.display.RecipeDisplayId recipe);
    void endRecipeHover(UUID source);
    List<DesktopRecipeGhost> recipeHoverGhosts(UUID source);
    boolean recipeHoverRejected(UUID source);
    void setContextualRecipePresentation(boolean enabled);
    void setCharacterEffectsPresentation(boolean enabled);
    DesktopContextualBookHint contextualBookHint(UUID id);
    boolean selectContextualTab(UUID id, net.minecraft.resources.Identifier tab);
    void protectWindow(UUID id);
    void forceInventoryHud(boolean enabled);
    void closeClosableWindows();
    boolean isValid();
    boolean isNativeScreenActive();
    enum PointerAction {
        PRESS, RELEASE, MOVE, DRAG, SCROLL
    }
}
```

## DesktopWidgetHost

`com.salts_inventory_update.api.client.desktop.widget`. Native 26.3; available with the version-specific types described above. [Source](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/client/desktop/widget/DesktopWidgetHost.java).

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
public final class DesktopWidgetHost {
    public DesktopWidgetHost add(String id, AbstractWidget widget, Component label);
    public DesktopWidgetHost add(String id, AbstractWidget widget, Component label, Runnable cancellation);
    public boolean focusNext(boolean forward);
    public void clearFocus();
    public void hoverActive(boolean active);
    public @Nullable String focusedId();
    public void render(DesktopRenderContext<?, ?> context);
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick);
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy);
    public boolean mouseReleased(MouseButtonEvent event);
    public void cancelPointer();
    public boolean keyPressed(KeyEvent event);
    public boolean keyReleased(KeyEvent event);
    public boolean charTyped(CharacterEvent event);
    public void narrate(NarrationElementOutput output);
}
```

## DesktopWidgets

`com.salts_inventory_update.api.client.desktop.widget`. Native 26.3; available with the version-specific types described above. [Source](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/client/desktop/widget/DesktopWidgets.java).

```java
import java.util.List;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
public final class DesktopWidgets {
    public static final int SLOT_SIZE = 18;
    public static final int SEARCH_BAR_HEIGHT = 12;
    public static final int SCROLLBAR_BACKGROUND_WIDTH = 14;
    public static final int SCROLLBAR_THUMB_WIDTH = 12;
    public static final int SCROLLBAR_THUMB_HEIGHT = 15;
    public static final Identifier SEARCH_BAR_TEXTURE = Identifier.fromNamespaceAndPath("salts_inventory_update", "textures/gui/search_bar.png");
    public static final Identifier SCROLLBAR_BACKGROUND_TEXTURE = Identifier.fromNamespaceAndPath("salts_inventory_update", "textures/gui/scroll_bar_behind.png");
    public static final Identifier SCROLLER_SPRITE = Identifier.parse("container/creative_inventory/scroller");
    public static final Identifier SCROLLER_DISABLED_SPRITE = Identifier.parse("container/creative_inventory/scroller_disabled");
    public static void renderTextBox(DesktopRenderContext<?, ?> context, DesktopTextBoxState state, int x, int y, int width);
    public static void renderTextBox(DesktopRenderContext<?, ?> context, String text, boolean focused, int x, int y, int width);
    public static boolean clickTextBox(DesktopTextBoxState state, MouseButtonEvent event, int x, int y, int width);
    public static boolean keyPressedTextBox(DesktopTextBoxState state, KeyEvent event);
    public static boolean keyPressedTextBox(DesktopTextBoxState state, KeyEvent event, int maxLength);
    public static TextEditResult editTextBoxKey(DesktopTextBoxState state, KeyEvent event);
    public static TextEditResult editTextBoxKey(DesktopTextBoxState state, KeyEvent event, int maxLength);
    public static boolean charTypedTextBox(DesktopTextBoxState state, CharacterEvent event);
    public static boolean charTypedTextBox(DesktopTextBoxState state, CharacterEvent event, int maxLength);
    public static TextEditResult editTextBoxChar(DesktopTextBoxState state, CharacterEvent event);
    public static TextEditResult editTextBoxChar(DesktopTextBoxState state, CharacterEvent event, int maxLength);
    public static void renderIconButton(DesktopRenderContext<?, ?> context, Identifier icon, int x, int y, int size, boolean active, boolean hovered);
    public static void renderTextButton(DesktopRenderContext<?, ?> context, Component text, int x, int y, int width, int height, boolean active, boolean hovered);
    public static void renderScrollbar(DesktopRenderContext<?, ?> context, int x, int y, int height, int scroll, int maxScroll);
    public static void renderScrollbarBackground(DesktopRenderContext<?, ?> context, int x, int y, int height);
    public static int scrollByWheel(int scroll, int maxScroll, double scrollY);
    public static void renderDropdown(DesktopRenderContext<?, ?> context, int x, int y, int width, List<Component> labels, List<Component> states, int hoveredIndex);
    public static void renderVirtualItemGrid( DesktopRenderContext<?, ?> context, List<DesktopVirtualItem> items, int firstIndex, int x, int y, int columns, int rows );
    public static int virtualItemIndexAt(double mouseX, double mouseY, int x, int y, int columns, int rows, int firstIndex, int itemCount);
    public static boolean contains(double mouseX, double mouseY, int x, int y, int width, int height);
    public static int rowsForCount(int count, int columns);
    public static int clamp(int value, int min, int max);
    public static boolean wantsTextInput(DesktopTextBoxState state);
    public static void unfocus(DesktopTextBoxState state);
    public record TextEditResult(boolean consumed, boolean changed) {
    }
}
```

## RecipeBrowserAccess

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserAccess.java).

`beginIngredientCatalog` runs once before a nonempty ingredient grid is drawn.
Providers that need a temporary render state return its cleanup callback.
The desktop invokes it in `finally` before drawing the scrollbar or any
other panel. Tab icons, recipes, carried ingredients and inventory slots
stay outside this scope. The default returns null.

```java
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
public interface RecipeBrowserAccess {
    RecipeBrowserSource source();
    RecipeShelf openShelf();
    enum Edge {
        LEFT, RIGHT, TOP, BOTTOM
    }
    record Shelves(Edge index, Edge favorites, Edge recent) {
        public Shelves(Edge index, Edge favorites, Edge recent);
    }
    default Shelves shelves();
    default boolean centerCategoryTabs();
    default Component searchHint();
    default String pageLabel(int current, int total);
    enum Control {
        PREVIOUS, NEXT, BOOKMARK, TRANSFER, TRANSFER_DISABLED, FAVORITES, HISTORY
    }
    default boolean renderControl(GuiGraphicsExtractor graphics, Control control, int x, int y, int size, boolean hovered, boolean selected);
    boolean isAvailable();
    default boolean isNativeTextInputActive();
    String filterText();
    default @Nullable RecipeBrowserSearchOverlay openSearchOverlay();
    void setFilterText(String text);
    List<RecipeBrowserTab> tabs();
    List<RecipeBrowserEntry> filteredEntries(RecipeBrowserTab tab);
    default @Nullable Runnable beginIngredientCatalog();
    void renderTabIcon(GuiGraphicsExtractor graphics, RecipeBrowserTab tab, int x, int y);
    void render(GuiGraphicsExtractor graphics, RecipeBrowserEntry entry, int x, int y);
    List<Component> tooltip(RecipeBrowserEntry entry);
    RecipeBrowserEntry entryForItemStack(ItemStack stack);
    boolean matchesRecipeKey(int key);
    boolean matchesUsesKey(int key);
    void addLookupHistory(RecipeBrowserEntry entry);
    List<RecipeBrowserCategory> recipeCategories(RecipeBrowserEntry entry, RecipeBrowserMode mode);
    List<RecipeBrowserRecipe> recipes(RecipeBrowserEntry entry, RecipeBrowserMode mode, RecipeBrowserCategory category);
    default boolean matchesFavoriteKey(int key, int scanCode);
    default boolean toggleFavorite(RecipeBrowserEntry entry);
    default boolean supportsRecipeSorting();
    default boolean supportsTransfer(RecipeBrowserRecipe recipe);
    List<RecipeBrowserEntry> craftingStations(RecipeBrowserCategory category);
    void renderRecipeCategoryIcon(GuiGraphicsExtractor graphics, RecipeBrowserCategory category, int x, int y);
    void renderRecipe(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY);
    default @Nullable RecipeIngredientOptions<GuiGraphicsExtractor> pinRecipeOptions(RecipeBrowserRecipe recipe, int x, int y);
    void renderRecipeOverlays(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY);
    void renderRecipeSlotHighlights(GuiGraphicsExtractor graphics, RecipeBrowserRecipe recipe, int x, int y, List<Integer> inputIndexes, int color);
    @FunctionalInterface interface TransferOverlay {
        void render(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY);
    }
    interface RecipeButton {
        boolean update();
        boolean active();
        boolean pressed();
        void render(GuiGraphicsExtractor graphics, int x, int y, int size, int mouseX, int mouseY, float tickProgress);
        List<Component> tooltip();
        default int slot(int index);
        default boolean drawsFrame();
        default boolean renderTooltip(GuiGraphicsExtractor graphics, int x, int y);
        boolean press(MouseButtonEvent event, boolean simulate);
    }
    void tickRecipe(RecipeBrowserRecipe recipe);
    default boolean canBookmarkRecipe(RecipeBrowserRecipe recipe);
    default boolean isRecipeBookmarked(RecipeBrowserRecipe recipe);
    default void toggleRecipeBookmark(RecipeBrowserRecipe recipe);
    default @Nullable RecipeBrowserView expandedViewAt(RecipeBrowserRecipe recipe, int x, int y, double mouseX, double mouseY);
    default boolean isRecipeSortStageEnabled(RecipeBrowserSortStage stage);
    default void toggleRecipeSortStage(RecipeBrowserSortStage stage);
    RecipeBrowserTransferPlan recipeTransferPlan(RecipeBrowserRecipe recipe, AbstractContainerMenu menu);
    RecipeBrowserEntry recipeIngredientAt(RecipeBrowserRecipe recipe, int x, int y, int mouseX, int mouseY);
    default List<com.salts_inventory_update.api.client.desktop.DesktopWindowBounds> recipeIngredientBounds(RecipeBrowserRecipe recipe,int x,int y);
    boolean handleRecipeMouseScrolled(RecipeBrowserRecipe recipe, int x, int y, double mouseX, double mouseY, double scrollX, double scrollY);
    boolean handleRecipeMouseClicked(RecipeBrowserRecipe recipe, int x, int y, MouseButtonEvent event, boolean doubleClick);
    boolean handleRecipeMouseReleased(RecipeBrowserRecipe recipe, int x, int y, MouseButtonEvent event);
    boolean handleRecipeMouseDragged(RecipeBrowserRecipe recipe, int x, int y, MouseButtonEvent event, double dragX, double dragY);
}
```

## RecipeBrowserView

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserView.java).

```java
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
public interface RecipeBrowserView {
    Component title();
    void render(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int mouseX, int mouseY, float tickProgress);
    boolean mouseClicked(MouseButtonEvent event, boolean doubleClick);
    boolean mouseReleased(MouseButtonEvent event);
    boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY);
    boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY);
    default @Nullable RecipeBrowserEntry entryAt(double mouseX, double mouseY);
    default List<Component> tooltipAt(double mouseX, double mouseY);
    default void close();
}
```

## DesktopItemSources

`com.salts_inventory_update.api.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/26.3/fabric/src/main/java/com/salts_inventory_update/api/desktop/DesktopItemSources.java).

```java
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
public final class DesktopItemSources {
    @FunctionalInterface public interface Resolver {
        @Nullable Source resolve(Player player, AbstractContainerMenu menu);
    }
    @FunctionalInterface public interface MultiResolver {
        List<Source> resolve(Player player, AbstractContainerMenu menu);
    }
    public record Source(int inventorySlot, String identity, ItemStack fingerprint, Predicate<ItemStack> identityMatcher) {
        public Source(int inventorySlot, String identity, ItemStack fingerprint);
        public Source(int inventorySlot, String identity, ItemStack fingerprint, Predicate<ItemStack> identityMatcher);
        @Override public ItemStack fingerprint();
    }
    public static void register(MenuType<?> type, Resolver resolver);
    public static void registerMultiple(MenuType<?> type, MultiResolver resolver);
    public static boolean isInventorySlotLocked(Player player, int slot);
    public static boolean isSelectedSlotLocked(Player player);
    public static boolean isOffhandSlotLocked(Player player);
    public static boolean isHandLocked(Player player, InteractionHand hand);
    public static boolean isSlotLocked(Player player, @Nullable Slot slot);
    public static boolean hasLockedSourceInRange(Player player, int from, int to);
    public static boolean matchesLockedSource(Player player, ItemStack stack);
    public static boolean anyLockedSourceMatches(Player player, Predicate<ItemStack> predicate);
    public static boolean shouldRejectClick(Player player, AbstractContainerMenu menu, int slot, int button, ContainerInput type, ItemStack carried);
}
```

## DesktopContextualBookHint

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopContextualBookHint.java).

```java
public record DesktopContextualBookHint(DesktopContextualMenu.Kind kind, DesktopWindowBounds activationBounds, DesktopWindowBounds iconBounds) {
}
```

## DesktopControllerTarget

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopControllerTarget.java).

```java
public record DesktopControllerTarget(String group, int row, int column, int x, int y, int width, int height) {
    public DesktopControllerTarget(String group, int row, int column, int x, int y, int width, int height);
}
```

## DesktopCreativeCategory

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopCreativeCategory.java).

```java
import com.salts_inventory_update.api.integration.DesktopSubscription;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
public interface DesktopCreativeCategory {
    int controlsWidth();
    int orderState();
    void reorder(List<ItemStack> items);
    static DesktopSubscription register(ResourceKey<CreativeModeTab> tab, DesktopCreativeCategory category);
}
```

## DesktopCreativeGrid

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopCreativeGrid.java).

```java
import net.minecraft.world.item.CreativeModeTab;
public record DesktopCreativeGrid(CreativeModeTab tab, int x, int y, int columns, int visibleRows, int firstRow, int maxScrollRow) {
}
```

## DesktopGestureSnapshot

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopGestureSnapshot.java).

```java
import java.util.List;
import java.util.UUID;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.item.ItemStack;
public record DesktopGestureSnapshot(long id, DesktopGesturePhase phase, int button, int quickCraftType, @Nullable UUID ownerInstanceId, List<DesktopSlotPreview> slots, ItemStack carriedPreview, @Nullable String carriedCountText, boolean pointerCaptured) {
    public DesktopGestureSnapshot(long id, DesktopGesturePhase phase, int button, int quickCraftType, @Nullable UUID ownerInstanceId, List<DesktopSlotPreview> slots, ItemStack carriedPreview, @Nullable String carriedCountText, boolean pointerCaptured);
    @Override public ItemStack carriedPreview();
    public @Nullable DesktopSlotPreview slot(int sessionId, int menuSlotId);
}
```

## DesktopHelpPage

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopHelpPage.java).

```java
import java.util.List;
import java.util.Objects;
public record DesktopHelpPage(String title, String iconText, List<Section> sections) {
    public DesktopHelpPage(String title, String iconText, List<Section> sections);
    public record Section(String title, List<String> lines) {
        public Section(String title, List<String> lines);
    }
}
```

## DesktopHotbarChord

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopHotbarChord.java).

```java
import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.integration.DesktopSubscription;
import net.minecraft.client.KeyMapping;
import org.jspecify.annotations.Nullable;
public interface DesktopHotbarChord {
    @Nullable KeyMapping modifierFor(InputConstants.Key trigger);
    boolean active();
    static DesktopSubscription reserveToggle(java.util.function.Predicate<KeyMapping> owner);
    static DesktopSubscription register(DesktopHotbarChord owner);
}
```

## DesktopHudView

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopHudView.java).

```java
import org.jspecify.annotations.Nullable;
public interface DesktopHudView {
    @Nullable DesktopHudLayout desktopHudLayout();
}
```

## DesktopInspection

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopInspection.java).

```java
import java.nio.ByteBuffer;
import java.util.function.BooleanSupplier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
public record DesktopInspection(int sessionId, int slotId, ItemStack target, int ownerTop, long entrySerial, @Nullable BooleanSupplier catalogRequest) {
    public DesktopInspection(int sessionId, int slotId, ItemStack target, int ownerTop);
    public interface Catalog<T, S> {
        @Nullable DesktopInspection inspectCatalog(DesktopInputContext<T, S> context, double x, double y);
    }
    public boolean request();
}
```

## DesktopMenuFactories

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopMenuFactories.java).

```java
import com.salts_inventory_update.api.integration.DesktopSubscription;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
public final class DesktopMenuFactories {
    public static void register(MenuType<?> menuType, Factory factory);
    public static DesktopSubscription synchronizeResult(Class<? extends Slot> slotType, int menuIndex);
    public static <M extends AbstractContainerMenu> DesktopSubscription synchronizeVirtualSlots( Class<M> menuClass, VirtualSlotWriter<M> writer);
    @FunctionalInterface public interface VirtualSlotWriter<M extends AbstractContainerMenu> {
        void write(M menu, Slot slot, ItemStack value);
    }
    public static synchronized void registerTransition(MenuType<?> menuType, TransitionFactory factory);
    public static @Nullable AbstractContainerMenu create( MenuType<?> menuType, Minecraft minecraft, LocalPlayer player, int containerId, byte[] openingData, @Nullable AbstractContainerMenu previous );
    public static synchronized boolean hasFactory(MenuType<?> menuType);
    @FunctionalInterface public interface Factory {
        AbstractContainerMenu create(Minecraft minecraft, LocalPlayer player, int containerId, byte[] openingData);
    }
    @FunctionalInterface public interface TransitionFactory {
        AbstractContainerMenu create(Minecraft minecraft, LocalPlayer player, int containerId, byte[] openingData, @Nullable AbstractContainerMenu previous);
    }
}
```

## DesktopMouseFocus

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopMouseFocus.java).

```java
import com.salts_inventory_update.api.integration.DesktopSubscription;
import net.minecraft.world.item.ItemStack;
public interface DesktopMouseFocus {
    boolean reserved(int code, boolean mouseButton, ItemStack hovered);
    static DesktopSubscription register(DesktopMouseFocus owner);
}
```

## DesktopNativeContext

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeContext.java).

```java
import java.util.function.Consumer;
import net.minecraft.client.gui.screens.Screen;
public interface DesktopNativeContext<T,S> extends DesktopWindowContext<T,S> {
    DesktopNativeView nativeView();
    boolean runNativeAction(Consumer<Screen> action);
    default java.util.Optional<DesktopNativeLayout.Point> nativeSourceAt(double desktopX,double desktopY);
}
```

## DesktopNativeDialog

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeDialog.java).

```java
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
public interface DesktopNativeDialog {
    @Nullable Screen desktopNativeParent(@Nullable Screen inputOwner);
    interface Replies {
        boolean opensNativeDialog(String channel);
    }
}
```

## DesktopNativeInventoryScroll

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeInventoryScroll.java).

```java
import net.minecraft.world.inventory.Slot;
public interface DesktopNativeInventoryScroll {
    boolean desktopInventoryScrolled(Slot slot, double horizontal, double vertical, boolean shiftDown);
}
```

## DesktopNativeInventoryShiftClick

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeInventoryShiftClick.java).

Implement this on a native template to observe an explicit Shift-click from the
detached main inventory or hotbar to this focused target. The callback runs
synchronously within the live screen's input scope, before normal quick move.
Do not retain the screen or slot, move the stack yourself or dispatch another
quick move. API transfers and bulk moves never send this gesture.

```java
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.Slot;
public interface DesktopNativeInventoryShiftClick {
    void beforeInventoryShiftClick(Screen screen, Slot slot);
}
```

## DesktopNativeLayout

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeLayout.java).

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
public record DesktopNativeLayout(List<DesktopNativeRegion> regions, int padding, int minimumWidth, int minimumHeight, boolean scrollable) {
    public DesktopNativeLayout(List<DesktopNativeRegion> regions, int padding, int minimumWidth, int minimumHeight, boolean scrollable);
    public record Point(String regionId, double x, double y) {
    }
    public record Placement(String regionId, DesktopWindowBounds bounds, boolean interactive, boolean exterior) {
        public Placement(String regionId, DesktopWindowBounds bounds, boolean interactive);
    }
    public int width();
    public int height();
    public Optional<Point> sourceAt(double x, double y);
    public Optional<Point> exteriorSourceAt(double windowX,double windowY);
    public List<Placement> placements(DesktopWindowBounds nativeBounds);
    public static DesktopNativeLayout automatic(DesktopWindowBounds bounds);
    public static Builder builder();
    public Builder toBuilder();
    public static final class Builder {
        public Builder inherit(DesktopWindowBounds automaticBounds);
        public Builder keep(String id, DesktopWindowBounds source, int x, int y);
        public Builder exterior(String id, DesktopWindowBounds source, int windowX, int windowY);
        public Builder region(DesktopNativeRegion region);
        public Builder padding(int pixels);
        public Builder canvas(int width,int height);
        public Builder scrollable(boolean scroll);
        public Builder hide(DesktopWindowBounds source);
        public Builder move(String id, DesktopWindowBounds source,int x,int y);
        public Builder moveRegion(String id,int x,int y);
        public DesktopNativeLayout build();
    }
}
```

## DesktopNativeModal

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeModal.java).

```java
import org.jspecify.annotations.Nullable;
public interface DesktopNativeModal {
    @Nullable DesktopWindowBounds desktopNativeModalBounds();
}
```

## DesktopNativePayload

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativePayload.java).

```java
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
public enum DesktopNativePayload {
    UNHOSTED, REFUSED, QUEUED;
}
```

## DesktopNativeProfiles

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeProfiles.java).

```java
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
public final class DesktopNativeProfiles {
    public static JsonObject encode(DesktopNativeLayout layout);
    public static DesktopNativeLayout decode(JsonObject json);
}
```

## DesktopNativeRegion

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeRegion.java).

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
public record DesktopNativeRegion(String id, DesktopWindowBounds source, int x, int y, boolean interactive, List<DesktopWindowBounds> cutouts, boolean exterior) {
    public DesktopNativeRegion(String id, DesktopWindowBounds source, int x, int y, boolean interactive, List<DesktopWindowBounds> cutouts, boolean exterior);
    public DesktopNativeRegion(String id, DesktopWindowBounds source, int x, int y, boolean interactive, List<DesktopWindowBounds> cutouts);
    public DesktopNativeRegion(String id, DesktopWindowBounds source, int x, int y);
    public DesktopNativeRegion at(int x, int y);
    public DesktopNativeRegion cut(DesktopWindowBounds bounds);
    public boolean contains(double sourceX, double sourceY);
    public boolean covers(DesktopWindowBounds bounds);
    public List<DesktopWindowBounds> pieces();
    public static boolean contains(DesktopWindowBounds b, double x, double y);
    public static boolean intersects(DesktopWindowBounds a, DesktopWindowBounds b);
}
```

## DesktopNativeRenderTarget

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeRenderTarget.java).

```java
import java.util.Optional;
public record DesktopNativeRenderTarget(int pixelWidth, int pixelHeight, double guiScale) {
    public static int scissorOffset(boolean horizontal);
    public static Optional<DesktopNativeRenderTarget> current();
}
```

## DesktopNativeSlotDecorations

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeSlotDecorations.java).

```java
public interface DesktopNativeSlotDecorations {
    boolean desktopDecorateEmptySlot(int menuSlotId);
    default boolean desktopRenderOccupiedSlot(DesktopRenderContext<?, ?> context, int menuSlotId, int x, int y);
}
```

## DesktopNativeSlotGeometry

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeSlotGeometry.java).

```java
import org.jspecify.annotations.Nullable;
public interface DesktopNativeSlotGeometry {
    @Nullable DesktopWindowBounds desktopSlotBounds(int menuSlotId, DesktopWindowBounds original);
    default java.util.List<DesktopNativeView.Widget> prepareDesktopPanels();
    default java.util.List<DesktopNativeRegion> desktopPopupRegions(DesktopWindowContext<?, ?> context, DesktopNativeLayout parent);
    int desktopSlotAt(double x, double y);
    default boolean desktopGhostWidget(DesktopWindowBounds bounds);
}
```

## DesktopNativeTemplate

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeTemplate.java).

```java
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
public interface DesktopNativeTemplate<T extends AbstractContainerMenu,S> extends DesktopWindowDefinition<T,S> {
    @FunctionalInterface interface NativeScope extends AutoCloseable {
        @Override void close();
    }
    default @Nullable NativeScope enterNativeScope(T menu);
    default @Nullable Runnable userCloseAction(T menu);
    default boolean isCarriedActionHint(ClientTooltipComponent component);
    default boolean supportsGhostIngredients();
    default DesktopNativeLayout nativeLayout(DesktopNativeContext<T,S> context);
    default void renderNativeUnderlay(DesktopRenderContext<T,S> context);
    default DesktopWindowBounds nativeSlotBounds(int menuSlotId, DesktopWindowBounds cell);
    default boolean nativeSlotBackground(DesktopNativeContext<T,S> context,int menuSlotId);
    default boolean retainPlayerSlot(DesktopNativeContext<T,S> context,int menuSlotId);
}
```

## DesktopNativeTextInput

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeTextInput.java).

```java
public interface DesktopNativeTextInput {
    boolean desktopNativeTextInputFocused();
}
```

## DesktopNativeView

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeView.java).

```java
import com.salts_inventory_update.api.integration.DesktopSubscription;
import java.util.function.BiPredicate;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
public record DesktopNativeView(String screenType, DesktopWindowBounds imageBounds, DesktopWindowBounds automaticBounds, List<Slot> slots, List<Widget> widgets) {
    public DesktopNativeView(String screenType, DesktopWindowBounds imageBounds, DesktopWindowBounds automaticBounds, List<Slot> slots, List<Widget> widgets);
    public static DesktopSubscription claimPlayerWidget(BiPredicate<String, Component> match);
    public record Slot(int menuSlotId, DesktopWindowBounds bounds, boolean player, boolean active) {
    }
    public record Widget(String id, String type, Component label, DesktopWindowBounds bounds, boolean visible, boolean active) {
        public Widget(String id, String type, Component label, DesktopWindowBounds bounds, boolean visible, boolean active);
    }
    public Optional<DesktopWindowBounds> slotBounds(int... ids);
    public Optional<DesktopWindowBounds> widgetBounds(String... ids);
    public static Optional<DesktopWindowBounds> union(List<DesktopWindowBounds> bounds);
}
```

## DesktopNativeWidgetInput

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeWidgetInput.java).

```java
import java.util.List;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;
public interface DesktopNativeWidgetInput {
    boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button);
    default boolean desktopWidgetScrolled(DesktopNativeContext<?, ?> context, double x, double y, double horizontal, double vertical);
    default List<? extends GuiEventListener> desktopWidgets();
    static @Nullable AbstractContainerScreen<?> hostedScreenFor(GuiEventListener widget);
}
```

## DesktopRecipeBookButtons

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopRecipeBookButtons.java).

```java
import com.salts_inventory_update.api.integration.DesktopSubscription;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
public final class DesktopRecipeBookButtons {
    public static DesktopSubscription suppressWhile(BooleanSupplier condition);
    public static boolean suppressed();
}
```

## DesktopRecipeGhost

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopRecipeGhost.java).

```java
import net.minecraft.world.item.ItemStack;
public record DesktopRecipeGhost(int slotIndex, ItemStack item) {
    public DesktopRecipeGhost(int slotIndex, ItemStack item);
    @Override public ItemStack item();
}
```

## DesktopResizePolicy

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopResizePolicy.java).

```java
public enum DesktopResizePolicy {
    FIXED, FREE, STORAGE_GRID
}
```

## DesktopScrollRegion

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopScrollRegion.java).

```java
public record DesktopScrollRegion(int x, int y, int width, int height, int rowHeight, boolean canScrollUp, boolean canScrollDown, double nativeScrollStep) {
    public DesktopScrollRegion(int x,int y,int width,int height,int rowHeight,boolean canScrollUp,boolean canScrollDown);
    public DesktopScrollRegion(int x, int y, int width, int height, int rowHeight, boolean canScrollUp, boolean canScrollDown, double nativeScrollStep);
    public boolean contains(double px, double py);
    public boolean accepts(double px, double py, int direction, boolean edgeOnly);
}
```

## DesktopSessionSlotHit

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopSessionSlotHit.java).

```java
import java.util.Objects;
public record DesktopSessionSlotHit(int sessionId, DesktopSlotHit hit) {
    public DesktopSessionSlotHit(int sessionId, DesktopSlotHit hit);
}
```

## DesktopSlotContext

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopSlotContext.java).

```java
import org.jspecify.annotations.Nullable;
public interface DesktopSlotContext<T, S> extends DesktopWindowContext<T, S> {
    boolean contains(double mouseX, double mouseY, int x, int y, int width, int height);
    @Nullable DesktopSlotHit menuSlotHit(int menuSlotId, int x, int y, double mouseX, double mouseY);
    @Nullable DesktopSlotHit containerSlotHit(int containerSlotIndex, int x, int y, double mouseX, double mouseY);
}
```

## DesktopSlotHit

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopSlotHit.java).

```java
public record DesktopSlotHit(int menuSlotId, int x, int y) {
    public DesktopSlotHit(int menuSlotId, int x, int y);
    public static DesktopSlotHit of(int menuSlotId, int x, int y);
}
```

## DesktopSlotPreview

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopSlotPreview.java).

```java
import org.jspecify.annotations.Nullable;
import net.minecraft.world.item.ItemStack;
public record DesktopSlotPreview(int sessionId, int menuSlotId, ItemStack displayStack, @Nullable String countText, boolean eligible, boolean selected, boolean hovered) {
    public DesktopSlotPreview(int sessionId, int menuSlotId, ItemStack displayStack, @Nullable String countText, boolean eligible, boolean selected, boolean hovered);
    @Override public ItemStack displayStack();
}
```

## DesktopWindowAttachment

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowAttachment.java).

```java
import java.util.Objects;
import java.util.UUID;
public record DesktopWindowAttachment(UUID owner, int preferredHeight, int topProtrusion, int gap) {
    public DesktopWindowAttachment(UUID owner, int preferredHeight, int topProtrusion, int gap);
}
```

## DesktopWindowContext

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowContext.java).

```java
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
public interface DesktopWindowContext<T, S> {
    Minecraft minecraft();
    T model();
    boolean inventoryAvailable();
    boolean visible();
    boolean companion();
    java.util.List<Integer> companionOwnerSessionIds();
    DesktopWindowHandle windowHandle();
    DesktopWindowSurface surface();
    DesktopWindowEnvironment environment();
    DesktopGestureSnapshot gesture();
    boolean pointerCaptured();
    java.util.List<DesktopPopup> popups();
    DesktopWindowTasks tasks();
    default DesktopTransform surfaceTransform();
    default DesktopTransform contentTransform();
    Component originalTitle();
    int sessionId();
    String sourceKey();
    S state();
    List<Slot> containerSlots();
    int windowX();
    int windowY();
    int windowWidth();
    int windowHeight();
    default int footerY();
    final class CreativeItem {
        public CreativeItem(CreativeModeTab tab, String query, ItemStack source);
        public CreativeModeTab tab();
        public String query();
        public ItemStack stack();
        public int insertCatalogLabels(List<Component> lines, Predicate<CreativeModeTab> searchable, boolean includeTabs, @Nullable CreativeModeTab sourceTab);
    }
    default @Nullable CreativeItem creativeItemAt(double x, double y);
    default @Nullable DesktopCreativeGrid creativeGrid();
    default @Nullable DesktopWindowBounds creativeCategoryControls(DesktopCreativeCategory owner);
    default boolean scrollCreativeGrid(CreativeModeTab tab, int firstRow);
    int contentX();
    int contentY();
    int contentWidth();
    int contentHeight();
    boolean focused();
    boolean keyboardFocused();
    ItemStack carriedStack();
    boolean recipeBookVisible();
    boolean refreshRecipeBook();
    @Nullable Slot menuSlot(int menuSlotId);
    @Nullable Slot containerSlot(int containerSlotIndex);
    int menuSlotId(Slot slot);
    default java.util.Optional<DesktopWindowBounds> builtinSlotBounds(int menuSlotId);
    int fontWidth(String text);
    int fontWidth(Component text);
    String trimToWidth(String text, int maxWidth);
}
```

## DesktopWindowDecoration

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowDecoration.java).

```java
import java.util.List;
public interface DesktopWindowDecoration<T, S> {
    default DesktopChromeMetrics metrics();
    void render(DesktopRenderContext<T, S> context, List<DesktopControlState> controls);
}
```

## DesktopWindowDefinitionFactory

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowDefinitionFactory.java).

```java
public interface DesktopWindowDefinitionFactory {
    DesktopWindowDefinition<?, ?> create(DesktopWindowLookupContext context);
}
```

## DesktopWindowLookupContext

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowLookupContext.java).

```java
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
public record DesktopWindowLookupContext( AbstractContainerMenu menu, MenuType<?> menuType, Component title, int sessionId, String sourceKey, int specialKind, List<Slot> containerSlots, int defaultContentWidth, int defaultContentHeight ) {
}
```

## DesktopWindowMatcher

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowMatcher.java).

```java
public interface DesktopWindowMatcher {
    boolean matches(DesktopWindowLookupContext context);
}
```

## DesktopWindowPresentation

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowPresentation.java).

```java
import java.util.List;
import org.jspecify.annotations.Nullable;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSize;
public interface DesktopWindowPresentation {
    default void renderBehindFrame(DesktopRenderContext<?, ?> context);
    default @Nullable DesktopWindowSize desiredWindowSize(DesktopWindowContext<?, ?> context);
    default void updateTooltipState( DesktopWindowContext<?, ?> context, int mouseX, int mouseY, boolean active );
    default void cancelPointer(DesktopWindowContext<?, ?> context);
    default List<DesktopWindowRegion> externalRegions(DesktopWindowContext<?, ?> context);
}
```

## DesktopWindowSetupContext

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowSetupContext.java).

```java
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
public record DesktopWindowSetupContext<T>( Minecraft minecraft, T model, Component originalTitle, int sessionId, String sourceKey, List<Slot> containerSlots, int defaultContentWidth, int defaultContentHeight, int defaultWindowWidth, int defaultWindowHeight ) {
    public DesktopWindowSetupContext( Minecraft minecraft, T model, Component originalTitle, int sessionId, String sourceKey, List<Slot> containerSlots, int defaultContentWidth, int defaultContentHeight, int defaultWindowWidth, int defaultWindowHeight );
    public boolean inventoryAvailable();
}
```

## DesktopWorkspaceHost

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWorkspaceHost.java).

```java
public interface DesktopWorkspaceHost {
    boolean enabled();
    void opened(DesktopWorkspace workspace);
}
```

## DesktopTextBoxState

`com.salts_inventory_update.api.client.desktop.widget`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/widget/DesktopTextBoxState.java).

```java
public final class DesktopTextBoxState {
    public String text();
    public void text(String text);
    public boolean focused();
    public void focused(boolean focused);
    public int cursor();
    public void cursor(int cursor);
    public int selectionAnchor();
    public int selectionStart();
    public int selectionEnd();
    public boolean hasSelection();
    public String selectedText();
    public int viewStart();
    public void viewStart(int viewStart);
    public void selectAll();
    public void clearSelection();
    public void moveToStart(boolean selecting);
    public void moveToEnd(boolean selecting);
    public void moveByCodePoints(int amount, boolean selecting);
    public void moveByWords(int amount, boolean selecting);
    public boolean insert(String value);
    public boolean insert(String value, int maxLength);
    public boolean deletePrevious();
    public boolean deleteNext();
    public boolean deletePreviousWord();
    public boolean deleteNextWord();
    public boolean deleteSelection();
    public static String filterText(String text);
    public static boolean isAllowedTextCodePoint(int codePoint);
}
```

## DesktopVirtualItem

`com.salts_inventory_update.api.client.desktop.widget`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/widget/DesktopVirtualItem.java).

```java
import net.minecraft.world.item.ItemStack;
public record DesktopVirtualItem(ItemStack stack, long count) {
}
```

## DesktopWidgetRect

`com.salts_inventory_update.api.client.desktop.widget`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/widget/DesktopWidgetRect.java).

```java
public record DesktopWidgetRect(int x, int y, int width, int height) {
    public boolean contains(double mouseX, double mouseY);
}
```

## DesktopRecipeBrowserScreen

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/DesktopRecipeBrowserScreen.java).

```java
public interface DesktopRecipeBrowserScreen {
}
```

## RecipeBrowserBridge

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserBridge.java).

```java
import com.salts_inventory_update.api.integration.DesktopDiagnostics;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
public final class RecipeBrowserBridge {
    public static RecipeBrowserAccess access();
    public static boolean isNativeTextInputActive();
    public static void install(RecipeBrowserAccess access);
    public static synchronized void uninstall(RecipeBrowserAccess access);
}
```

## RecipeBrowserCategory

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserCategory.java).

```java
import net.minecraft.network.chat.Component;
public record RecipeBrowserCategory(String uid, Component title, int width, int height, Object category) {
}
```

## RecipeBrowserEntry

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserEntry.java).

```java
public record RecipeBrowserEntry(String typeUid, Object type, Object ingredient, Object opaque) {
    public RecipeBrowserEntry(String typeUid, Object type, Object ingredient);
}
```

## RecipeBrowserGhostTargets

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserGhostTargets.java).

```java
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
public interface RecipeBrowserGhostTargets extends RecipeBrowserAccess {
    boolean offersGhost(AbstractContainerScreen<?> screen, RecipeBrowserEntry entry);
    Optional<Drag> beginGhost(AbstractContainerScreen<?> screen, RecipeBrowserEntry entry);
    record Target(DesktopWindowBounds bounds, boolean highlight) {
    }
    interface Drag extends AutoCloseable {
        List<Target> targets();
        default boolean supportsSlotSample(Target target, Slot slot);
        void accept(Target target);
        @Override void close();
    }
}
```

## RecipeBrowserMode

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserMode.java).

```java
public enum RecipeBrowserMode {
    INGREDIENTS, RECIPES, USES
}
```

## RecipeBrowserNativeTransfer

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserNativeTransfer.java).

An action may provide feedback even when a partial transfer is allowed.
The desktop draws its ARGB color over the button and calls the overlay
on hover with the current recipe origin and pointer in screen coordinates.
Draw only inside the recipe. Do not store the graphics object, send a
packet or change slots in a preview. The click resolves a fresh action
against the live menu. Its server still authorizes the transfer.

```java
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
public interface RecipeBrowserNativeTransfer extends RecipeBrowserAccess {
    boolean supportsNativeTransfer(AbstractContainerMenu menu);
    record Feedback(int buttonColor, TransferOverlay overlay) {
        public Feedback(int buttonColor, TransferOverlay overlay);
    }
    record Action(boolean enabled, Supplier<List<Component>> tooltip, Consumer<Boolean> transfer, @Nullable Feedback feedback) {
        public Action(boolean enabled, Supplier<List<Component>> tooltip, Consumer<Boolean> transfer);
        public Action(boolean enabled, Supplier<List<Component>> tooltip, Consumer<Boolean> transfer, @Nullable Feedback feedback);
    }
}
```

## RecipeBrowserRecipe

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserRecipe.java).

```java
import java.util.List;
import org.jspecify.annotations.Nullable;
public record RecipeBrowserRecipe(String uid, String categoryUid, @Nullable String recipeId, int width, int height, Object recipe, Object layout, List<RecipeBrowserAccess.RecipeButton> buttons) {
    public RecipeBrowserRecipe(String uid, String categoryUid, @Nullable String recipeId, int width, int height, Object recipe, Object layout, List<RecipeBrowserAccess.RecipeButton> buttons);
    public RecipeBrowserRecipe(String uid, String categoryUid, @Nullable String recipeId, int width, int height, Object recipe, Object layout);
}
```

## RecipeBrowserSearchOverlay

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserSearchOverlay.java).

```java
import net.minecraft.world.item.ItemStack;
public interface RecipeBrowserSearchOverlay {
    void searchClicked();
    void tick(String query);
    int frameColor();
    int slotColor(ItemStack stack);
    void closed();
}
```

## RecipeBrowserSortStage

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserSortStage.java).

```java
public enum RecipeBrowserSortStage {
    BOOKMARKED, CRAFTABLE
}
```

## RecipeBrowserSource

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserSource.java).

```java
import java.util.Objects;
public record RecipeBrowserSource(String id, String displayName, int priority) {
    public RecipeBrowserSource(String id, String displayName, int priority);
}
```

## RecipeBrowserTab

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserTab.java).

```java
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
public record RecipeBrowserTab(String uid, Component title, @Nullable RecipeBrowserEntry icon, RecipeBrowserTabKind kind) {
    public RecipeBrowserTab(String uid, Component title, @Nullable RecipeBrowserEntry icon);
}
```

## RecipeBrowserTabKind

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserTabKind.java).

```java
public enum RecipeBrowserTabKind {
    INGREDIENTS, FAVORITES, RECENT
}
```

## RecipeBrowserTransferPlan

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserTransferPlan.java).

```java
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
public record RecipeBrowserTransferPlan(RecipeBrowserTransferRect button, List<Integer> recipeSlotIds, List<RecipeBrowserTransferSlot> requirements, RecipeBrowserNativeTransfer.@Nullable Action nativeAction) {
    public RecipeBrowserTransferPlan(RecipeBrowserTransferRect button, List<Integer> recipeSlotIds, List<RecipeBrowserTransferSlot> requirements);
    public RecipeBrowserTransferPlan(RecipeBrowserTransferRect button, List<Integer> recipeSlotIds, List<RecipeBrowserTransferSlot> requirements, RecipeBrowserNativeTransfer.@Nullable Action nativeAction);
    public List<Integer> missingInputIndexes(List<ItemStack> available);
    public static boolean canSupplyInputs(List<ItemStack> available, List<List<ItemStack>> inputs);
}
```

## RecipeBrowserTransferRect

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserTransferRect.java).

```java
public record RecipeBrowserTransferRect(int x, int y, int width, int height) {
}
```

## RecipeIngredientOptions

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeIngredientOptions.java).

A provider can return a pin from `RecipeBrowserAccess.pinRecipeOptions` while
its ingredient cycling key is held over a slot with multiple alternatives.
The recipe has already been drawn at its current position. Use GUI coordinates
for both the pointer and the rendered panel, even outside the recipe bounds.
Return the same ingredient identity for a cell across press and release.
Padding and scrollbar space belong to the panel but return no ingredient.

The desktop owns the pin for that placement only. It routes scroll and drag
events before inventory input, draws the option tooltip after other windows,
and uses left and right clicks for recipes and uses respectively. Changing
the placement, leaving the recipe, or releasing the key cancels the pending
selection. Keep provider state local to the returned pin.

```java
import org.jspecify.annotations.Nullable;
public interface RecipeIngredientOptions<G> {
    boolean held();
    boolean contains(double x, double y);
    @Nullable RecipeBrowserEntry ingredient(double x, double y);
    void draw(G graphics, int mouseX, int mouseY);
    void scroll(double delta);
    boolean startDrag(double x, double y);
    void drag(double y);
    void stopDrag();
}
```

## DesktopExternalItemSources

`com.salts_inventory_update.api.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/desktop/DesktopExternalItemSources.java).

```java
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
public final class DesktopExternalItemSources {
    public static void register(MenuType<?> type, Resolver resolver);
    public static <T> T open(ServerPlayer owner, String key, Supplier<ItemStack> current, Lease lease, Supplier<T> opener);
    @FunctionalInterface public interface Resolver {
        @Nullable Lease acquire(Player player, AbstractContainerMenu menu);
    }
    public interface Lease extends AutoCloseable {
        boolean isValid();
        @Override void close();
    }
}
```

## DesktopItemSelection

`com.salts_inventory_update.api.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/desktop/DesktopItemSelection.java).

```java
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
public interface DesktopItemSelection {
    int visibleCount(ItemStack stack);
    int selectedIndex(Player player, ItemStack stack);
    void select(Player player, ItemStack stack, int index);
    static void register(Item item, DesktopItemSelection selection);
}
```

## DesktopMenuBindings

`com.salts_inventory_update.api.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/desktop/DesktopMenuBindings.java).

Register `registerCraftingResultSlot` on both sides for an exact replacement
that reads vanilla's result container and ignores ordinary slot writes.
Only slot zero on a vanilla crafting table or player inventory may commit
a server-side decrement through that container. Native item consumption
and transaction verification still apply. For a display-only correction
use `DesktopMenuFactories.synchronizeResult` on the client.

Use `registerManualStorage` on a dedicated disposal or sale menu. Use
`excludeChestStorage` for a specific block or provider that repurposes a
vanilla chest. The server identifies the provider at open time and syncs
that choice during open and restoration. Automatic deposits, sorting
and recipe pools exclude reserved storage. Explicit player actions are
still available.

Use `registerPassiveMetadata` only when an item advances a passive statistic
while another inventory slot is clicked. Register the exact item once during
common setup. Close the returned subscription to remove the rule. The predicate
receives copies of the previously published and live stacks with the same item
and count. Reconstruct the one expected change from the older copy and compare
the entire result with the newer copy, including nested inventories. Return false
for any other difference. The server still verifies the original publication,
slot identities, clicked stack and cursor. This rule can admit an ordinary
pickup of a different stack. It never permits a quick transfer or an edit to
the clicked stack.

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import org.jspecify.annotations.Nullable;
import com.salts_inventory_update.api.integration.DesktopSubscription;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
public final class DesktopMenuBindings {
    public static DesktopSubscription registerCraftingResultSlot(Class<? extends ResultSlot> type);
    public static DesktopSubscription registerPassiveMetadata(Item item, java.util.function.BiPredicate<ItemStack, ItemStack> passiveTick);
    public static <T> T openFromItem(Player player, ItemStack stack, T locked, java.util.function.Supplier<T> open);
    public static int itemSourceSlot(AbstractContainerMenu menu);
    public static java.util.function.Predicate<ItemStack> itemSourceFilter( AbstractContainerMenu menu, java.util.function.Predicate<ItemStack> filter);
    public static int maxMenuSlots();
    public static void excludeProvider(String binaryName);
    public static boolean isExcludedProvider(net.minecraft.world.MenuProvider provider);
    public static void registerStorage(MenuType<?> type, java.util.function.BiPredicate<AbstractContainerMenu, Slot> slots);
    public static void registerManualStorage(MenuType<?> type);
    public static void excludeChestStorage(Block block);
    public static void excludeChestStorage(MenuType<?> type, java.util.function.Predicate<net.minecraft.world.MenuProvider> owner);
    public static void register(MenuType<?> menuType, SlotAccess slotAccess, boolean requiresOpeningData);
    public static void register( MenuType<?> menuType, SlotAccess slotAccess, boolean requiresOpeningData, @Nullable SourceKeyResolver sourceKeyResolver );
    public static void register( MenuType<?> menuType, SlotAccess slotAccess, boolean requiresOpeningData, @Nullable SourceKeyResolver sourceKeyResolver, @Nullable SnapshotPreparer snapshotPreparer );
    public static void register( MenuType<?> menuType, SlotAccess slotAccess, boolean requiresOpeningData, @Nullable SourceKeyResolver sourceKeyResolver, @Nullable SnapshotPreparer snapshotPreparer, @Nullable GesturePolicy gesturePolicy );
    public static void prepareSnapshot(AbstractContainerMenu menu, List<ItemStack> items);
    public static int clientDataValue(AbstractContainerMenu menu, int index, DataSlot slot);
    public static int size(AbstractContainerMenu menu);
    public static @Nullable Slot slot(AbstractContainerMenu menu, int slotId);
    public static int indexOf(AbstractContainerMenu menu, Slot slot);
    public static List<Slot> all(AbstractContainerMenu menu);
    public static boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot);
    public static boolean allowsNativeGeometry(AbstractContainerMenu menu);
    public static boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, net.minecraft.world.entity.player.Inventory inventory);
    public static boolean requiresOpeningData(AbstractContainerMenu menu);
    public static @Nullable String sourceKey(ServerPlayer player, AbstractContainerMenu menu, byte[] openingData);
    public static boolean canQuickCraft(AbstractContainerMenu menu, Slot slot, ItemStack carried);
    public static int quickCraftPlaceCount( AbstractContainerMenu menu, Slot slot, int targetCount, int quickCraftType, ItemStack carried );
    public static int quickCraftMaxStackSize(AbstractContainerMenu menu, Slot slot, ItemStack carried);
    public static boolean allowsPickupAll(AbstractContainerMenu menu, ItemStack carried, Slot slot);
    public static boolean allowsPickupAllAnchor(AbstractContainerMenu menu, ItemStack carried, Slot slot);
    public static int repeatedQuickMoveLimit(AbstractContainerMenu menu, Slot slot, ItemStack stack);
    public static boolean useNativeQuickMove(AbstractContainerMenu menu);
    public static boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot);
    public static Object physicalOwner(AbstractContainerMenu menu, Slot slot);
    public static int physicalIndex(AbstractContainerMenu menu, Slot slot);
    public static boolean isSamePhysicalInventory( AbstractContainerMenu firstMenu, Slot first, AbstractContainerMenu secondMenu, Slot second );
    public static boolean isSamePhysicalSlot( AbstractContainerMenu firstMenu, Slot first, AbstractContainerMenu secondMenu, Slot second );
    @FunctionalInterface public interface SlotAccess {
        int size(AbstractContainerMenu menu);
        default int clientDataValue(AbstractContainerMenu menu, int index, DataSlot slot);
        default boolean allowsNativeGeometry(AbstractContainerMenu menu);
        default boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot);
        default boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, net.minecraft.world.entity.player.Inventory inventory);
        default Slot slot(AbstractContainerMenu menu, int slotId);
    }
    @FunctionalInterface public interface SourceKeyResolver {
        @Nullable String resolve(ServerPlayer player, AbstractContainerMenu menu, byte[] openingData);
    }
    @FunctionalInterface public interface SnapshotPreparer {
        void prepare(AbstractContainerMenu menu, List<ItemStack> items);
    }
    public interface GesturePolicy {
        default boolean canQuickCraft(AbstractContainerMenu menu, Slot slot, ItemStack carried);
        default int quickCraftPlaceCount( AbstractContainerMenu menu, Slot slot, int targetCount, int quickCraftType, ItemStack carried );
        default int quickCraftMaxStackSize(AbstractContainerMenu menu, Slot slot, ItemStack carried);
        default boolean allowsPickupAll(AbstractContainerMenu menu, ItemStack carried, Slot slot);
        default boolean allowsPickupAllAnchor(AbstractContainerMenu menu, ItemStack carried, Slot slot);
        default int repeatedQuickMoveLimit(AbstractContainerMenu menu, Slot slot, ItemStack stack);
        default boolean useNativeQuickMove(AbstractContainerMenu menu);
        default boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot);
        default Object physicalOwner(AbstractContainerMenu menu, Slot slot);
        default int physicalIndex(AbstractContainerMenu menu, Slot slot);
    }
}
```

## DesktopMerchantAccess

`com.salts_inventory_update.api.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/desktop/DesktopMerchantAccess.java).

```java
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.trading.MerchantOffers;
public interface DesktopMerchantAccess {
    MerchantOffers desktopOffers();
    void desktopSetOffers(MerchantOffers offers);
    void desktopSelect(int index);
    void desktopMovePayment(int index);
    int desktopLevel();
    int desktopXp();
    int desktopFutureXp();
    boolean desktopShowProgress();
    boolean desktopCanRestock();
    void desktopSetLevel(int level);
    void desktopSetXp(int xp);
    void desktopSetProgress(boolean show);
    void desktopSetRestock(boolean restock);
    default Component desktopHeading();
    default int desktopHeadingColor();
}
```

## DesktopNativeBlockSource

`com.salts_inventory_update.api.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/desktop/DesktopNativeBlockSource.java).

```java
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
public interface DesktopNativeBlockSource {
    @Nullable BlockPos desktopSourcePosition();
    default boolean desktopIsAuxiliaryItem(ItemStack candidate);
}
```

## DesktopNativeItemSource

`com.salts_inventory_update.api.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/desktop/DesktopNativeItemSource.java).

```java
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
public interface DesktopNativeItemSource {
    ItemStack desktopSourceItem(ServerPlayer owner);
}
```

## DesktopSynchronization

`com.salts_inventory_update.api.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/desktop/DesktopSynchronization.java).

```java
import net.minecraft.world.inventory.ContainerSynchronizer;
public final class DesktopSynchronization {
    public static ContainerSynchronizer preserveDesktop(ContainerSynchronizer proposed);
    public static boolean isDesktopSynchronizer(ContainerSynchronizer synchronizer);
}
```

## DesktopEnvironment

`com.salts_inventory_update.api.integration`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/integration/DesktopEnvironment.java).

```java
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
public final class DesktopEnvironment {
    public static boolean diagnosticsEnabled();
    public static boolean traceDiagnosticsEnabled();
    public static boolean isModLoaded(String id);
    public static DesktopSubscription onServerStarting(Consumer<MinecraftServer> action);
    public static void onRegistrationRollback(Runnable action);
    public static void registerIntegration(String owner, Runnable action);
}
```

## DesktopCompanionSpec

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopCompanionSpec.java).

```java
import java.util.Objects;
import java.util.function.Predicate;
import com.salts_inventory_update.api.desktop.DesktopInventoryIdentity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
public record DesktopCompanionSpec(DesktopInventoryIdentity identity, MenuProvider provider, Predicate<ServerPlayer> authorization) {
    public DesktopCompanionSpec(DesktopInventoryIdentity identity, MenuProvider provider, Predicate<ServerPlayer> authorization);
}
```

## DesktopEnderChestMenu

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopEnderChestMenu.java).

The server asks this [optional menu interface](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopEnderChestMenu.java)
during vanilla Ender Chest viewer recounts and before restoring a retained
vanilla or keyed Ender Chest menu. The shared server-side `LidBlockEntity`
type allows a modded chest with its own block entity to participate.
Return true only for the exact chest that opened the menu, including
while the window is hidden, and false after removal. Only visible sessions
count as viewers. A retained menu also needs a valid, reachable source and
an unobstructed lid. Handheld items and other chests can share the same
storage without owning this lid. The predicate must have no side effects.
The publisher remains responsible for access checks and balanced opening
and closing, including any transitions in `DesktopServerWindowHandler.visibilityChanged`.

```java
import net.minecraft.world.level.block.entity.LidBlockEntity;
public interface DesktopEnderChestMenu {
    boolean ownsEnderChest(LidBlockEntity chest);
}
```

## DesktopItemInspector

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopItemInspector.java).

```java
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
public interface DesktopItemInspector {
    void inspect(ServerPlayer player, ItemStack carried, ItemStack target);
    static void register(Item item, DesktopItemInspector inspector);
}
```

## DesktopRetainedBlockMenu

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopRetainedBlockMenu.java).

```java
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
public interface DesktopRetainedBlockMenu {
    boolean canResumeDesktopMenu(ServerPlayer player, BlockEntity source);
}
```

## DesktopServerPayloadHandler

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopServerPayloadHandler.java).

```java
import net.minecraft.world.inventory.AbstractContainerMenu;
public interface DesktopServerPayloadHandler<T extends AbstractContainerMenu> {
    void handle(DesktopServerPayloadContext<T> context);
    @FunctionalInterface interface Ordered<T extends AbstractContainerMenu> extends DesktopServerPayloadHandler<T> {
    }
    @FunctionalInterface interface LatestValue<T extends AbstractContainerMenu> extends Ordered<T> {
    }
}
```

## DesktopServerWindowHandler

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopServerWindowHandler.java).

When `usesNativePlayerInventoryQuickMove` returns true, a directed player inventory
transfer calls the target menu's `quickMoveStack` once for the matching physical
slot. Sampling a filter or rejecting a transfer may leave the stack unchanged.
SIU still synchronizes the menu and never retries that gesture through a second
transfer policy. Return false to leave routing to the ordinary menu policy.
A missing slot match also leaves normal routing in charge.

`openingTitle` defaults to the provider's title. When a vehicle opens the menu
of a different object, an editor may need the name of that object instead.
Read it from the authoritative menu without changing either owner. The
server resolves the title before state creation and the initial snapshot.

```java
import org.jspecify.annotations.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
public interface DesktopServerWindowHandler<T extends AbstractContainerMenu, S> {
    default boolean supports(net.minecraft.server.level.ServerPlayer player, T menu);
    default boolean usesNativeOpening();
    default boolean usesNativePlayerInventoryQuickMove(T menu);
    default Component openingTitle(T menu, Component providerTitle);
    default @Nullable S createState(DesktopServerSessionContext<T, S> context);
    default void opened(DesktopServerSessionContext<T, S> context);
    default void tick(DesktopServerSessionContext<T, S> context);
    default void closed(DesktopServerSessionContext<T, S> context);
    default void visibilityChanged(DesktopServerSessionContext<T, S> context, boolean visible);
}
```

## DesktopStorageAction

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopStorageAction.java).

```java
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.IntPredicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
public interface DesktopStorageAction {
    @Nullable Request resolve(ServerPlayer player, AbstractContainerMenu menu, byte[] data);
    default boolean acceptsPlayerInventory();
    default @Nullable IntPredicate machineSlots(AbstractContainerMenu menu);
    default boolean acceptsCarried();
    sealed interface Request permits Sort, Transfer, DropMatching, DropFromSlot {
        @Nullable List<Integer> storageRange();
    }
    record DropMatching(@Nullable List<Integer> storageRange, IntPredicate playerSlots) implements Request {
        public DropMatching(@Nullable List<Integer> storageRange, IntPredicate playerSlots);
    }
    record DropFromSlot(int slotId, @Nullable List<Integer> storageRange, IntPredicate playerSlots) implements Request {
        public DropFromSlot(int slotId, @Nullable List<Integer> storageRange, IntPredicate playerSlots);
    }
    record Sort(@Nullable List<Integer> storageRange, Comparator<ItemStack> order) implements Request {
        public Sort(@Nullable List<Integer> storageRange, Comparator<ItemStack> order);
    }
    record Transfer(@Nullable List<Integer> storageRange, IntPredicate playerSlots, boolean toStorage, boolean matchingOnly, boolean onePerSource) implements Request {
        public Transfer(@Nullable List<Integer> storageRange, IntPredicate playerSlots, boolean toStorage, boolean matchingOnly, boolean onePerSource);
    }
}
```

## DesktopTransferDecision

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopTransferDecision.java).

```java
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
public final class DesktopTransferDecision {
    public enum Status {
        UNSUPPORTED, DENIED, ALLOWED
    }
    public static DesktopTransferDecision unsupported();
    public static DesktopTransferDecision denied(String reason);
    public static DesktopTransferDecision allowed( List<DesktopTransferRequirement> requirements, List<Integer> destinationSlots, int maximumCrafts );
    public Status status();
    public List<DesktopTransferRequirement> requirements();
    public List<Integer> destinationSlots();
    public int maximumCrafts();
    public String reason();
    public boolean supported();
    public boolean allowed();
}
```

## DesktopTransferHandler

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopTransferHandler.java).

```java
import net.minecraft.world.inventory.AbstractContainerMenu;
public interface DesktopTransferHandler<T extends AbstractContainerMenu, S> extends DesktopServerWindowHandler<T, S> {
    DesktopTransferDecision validateTransfer(DesktopTransferRequest<T, S> request);
}
```

## DesktopTransferRequest

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopTransferRequest.java).

```java
import java.util.Objects;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.Recipe;
public record DesktopTransferRequest<T extends AbstractContainerMenu, S>( DesktopServerSessionContext<T, S> session, Recipe<?> recipe, boolean maxTransfer ) {
    public DesktopTransferRequest( DesktopServerSessionContext<T, S> session, Recipe<?> recipe, boolean maxTransfer );
}
```

## DesktopTransferRequirement

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopTransferRequirement.java).

```java
import java.util.List;
import net.minecraft.world.item.ItemStack;
public record DesktopTransferRequirement(int targetSlotId, int count, List<ItemStack> alternatives) {
    public DesktopTransferRequirement(int targetSlotId, int count, List<ItemStack> alternatives);
    @Override public List<ItemStack> alternatives();
}
```

## DesktopTypedServerPayloadHandler

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopTypedServerPayloadHandler.java).

```java
import net.minecraft.world.inventory.AbstractContainerMenu;
public interface DesktopTypedServerPayloadHandler<T extends AbstractContainerMenu, P> {
    void handle(DesktopServerPayloadContext<T> context, P payload);
}
```

## RecipeShelf

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/extractor-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeShelf.java).

```java
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess.Edge;
import java.util.List;
import net.minecraft.network.chat.Component;
public interface RecipeShelf {
    record Box(int x, int y, int width, int height) {
        public static final Box EMPTY = new Box(0, 0, 0, 0);
        public boolean has(double px, double py);
        public int right();
        public int bottom();
    }
    enum Action {
        BOOKMARKS, HISTORY, SETTINGS, MODE, TREE, ADD_FAVORITE, CRAFTABLES
    }
    record Tool(Action action, Box box, Edge edge) {
    }
    record Layout(Box grid, Box previous, Box next, int labelY, Box search, List<Tool> tools) {
        public Tool toolAt(double x, double y);
    }
    int preferredWidth(int screenWidth);
    Layout layout(Edge edge, boolean catalog, Box area, boolean empty);
    interface Paging {
        int page();
        int pages();
        void step(int delta);
    }
    default boolean renderHeader(Layout layout, Paging paging, GuiGraphicsExtractor graphics, int mouseX, int mouseY);
    void render(Tool tool, GuiGraphicsExtractor graphics, int mouseX, int mouseY);
    void press(Tool tool, int button);
    Component tooltip(Tool tool);
    default List<RecipeBrowserEntry> entries(RecipeBrowserAccess browser, RecipeBrowserTab tab, Edge edge);
    default void searchFocused();
    default RecipeBrowserEntry panelEntry(Edge edge, double x, double y);
    default boolean captures(Edge edge, double x, double y);
    default void panelClick(double x, double y, int button);
    default void panelScroll(double x, double y, double dx, double dy);
    default void reset();
}
```

## DesktopClientApi

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopClientApi.java).

```java
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import com.salts_inventory_update.api.integration.DesktopSubscription;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
public final class DesktopClientApi {
    public static DesktopNativePayload routeNativePayload( net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> owner, Identifier channel, byte[] data);
    public static DesktopNativePayload routeNativePacket(Identifier channel, java.util.function.Supplier<byte[]> encoder);
    public static @Nullable AbstractContainerMenu findHostedMenu(int containerId, MenuType<?> expectedType);
    public static synchronized <T extends AbstractContainerMenu> void registerNativeScreen(MenuType<T> type,NativeScreenFactory<T> factory);
    ) public static net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> createNativeScreen( AbstractContainerMenu menu,net.minecraft.world.entity.player.Inventory inventory,net.minecraft.network.chat.Component title);
    @FunctionalInterface public interface NativeScreenFactory<T extends AbstractContainerMenu> {
        net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> create(T menu,net.minecraft.world.entity.player.Inventory inventory, net.minecraft.network.chat.Component title);
    }
    public static synchronized void registerBuiltinMerchant(MenuType<?> type);
    public static void registerNativeMatcher(Identifier id, int priority, Set<MenuType<?>> menuTypes, DesktopWindowMatcher matcher, java.util.function.Function<DesktopWindowLookupContext, DesktopNativeTemplate<?, ?>> factory);
    public static List<String> nativeTemplateMenuIds();
    public static void setWorkspaceHost(DesktopWorkspaceHost host);
    public static DesktopWorkspaceHost workspaceHost();
    public static void openPlayerWorkspace();
    public static DesktopSubscription onClientTick(java.util.function.Consumer<net.minecraft.client.Minecraft> action);
    public static java.util.Optional<DesktopWorkspace> currentWorkspace();
    public static void registerBuiltinAttachment(Identifier id, DesktopWorkspaceWindow.Kind kind, java.util.function.Supplier<? extends DesktopBuiltinAttachment> factory);
    public static synchronized void registerBuiltinAttachment(Identifier id, DesktopWorkspaceWindow.Kind kind, @Nullable Predicate<AbstractContainerMenu> accepts, java.util.function.Supplier<? extends DesktopBuiltinAttachment> factory);
    public static List<DesktopBuiltinAttachment> createBuiltinAttachments(DesktopWorkspaceWindow.Kind kind, @Nullable AbstractContainerMenu menu);
    public static boolean canDispatchOptimisticMutationNow();
    public static net.minecraft.client.gui.screens.Screen createConfigScreen(net.minecraft.client.gui.screens.Screen parent);
    public static DesktopSubscription onClientStarted(java.util.function.Consumer<net.minecraft.client.Minecraft> action);
    public static synchronized void registerHelpPage(Identifier id, DesktopHelpPage page);
    public static synchronized List<DesktopHelpPage> helpPages();
    public static synchronized <T extends AbstractContainerMenu> void registerEmbeddedSession( net.minecraft.world.inventory.MenuType<T> type, DesktopEmbeddedSessionHandler<T> handler);
    public static synchronized DesktopEmbeddedSessionHandler<?> embeddedSessionHandler(AbstractContainerMenu menu);
    public static synchronized void registerGeometryResetPolicy(Identifier id, java.util.function.Predicate<java.util.UUID> allowsReset);
    public static boolean allowsGeometryReset(java.util.UUID instanceId);
    public static boolean isDesktopAvailable();
    public static <T extends AbstractContainerMenu, S> void registerWindow(MenuType<T> menuType, DesktopWindowDefinition<T, S> definition);
    public static <T extends AbstractContainerMenu, S> void replaceWindow(MenuType<T> menuType, DesktopWindowDefinition<T, S> definition);
    public static void registerMatcher(Identifier id, int priority, Set<MenuType<?>> menuTypes, DesktopWindowMatcher matcher, DesktopWindowDefinitionFactory factory);
    public static @Nullable DesktopWindowDefinition<?, ?> findDefinition(DesktopWindowLookupContext context);
    public static List<String> supportedMenuIds();
    public static synchronized <M, S> void registerView(Identifier id, Class<M> modelType, DesktopWindowDefinition<M, S> definition);
    ) public static java.util.Optional<DesktopWindowHandle> openView(Identifier id, String instanceKey, Object model, net.minecraft.network.chat.Component title);
}
```

## DesktopContextualMenu

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopContextualMenu.java).

```java
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
public record DesktopContextualMenu(Kind kind, List<Category> categories, List<Recipe> recipes, List<Tab> tabs, Station station) {
    public static final DesktopContextualMenu NONE = new DesktopContextualMenu(Kind.NONE, List.of(), List.of(), List.of());
    public DesktopContextualMenu(Kind kind, List<Category> categories, List<Recipe> recipes, List<Tab> tabs);
    public DesktopContextualMenu(Kind kind, List<Category> categories, List<Recipe> recipes, List<Tab> tabs, Station station);
    public enum Kind {
        NONE, CRAFTING, COOKING, CREATIVE
    }
    public record Station(int gridWidth, int gridHeight, ItemStack input, ItemStack fuel, ItemStack output, float burnProgress, float litProgress) {
        public static final Station NONE = new Station(0, 0, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, 0, 0);
        public Station(int gridWidth, int gridHeight, ItemStack input, ItemStack fuel, ItemStack output, float burnProgress, float litProgress);
        @Override public ItemStack input();
        @Override public ItemStack fuel();
        @Override public ItemStack output();
    }
    public record Category(Identifier id, String title, ItemStack icon) {
        public Category(Identifier id, String title, ItemStack icon);
        @Override public ItemStack icon();
    }
    public record Ingredient(List<ItemStack> alternatives, int required, int available) {
        public Ingredient(List<ItemStack> alternatives, int required, int available);
        @Override public List<ItemStack> alternatives();
    }
    public record Recipe(RecipeDisplayId id, Identifier category, ItemStack output, int gridWidth, int gridHeight, List<Ingredient> grid, List<Ingredient> requirements, boolean craftable) {
        public Recipe(RecipeDisplayId id, Identifier category, ItemStack output, int gridWidth, int gridHeight, List<Ingredient> grid, List<Ingredient> requirements, boolean craftable);
        @Override public ItemStack output();
    }
    public record Tab(Identifier id, String title, ItemStack icon, boolean selected) {
        public Tab(Identifier id, String title, ItemStack icon, boolean selected);
        @Override public ItemStack icon();
    }
}
```

## DesktopEmbeddedSession

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopEmbeddedSession.java).

```java
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.resources.Identifier;
public interface DesktopEmbeddedSession<T extends AbstractContainerMenu> {
    T menu();
    int sessionId();
    boolean isOpen();
    void close();
    boolean sendPayload(Identifier channel, byte[] data);
}
```

## DesktopEmbeddedSessionHandler

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopEmbeddedSessionHandler.java).

```java
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.resources.Identifier;
public interface DesktopEmbeddedSessionHandler<T extends AbstractContainerMenu> {
    boolean opened(DesktopEmbeddedSession<T> session);
    default void closed(int sessionId);
    default void customPayload(DesktopEmbeddedSession<T> session, Identifier channel, byte[] data);
}
```

## DesktopNativePicture

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativePicture.java).

```java
import net.minecraft.client.gui.navigation.ScreenRectangle;
public interface DesktopNativePicture<T> {
    default ScreenRectangle desktopPictureBounds(ScreenRectangle raw);
    T moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor);
}
```

## DesktopThemeAssets

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopThemeAssets.java).

```java
import net.minecraft.resources.Identifier;
public final class DesktopThemeAssets {
    public static final Identifier WINDOW = texture("window.png");
    public static final Identifier CONTAINER_WIDGETS = texture("container_widgets.png");
    public static final Identifier SCROLLBAR_BACKGROUND = texture("scroll_bar_behind.png");
    public static final Identifier SEARCH_BAR = texture("search_bar.png");
}
```

## DesktopWindowDefinition

`com.salts_inventory_update.api.client.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopWindowDefinition.java).

```java
import org.jspecify.annotations.Nullable;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
public interface DesktopWindowDefinition<T, S> {
    default boolean managementControlAllowed(DesktopWindowContext<T,S> context, DesktopWindowControl control);
    default @Nullable DesktopWindowAttachment attachment(DesktopWindowContext<T, S> context);
    default java.util.List<DesktopScrollRegion> controllerScrollRegions(DesktopWindowContext<T, S> context);
    default java.util.List<DesktopWindowBounds> textInputBounds(DesktopWindowContext<T,S> context);
    default java.util.List<DesktopSurfaceControl> managementControls(DesktopWindowContext<T, S> context);
    default void renderManagementControls(DesktopRenderContext<T, S> context, java.util.List<DesktopControlState> controls);
    default java.util.List<DesktopPopup> popups(DesktopWindowContext<T, S> context);
    default boolean dismissPopup(DesktopWindowContext<T, S> context, String id, DesktopPopup.Dismissal reason);
    default void gestureChanged(DesktopWindowContext<T, S> context, DesktopGestureEvent event);
    default boolean focusNext(DesktopWindowContext<T, S> context, boolean forward);
    default void narrate(DesktopWindowContext<T, S> context, net.minecraft.client.gui.narration.NarrationElementOutput output);
    default @Nullable DesktopWindowDecoration<T, S> decoration(DesktopWindowContext<T, S> context);
    default DesktopWindowSurface surface(DesktopWindowContext<T, S> context);
    default void prepareLayout(DesktopWindowContext<T, S> context);
    default void windowStateChanged(DesktopWindowContext<T, S> context, DesktopWindowState state);
    default String layoutRevision(DesktopWindowContext<T, S> context);
    default void environmentChanged(DesktopWindowContext<T, S> context, DesktopWindowEnvironment environment);
    default void surfaceUnavailable(DesktopWindowContext<T, S> context);
    default @Nullable S createState(DesktopWindowSetupContext<T> context);
    default void loadLocalState(DesktopWindowContext<T, S> context, CompoundTag tag);
    default void saveLocalState(DesktopWindowContext<T, S> context, CompoundTag tag);
    default Component title(DesktopWindowContext<T, S> context);
    default DesktopWindowSize defaultSize(DesktopWindowSetupContext<T> context);
    default DesktopWindowSize minSize(DesktopWindowContext<T, S> context);
    default @Nullable DesktopWindowSize maxSize(DesktopWindowContext<T, S> context);
    default DesktopResizePolicy resizePolicy(DesktopWindowContext<T, S> context);
    default @Nullable DesktopWindowSize snapSize(DesktopWindowContext<T, S> context);
    default void opened(DesktopWindowContext<T, S> context);
    default void closed(DesktopWindowContext<T, S> context);
    default void moved(DesktopWindowContext<T, S> context);
    default void resized(DesktopWindowContext<T, S> context);
    default void keyboardFocusChanged(DesktopWindowContext<T, S> context, boolean focused);
    default DesktopWindowOptions options(DesktopWindowContext<T, S> context);
    default boolean modal(DesktopWindowContext<T, S> context);
    default void renderOverlay(DesktopRenderContext<T, S> context);
    default void focusChanged(DesktopWindowContext<T, S> context, boolean focused);
    default void tick(DesktopWindowContext<T, S> context);
    default void render(DesktopRenderContext<T, S> context);
    default @Nullable RecipeBookComponent<?> createRecipeBook(DesktopWindowContext<T, S> context);
    default @Nullable DesktopSlotHit slotAt(DesktopSlotContext<T, S> context, double mouseX, double mouseY);
    default void mouseMoved(DesktopInputContext<T, S> context, double mouseX, double mouseY);
    default boolean mouseClicked(DesktopInputContext<T, S> context, MouseButtonEvent event, boolean doubleClick);
    default boolean mouseReleased(DesktopInputContext<T, S> context, MouseButtonEvent event);
    default boolean mouseDragged(DesktopInputContext<T, S> context, MouseButtonEvent event, double dx, double dy);
    default boolean mouseScrolled(DesktopInputContext<T, S> context, double mouseX, double mouseY, double scrollX, double scrollY);
    default boolean keyPressed(DesktopInputContext<T, S> context, KeyEvent event);
    default boolean keyReleased(DesktopInputContext<T, S> context, KeyEvent event);
    default boolean charTyped(DesktopInputContext<T, S> context, CharacterEvent event);
    default boolean wantsTextInput(DesktopWindowContext<T, S> context);
    default boolean appendTooltip(DesktopRenderContext<T, S> context, int mouseX, int mouseY);
    default void customPayload(DesktopWindowContext<T, S> context, Identifier channel, byte[] data);
}
```

## DesktopServerApi

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopServerApi.java).

```java
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import net.minecraft.resources.Identifier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
public final class DesktopServerApi {
    public static synchronized void registerPlayerPayload(Identifier channel, BiConsumer<ServerPlayer, byte[]> action);
    public static synchronized @Nullable BiConsumer<ServerPlayer, byte[]> findPlayerPayload(Identifier channel);
    public static synchronized void registerStorageAction(Identifier channel, DesktopStorageAction resolver);
    public static synchronized @Nullable DesktopStorageAction findStorageAction(Identifier channel);
    public static synchronized <T extends AbstractContainerMenu, S> void registerWindow( MenuType<T> menuType, DesktopServerWindowHandler<T, S> handler );
    public static synchronized <T extends AbstractContainerMenu, S> void replaceWindow( MenuType<T> menuType, DesktopServerWindowHandler<T, S> handler );
    public static synchronized <T extends AbstractContainerMenu> void registerPayload( MenuType<T> menuType, Identifier channel, DesktopServerPayloadHandler<T> handler );
    public static synchronized <T extends AbstractContainerMenu> void registerNativePayload( MenuType<T> menuType, Identifier channel, DesktopServerPayloadHandler<T> handler );
    public static synchronized <T extends AbstractContainerMenu, P> void registerPayload( MenuType<T> menuType, Identifier channel, StreamCodec<? super RegistryFriendlyByteBuf, P> codec, DesktopTypedServerPayloadHandler<T, P> handler );
    @SuppressWarnings("unchecked") public static synchronized @Nullable DesktopServerPayloadHandler<AbstractContainerMenu> findPayloadHandler(MenuType<?> menuType, Identifier channel);
    @SuppressWarnings("unchecked") public static synchronized @Nullable DesktopServerWindowHandler<AbstractContainerMenu, Object> findWindowHandler(MenuType<?> menuType);
    public static synchronized <T extends AbstractContainerMenu> void registerOpeningData(MenuType<T> type, OpeningDataWriter<T> writer);
    @SuppressWarnings("unchecked") public static synchronized @Nullable OpeningDataWriter<AbstractContainerMenu> findOpeningDataWriter(MenuType<?> type);
    @FunctionalInterface public interface OpeningDataWriter<T extends AbstractContainerMenu> {
        void write(net.minecraft.server.level.ServerPlayer player, T menu, net.minecraft.network.RegistryFriendlyByteBuf buffer);
    }
    public static boolean supportsWindow(net.minecraft.server.level.ServerPlayer player, AbstractContainerMenu menu);
    public static synchronized boolean hasWindowSupport(MenuType<?> menuType);
}
```

## DesktopServerPayloadContext

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopServerPayloadContext.java).

```java
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
public interface DesktopServerPayloadContext<T extends AbstractContainerMenu> extends DesktopServerSessionContext<T, Object> {
    Identifier channel();
    byte[] data();
    boolean pickupCraftingResult(int slotIndex);
    void withNativeCursor(Runnable receiver);
    default void reject(String reason);
}
```

## DesktopServerSessionContext

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopServerSessionContext.java).

```java
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
public interface DesktopServerSessionContext<T extends AbstractContainerMenu, S> {
    ServerPlayer player();
    T menu();
    int sessionId();
    String sourceKey();
    boolean visible();
    default boolean individualClose();
    S state();
    void sendToClient(Identifier channel, byte[] data);
    default <P> void sendToClient(Identifier channel, P payload, StreamCodec<? super RegistryFriendlyByteBuf, P> codec);
    java.util.Optional<DesktopCompanionLease> acquireCompanion(DesktopCompanionSpec spec);
    net.minecraft.world.item.ItemStack carriedStack();
    void setCarriedStack(net.minecraft.world.item.ItemStack stack);
    void broadcastChanges();
}
```

## DesktopSessions

`com.salts_inventory_update.api.server.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/identifier-shared/src/main/java/com/salts_inventory_update/api/server/desktop/DesktopSessions.java).

```java
import java.util.OptionalInt;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
public final class DesktopSessions {
    public static boolean shouldCapture(ServerPlayer player);
    public static @Nullable OptionalInt openMenuSession(ServerPlayer player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> openingData);
    public static void withSessionTransition(ServerPlayer player, int sessionId, Runnable action);
    public static java.util.Optional<AbstractContainerMenu> activeNetworkMenu(ServerPlayer player);
    public static int activeNetworkSessionId(ServerPlayer player);
    public static boolean hasActiveSessionTransition(ServerPlayer player);
    public static boolean hasOpenSessionMatching(Player player, Predicate<AbstractContainerMenu> predicate);
    public static String blockSourceKey(ServerPlayer player, BlockPos position);
    public static boolean sendSessionPayload(ServerPlayer player, int sessionId, Identifier channel, byte[] data);
}
```

## RecipeBrowserTransferSlot

`com.salts_inventory_update.api.client.recipebrowser`. Native 26.3; available with the version-specific types described above. [Source](../../versions/modern-shared/src/main/java/com/salts_inventory_update/api/client/recipebrowser/RecipeBrowserTransferSlot.java).

```java
import java.util.List;
import net.minecraft.world.item.ItemStack;
public record RecipeBrowserTransferSlot(int inputIndex, int targetSlotId, List<ItemStack> alternatives) {
    public RecipeBrowserTransferSlot(int inputIndex, int targetSlotId, List<ItemStack> alternatives);
}
```

## DesktopPayloadCodecs

`com.salts_inventory_update.api.desktop`. Native 26.3; available with the version-specific types described above. [Source](../../versions/modern-shared/src/main/java/com/salts_inventory_update/api/desktop/DesktopPayloadCodecs.java).

```java
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
public final class DesktopPayloadCodecs {
    public static RegistryFriendlyByteBuf wrap(ByteBuf bytes, RegistryAccess registries);
    public static <P> byte[] encode(RegistryAccess registryAccess, StreamCodec<? super RegistryFriendlyByteBuf, P> codec, P payload);
    public static <P> P decode(RegistryAccess registryAccess, StreamCodec<? super RegistryFriendlyByteBuf, P> codec, byte[] data);
}
```
