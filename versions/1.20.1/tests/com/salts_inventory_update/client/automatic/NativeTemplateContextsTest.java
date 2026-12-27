package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.*;
import java.lang.reflect.Proxy;
import java.util.*;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserGhostTargets.Drag;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserGhostTargets.Target;
import net.minecraft.world.inventory.Slot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import static org.junit.jupiter.api.Assertions.*;

class NativeTemplateContextsTest {
    @Test void playerScrollTargetsTheSelectedMenuOrTheOnlyVisibleMenu() {
        var one = List.of("grid", "inventory", "hidden", "companion");
        var two = List.of("grid", "inventory", "chest");
        var live = Set.of("grid", "chest");
        assertEquals("grid", NativeInventoryInput.target(one, "inventory", "inventory"::equals, live::contains));
        assertEquals("grid", NativeInventoryInput.target(two, "grid", "inventory"::equals, live::contains));
        assertEquals("chest", NativeInventoryInput.target(two, "chest", "inventory"::equals, live::contains));
        assertNull(NativeInventoryInput.target(two, "inventory", "inventory"::equals, live::contains));
        assertNull(NativeInventoryInput.target(two, null, "inventory"::equals, live::contains));
        assertNull(NativeInventoryInput.target(one, "other", "inventory"::equals, live::contains));
        assertNull(NativeInventoryInput.target(List.of("inventory"), null, "inventory"::equals, live::contains));
    }

    @Test void playerScrollRequiresOccupiedUnlockedStorageOrHotbar() {
        for (int slot : new int[]{0, 8, 9, 35}) {
            assertTrue(NativeInventoryInput.eligible(slot, true, true, false));
            assertFalse(NativeInventoryInput.eligible(slot, true, true, true));
            assertFalse(NativeInventoryInput.eligible(slot, false, true, false));
            assertFalse(NativeInventoryInput.eligible(slot, true, false, false));
        }
        for (int slot : new int[]{-1, 36, 40}) assertFalse(NativeInventoryInput.eligible(slot, true, true, false));
    }

    @Test void nativeActionsRejectStaleHiddenAndReentrantTargetsAndReleaseFailedCallbacks() {
        var owner = new Object();
        assertTrue(NativeTemplateContexts.canOpenDialog(owner, owner, true, true));
        assertFalse(NativeTemplateContexts.canOpenDialog(owner, new Object(), true, true));
        assertFalse(NativeTemplateContexts.canOpenDialog(owner, owner, false, true));
        assertFalse(NativeTemplateContexts.canOpenDialog(owner, owner, true, false));
        var frame = new AutomaticNativeScope.Frame(null, null, null, null, null, 0, 0);
        assertTrue(NativeTemplateContexts.invokeAction(frame, screen -> {
            assertSame(frame, AutomaticNativeScope.current());
            assertFalse(NativeTemplateContexts.invokeAction(frame, nested -> fail("nested input")));
        }));
        assertNull(AutomaticNativeScope.current());
        assertThrows(IllegalStateException.class, () ->
                NativeTemplateContexts.invokeAction(frame, screen -> { throw new IllegalStateException(); }));
        assertNull(AutomaticNativeScope.current());
    }

    @Test void catalogSampleRequiresMeaningfulMovementAndAVisibleTarget() {
        assertFalse(NativeIngredientDrag.beyondClick(4, 0));
        assertFalse(NativeIngredientDrag.beyondClick(-2, 2));
        assertTrue(NativeIngredientDrag.beyondClick(3, -3));
        var target = new com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserGhostTargets.Target(
                new DesktopWindowBounds(30, 41, 16, 16), true);
        assertSame(target, NativeIngredientDrag.findTarget(List.of(target), 30, 41));
        assertSame(target, NativeIngredientDrag.findTarget(List.of(target), 45.9, 56.9));
        assertNull(NativeIngredientDrag.findTarget(List.of(target), 46, 41));
        assertNull(NativeIngredientDrag.findTarget(List.of(target), 30, 57));
        assertNull(NativeIngredientDrag.findTarget(List.of(), 30, 41));
    }

    @Test void sampleWidgetsMustOptInAndFitAnInteractiveRegionWithoutRealSlots() {
        var cell = new DesktopWindowBounds(5, 18, 18, 18);
        class Geometry implements DesktopNativeSlotGeometry {
            public DesktopWindowBounds desktopSlotBounds(int id, DesktopWindowBounds bounds) { return bounds; }
            public int desktopSlotAt(double x, double y) { return -1; }
        }
        var filter = new Geometry() {
            @Override public boolean desktopGhostWidget(DesktopWindowBounds bounds) { return cell.equals(bounds); }
        };
        var face = new DesktopWindowBounds(3, 15, 171, 64);
        var empty = new DesktopNativeView("filter", face, face, List.of(), List.of());
        var real = new DesktopNativeView("filter", face, face,
                List.of(new DesktopNativeView.Slot(0, new DesktopWindowBounds(22, 19, 18, 18), true, true)), List.of());
        var panel = new DesktopNativeRegion("panel", face, 0, 0);
        var layout = new DesktopNativeLayout(List.of(panel), 0, 0, 0, false);
        assertTrue(NativeIngredientDrag.acceptsWidget(filter, empty, layout, "panel", cell));
        assertFalse(NativeIngredientDrag.acceptsWidget(new Geometry(), empty, layout, "panel", cell));
        assertFalse(NativeIngredientDrag.acceptsWidget(filter, real, layout, "panel", cell));
        assertFalse(NativeIngredientDrag.acceptsWidget(filter, empty, layout, "other", cell));
        assertFalse(NativeIngredientDrag.acceptsWidget(filter, empty, layout, "panel", new DesktopWindowBounds(6, 18, 18, 18)));
        for (var excluded : List.of(panel.cut(new DesktopWindowBounds(5, 18, 1, 1)),
                new DesktopNativeRegion("panel", face, 0, 0, false, List.of()))) {
            var hidden = new DesktopNativeLayout(List.of(excluded), 0, 0, 0, false);
            assertFalse(NativeIngredientDrag.acceptsWidget(filter, empty, hidden, "panel", cell));
        }
    }

    @BeforeAll static void bootstrap(){net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();}
    @Test void physicalSamplesRequireAnOptedInHandlerAndItsExactLiveCell() {
        var store = new net.minecraft.world.SimpleContainer(2);
        var menu = new net.minecraft.world.inventory.AbstractContainerMenu(net.minecraft.world.inventory.MenuType.CRAFTING, 1) {
            final Slot input = addSlot(new Slot(store, 0, 4, 7));
            final Slot other = addSlot(new Slot(store, 1, 22, 7));
            @Override public boolean stillValid(net.minecraft.world.entity.player.Player player) { return true; }
            @Override public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int slot) {
                throw new AssertionError("A sample must never move a stack");
            }
        };
        var sample = new Target(new DesktopWindowBounds(34, 57, 16, 16), true);
        var neighbor = new Target(new DesktopWindowBounds(52, 57, 16, 16), true);
        class Provider implements Drag {
            @Override public List<Target> targets() { return List.of(sample, neighbor); }
            @Override public void accept(Target target) { throw new AssertionError("A query cannot accept"); }
            @Override public void close() {}
        }
        var lock = new Provider() {
            @Override public boolean supportsSlotSample(Target target, Slot slot) { return slot == menu.input; }
        };
        assertFalse(NativeIngredientDrag.acceptsSlot(menu, menu.input, new Provider(), sample, 30, 50));
        assertTrue(NativeIngredientDrag.acceptsSlot(menu, menu.input, lock, sample, 30, 50));
        assertFalse(NativeIngredientDrag.acceptsSlot(menu, menu.other, lock, neighbor, 30, 50));
        assertFalse(NativeIngredientDrag.acceptsSlot(menu, menu.input, lock, neighbor, 30, 50));
        assertFalse(NativeIngredientDrag.acceptsSlot(menu, menu.input, lock, sample, 31, 50));
        assertFalse(NativeIngredientDrag.acceptsSlot(menu, menu.input, lock,
                new Target(new DesktopWindowBounds(34, 57, 18, 16), true), 30, 50));
        menu.slots.set(0, new Slot(store, 0, 4, 7));
        assertFalse(NativeIngredientDrag.acceptsSlot(menu, menu.input, lock, sample, 30, 50));
    }

    @Test void legacyPayloadOnlyClaimsMatchingNativeInputAndDoesNotReplayRejectedMessages() {
        var channel = new net.minecraft.resources.ResourceLocation("test", "legacy");
        var data = new byte[]{42};
        var sent = new java.util.concurrent.atomic.AtomicInteger();
        var model = new net.minecraft.world.inventory.AbstractContainerMenu(net.minecraft.world.inventory.MenuType.CRAFTING, 1) {
            @Override public boolean stillValid(net.minecraft.world.entity.player.Player player) { return true; }
            @Override public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int slot) {
                return net.minecraft.world.item.ItemStack.EMPTY;
            }
        };
        var open = (DesktopWindowHandle) Proxy.newProxyInstance(DesktopWindowHandle.class.getClassLoader(),
                new Class<?>[]{DesktopWindowHandle.class}, (proxy, method, args) -> {
                    if (method.getName().equals("isOpen")) return true;
                    throw new AssertionError("Unexpected handle callback " + method);
                });
        var input = (DesktopInputContext<?, ?>) Proxy.newProxyInstance(DesktopInputContext.class.getClassLoader(),
                new Class<?>[]{DesktopInputContext.class, DesktopRenderContext.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "model" -> model;
                    case "windowHandle" -> open;
                    case "sendPayload" -> {
                        assertSame(channel, args[0]);
                        assertSame(data, args[1]);
                        sent.incrementAndGet();
                        yield false;
                    }
                    default -> throw new AssertionError("Unexpected callback " + method);
                });
        java.util.function.Supplier<byte[]> unexpected = () -> { throw new AssertionError("Encoded outside input"); };
        assertFalse(DesktopClientApi.sendNativePayload(model.getClass(), channel, unexpected));
        var render = new AutomaticNativeScope.Frame(null, null, (DesktopRenderContext<?, ?>) input, input, null, 0, 0);
        AutomaticNativeScope.call(render, () -> {
            assertFalse(DesktopClientApi.sendNativePayload(model.getClass(), channel, unexpected));
            return null;
        });
        var click = new AutomaticNativeScope.Frame(null, null, null, input, null, 0, 0);
        AutomaticNativeScope.call(click, () -> {
            assertFalse(DesktopClientApi.sendNativePayload(net.minecraft.world.inventory.ChestMenu.class, channel, unexpected));
            assertTrue(DesktopClientApi.sendNativePayload(model.getClass(), channel, () -> data));
            return null;
        });
        assertEquals(1, sent.get());
    }

    @Test void nativeSourceMappingIsAvailableWithoutLeakingOrReflectingTheHostState() {
        var parent=(DesktopWindowContext<?,?>)Proxy.newProxyInstance(DesktopWindowContext.class.getClassLoader(),
            new Class<?>[]{DesktopWindowContext.class},(p,m,args)->{throw new AssertionError("Unexpected parent reflection: "+m);});
        var view=new DesktopNativeView("screen",new DesktopWindowBounds(0,0,176,166),new DesktopWindowBounds(7,16,162,56),List.of(),List.of());
        Object consumerState=new Object();
        DesktopNativeContext<?,?> context=NativeTemplateContexts.view(parent,consumerState,view,
            (x,y)->Optional.of(new DesktopNativeLayout.Point("pager",x-200,y+40)));
        assertSame(consumerState,context.state());assertSame(view,context.nativeView());
        assertFalse(context.runNativeAction(screen -> fail("No input owner")));
        var source=context.nativeSourceAt(215,10).orElseThrow();
        assertEquals(15,source.x());assertEquals(50,source.y());assertEquals("pager",source.regionId());
    }
}
