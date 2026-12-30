package com.salts_inventory_update.client;

import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopRecipeBookButtons;
import com.salts_inventory_update.api.client.desktop.DesktopSlotHit;
import com.salts_inventory_update.api.client.desktop.DesktopWindowDefinition;
import com.salts_inventory_update.api.client.desktop.DesktopWindowLookupContext;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopItemInspector;
import com.salts_inventory_update.internal.desktop.ItemInspections;
import com.salts_inventory_update.api.desktop.DesktopItemSelection;
import com.salts_inventory_update.internal.desktop.ItemSelections;
import com.salts_inventory_update.api.server.desktop.DesktopTransferDecision;
import com.salts_inventory_update.api.server.desktop.DesktopTransferHandler;
import com.salts_inventory_update.internal.desktop.DesktopResultSnapshots;
import com.salts_inventory_update.internal.desktop.DesktopResultSlots;
import com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import com.salts_inventory_update.internal.desktop.DesktopSortSlots;
import com.salts_inventory_update.internal.desktop.RecipeSourcePool;
import com.salts_inventory_update.network.DesktopPackets.DesktopHelloPayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopModePayload;
import com.salts_inventory_update.network.DesktopPackets.DesktopOpenSessionPayload;
import com.salts_inventory_update.protocol.DesktopProtocol;
import com.salts_inventory_update.server.DesktopContainerSessions;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Exercises the shipped API, capture gate and packet codecs on each real mapped game runtime. */
final class DesktopApiContractTest {

    @BeforeAll static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        com.salts_inventory_update.functionaltest.HeadlessItemDefaults.bindStackCapacity();
    }

    @Test void detachedHudCannotBeQueriedOnAnInactiveDesktop() throws Exception {
        com.salts_inventory_update.api.client.desktop.DesktopHudView screen =
                HeadlessFixtures.uninitialized(InventoryDesktopScreen.class);
        assertNull(screen.desktopHudLayout());
    }

    @Test void nativeWidgetSnapshotsAcceptIconButtonsAndDetachMutableLabels() {
        var bounds = new DesktopWindowBounds(3, 5, 10, 12);
        var icon = new DesktopNativeView.Widget("icon", "button", null, bounds, true, true);
        assertEquals("", icon.label().getString());
        assertEquals(bounds, icon.bounds());

        var message = Component.literal("Sort");
        var button = new DesktopNativeView.Widget("sort", "button", message, bounds, true, true);
        assertNotSame(message, button.label());
        message.append(" by quantity");
        assertEquals("Sort", button.label().getString());
    }

    @Test void hostedMenuLookupRejectsPlayerUnknownAndMissingTypes() throws Exception {
        var type = menuType("addressed_native_updates");
        assertNull(DesktopClientApi.findHostedMenu(0, type));
        assertNull(DesktopClientApi.findHostedMenu(-1, type));
        assertNull(DesktopClientApi.findHostedMenu(7, type));
        assertThrows(NullPointerException.class, () -> DesktopClientApi.findHostedMenu(7, null));
    }

    @Test void resultSnapshotsRequireAnExactRegistrationAndPreserveTheSlot() throws Exception {
        class Output extends Slot {
            Output(net.minecraft.world.Container container) { super(container, 0, 0, 0); }
            @Override public void set(ItemStack value) { /* upstream uses a separate result packet */ }
        }
        var menu = new TestMenu(menuType("result_snapshots"));
        var result = new Output(new net.minecraft.world.inventory.ResultContainer());
        var incoming = new ItemStack(net.minecraft.world.item.Items.COAL, 3);
        menu.slots.set(0, result);
        result.index = 0;
        assertThrows(IllegalArgumentException.class, () -> DesktopMenuFactories.synchronizeResult(Slot.class, 0));
        assertThrows(IllegalArgumentException.class, () -> DesktopMenuFactories.synchronizeResult(Output.class, -1));
        DesktopResultSnapshots.delta(menu, 0, incoming);
        assertFalse(result.hasItem());
        try (var scope = DesktopMenuFactories.synchronizeResult(Output.class, 0)) {
            DesktopResultSnapshots.full(menu, List.of(incoming, ItemStack.EMPTY));
            assertSame(result, menu.getSlot(0));
            incoming.shrink(1);
            assertEquals(3, result.getItem().getCount());
            DesktopResultSnapshots.delta(menu, 1, ItemStack.EMPTY);
            assertEquals(3, result.getItem().getCount());
            DesktopResultSnapshots.delta(menu, 0, ItemStack.EMPTY);
            assertFalse(result.hasItem());
            var plain = new Output(new SimpleContainer(1));
            menu.slots.set(0, plain);
            DesktopResultSnapshots.delta(menu, 0, incoming);
            assertFalse(plain.hasItem());
            var child = new Output(new net.minecraft.world.inventory.ResultContainer()) {};
            menu.slots.set(0, child);
            DesktopResultSnapshots.delta(menu, 0, incoming);
            assertFalse(child.hasItem());
        }
        menu.slots.set(0, result);
        assertThrows(IllegalStateException.class, () ->
            com.salts_inventory_update.api.integration.DesktopEnvironment.registerIntegration("result-snapshots", () -> {
                DesktopMenuFactories.synchronizeResult(Output.class, 0);
                throw new IllegalStateException("Abort registration");
            }));
        DesktopResultSnapshots.delta(menu, 0, incoming);
        assertFalse(result.hasItem());
    }

    @Test void craftingSnapshotsRequireExplicitAuthorityAndExactVanillaOwnership() throws Exception {
        var owner = HeadlessFixtures.playerWithInventory();
        var menu = owner.inventoryMenu;
        class Result extends ResultSlot {
            Result(net.minecraft.world.Container container) { super(owner, null, container, 0, 0, 0); }
            @Override public void set(ItemStack stack) { /* publisher ignores ordinary writes */ }
        }
        var result = new Result(new ResultContainer());
        result.index = 0;
        menu.slots.set(0, result);
        var incoming = new ItemStack(net.minecraft.world.item.Items.OAK_PLANKS, 4);
        assertThrows(IllegalArgumentException.class, () -> DesktopMenuBindings.registerCraftingResultSlot(ResultSlot.class));
        assertFalse(DesktopResultSlots.writeCraftingOutput(menu, result, incoming));
        try (var display = DesktopMenuFactories.synchronizeResult(Result.class, 0)) {
            DesktopResultSnapshots.delta(menu, 0, incoming);
            assertEquals(4, result.getItem().getCount());
            assertFalse(DesktopResultSlots.writeCraftingOutput(menu, result, ItemStack.EMPTY));
        }
        try (var binding = DesktopMenuBindings.registerCraftingResultSlot(Result.class)) {
            DesktopResultSnapshots.full(menu, List.of(ItemStack.EMPTY));
            assertFalse(result.hasItem());
            assertTrue(DesktopResultSlots.writeCraftingOutput(menu, result, incoming));
            incoming.shrink(2);
            assertEquals(4, result.getItem().getCount());
            assertTrue(DesktopResultSlots.writeCraftingOutput(menu, result, incoming));
            assertEquals(2, result.getItem().getCount());
            var other = new TestMenu(menuType("unrelated_result"));
            other.slots.set(0, result);
            assertFalse(DesktopResultSlots.writeCraftingOutput(other, result, ItemStack.EMPTY));
            result.index = 1;
            assertFalse(DesktopResultSlots.writeCraftingOutput(menu, result, ItemStack.EMPTY));
            result.index = 0;
            for (var invalid : List.of(new Result(new SimpleContainer(1)),
                    new Result(new ResultContainer() {}), new Result(new ResultContainer()) {})) {
                invalid.index = 0;
                menu.slots.set(0, invalid);
                assertFalse(DesktopResultSlots.writeCraftingOutput(menu, invalid, incoming));
                assertFalse(invalid.hasItem());
                assertFalse(DesktopResultSlots.writeCraftingOutput(menu, result, incoming));
            }
        }
        menu.slots.set(0, result);
        assertFalse(DesktopResultSlots.writeCraftingOutput(menu, result, ItemStack.EMPTY));
        assertThrows(IllegalStateException.class, () -> DesktopRegistrationScope.run("crafting-abort", () -> {
            DesktopMenuBindings.registerCraftingResultSlot(Result.class);
            throw new IllegalStateException("Abort registration");
        }));
        assertFalse(DesktopResultSlots.writeCraftingOutput(menu, result, ItemStack.EMPTY));
        assertEquals(2, result.getItem().getCount());
    }

    @Test void standardRecipeButtonSuppressionFollowsConfigurationAndOwnerLifetime() {
        assertFalse(DesktopRecipeBookButtons.suppressed());
        assertThrows(NullPointerException.class, () -> DesktopRecipeBookButtons.suppressWhile(null));
        var setting = new AtomicBoolean();
        try (var first = DesktopRecipeBookButtons.suppressWhile(setting::get)) {
            assertFalse(DesktopRecipeBookButtons.suppressed());
            setting.set(true);
            assertTrue(DesktopRecipeBookButtons.suppressed());
            var second = DesktopRecipeBookButtons.suppressWhile(() -> true);
            setting.set(false);
            assertTrue(DesktopRecipeBookButtons.suppressed());
            second.close();
            second.close();
            assertFalse(DesktopRecipeBookButtons.suppressed());
            setting.set(true);
        }
        assertFalse(DesktopRecipeBookButtons.suppressed());
        assertThrows(IllegalStateException.class, () ->
            com.salts_inventory_update.api.integration.DesktopEnvironment.registerIntegration("recipe-buttons", () -> {
                DesktopRecipeBookButtons.suppressWhile(() -> true);
                throw new IllegalStateException("Abort registration");
            }));
        assertFalse(DesktopRecipeBookButtons.suppressed());
    }

    @Test void selectionRequiresAnExactAdapterAndAnAuthorizedRealSlot() throws Exception {
        ServerPlayer player = HeadlessFixtures.playerWithInventory();
        player.containerMenu = player.inventoryMenu;
        var type = menuType("selection");
        var menu = new TestMenu(type);
        var tool = net.minecraft.world.item.Items.DIRT;
        var bundle = new ItemStack(net.minecraft.world.item.Items.BUNDLE);
        var slot = menu.getSlot(0);
        slot.set(new ItemStack(tool));
        menu.getSlot(1).set(new ItemStack(tool));
        var adapter = new DesktopItemSelection() {
            private int selected = -1;
            @Override public int visibleCount(ItemStack stack) { return 2; }
            @Override public int selectedIndex(Player owner, ItemStack stack) { return selected; }
            @Override public void select(Player owner, ItemStack stack, int index) { selected = index; }
        };
        assertNull(ItemSelections.find(bundle));
        assertNull(ItemSelections.authorize(player, menu, 0, slot, 1));
        var rollback = new IllegalStateException();
        assertSame(rollback, assertThrows(IllegalStateException.class, () ->
            DesktopRegistrationScope.run("selection-test", () -> {
                DesktopMenuBindings.register(type, new DesktopMenuBindings.SlotAccess() {
                    @Override public int size(AbstractContainerMenu value) { return value.slots.size(); }
                    @Override public boolean isVirtualSlot(AbstractContainerMenu value, Slot cell) { return cell.index == 1; }
                }, false);
                DesktopItemSelection.register(tool, adapter);
                assertThrows(IllegalStateException.class, () -> DesktopItemSelection.register(tool, adapter));
                assertNull(ItemSelections.find(bundle));
                assertNull(ItemSelections.authorize(player, menu, 1, menu.getSlot(1), 0));
                assertNull(ItemSelections.authorize(player, menu, 1, slot, 0));
                assertNull(ItemSelections.authorize(player, menu, -1, slot, 0));
                assertNull(ItemSelections.authorize(player, menu, 0, slot, -2));
                assertNull(ItemSelections.authorize(player, menu, 0, slot, 2));
                assertNull(ItemSelections.authorize(player, menu, 0, slot, -1));
                assertSame(adapter, ItemSelections.authorize(player, menu, 0, slot, 1));
                adapter.select(player, slot.getItem(), 1);
                assertNull(ItemSelections.authorize(player, menu, 0, slot, 1));
                assertSame(adapter, ItemSelections.authorize(player, menu, 0, slot, -1));
                slot.set(bundle);
                assertNull(ItemSelections.authorize(player, menu, 0, slot, 0));
                assertEquals(1, bundle.getCount());
                throw rollback;
            })));
        assertNull(ItemSelections.find(new ItemStack(tool)));
        assertNull(ItemSelections.find(bundle));
    }

    @Test void selectionWheelAccumulatesFractionsAndResetsOnReversal() {
        var wheel = new ItemSelections.Wheel();
        assertEquals(-1, wheel.next(0, -0.75, -1, 3));
        assertEquals(-1, wheel.next(0, 0.5, -1, 3));
        assertEquals(2, wheel.next(0, 0.5, -1, 3));
        assertEquals(0, wheel.next(0, -3, 2, 3));
        assertEquals(1, wheel.next(1, 0, 0, 3));
        assertEquals(1, wheel.next(0, 1, 1, 0));
    }

    @Test void inspectionUsesTheServerCursorAndAuthorizedMenuWithoutExposingMutableStacks() throws Exception {
        ServerPlayer player = HeadlessFixtures.playerWithInventory();
        player.containerMenu = player.inventoryMenu;
        var type = menuType("inspection");
        var menu = new TestMenu(type);
        var tool = net.minecraft.world.item.Items.COAL;
        menu.getSlot(0).set(new ItemStack(net.minecraft.world.item.Items.DIRT, 9));
        menu.getSlot(1).set(new ItemStack(net.minecraft.world.item.Items.SAND, 3));
        menu.setCarried(new ItemStack(tool));
        var requests = new java.util.ArrayList<Integer>();
        var slot = java.nio.ByteBuffer.allocate(4).putInt(0).array();
        var self = java.nio.ByteBuffer.allocate(4).putInt(-1).array();
        var rollback = new IllegalStateException();
        assertSame(rollback, assertThrows(IllegalStateException.class, () ->
            DesktopRegistrationScope.run("inspection-test", () -> {
                DesktopMenuBindings.register(type, new DesktopMenuBindings.SlotAccess() {
                    @Override public int size(AbstractContainerMenu value) { return value.slots.size(); }
                    @Override public boolean isVirtualSlot(AbstractContainerMenu value, Slot cell) { return cell.index == 1; }
                }, false);
                DesktopItemInspector.register(tool, (owner, cursor, target) -> {
                    assertSame(player, owner);
                    requests.add(target.getCount());
                    cursor.shrink(1);
                    if (!target.isEmpty()) target.shrink(1);
                });
                assertThrows(IllegalStateException.class, () ->
                    DesktopItemInspector.register(tool, (owner, cursor, target) -> fail("duplicate inspector")));
                ItemInspections.dispatch(player, menu, slot, s -> true);
                player.inventoryMenu.setCarried(new ItemStack(tool));
                ItemInspections.dispatch(player, menu, new byte[3], s -> true);
                ItemInspections.dispatch(player, menu, java.nio.ByteBuffer.allocate(4).putInt(1).array(), s -> true);
                ItemInspections.dispatch(player, menu, java.nio.ByteBuffer.allocate(4).putInt(2).array(), s -> true);
                ItemInspections.dispatch(player, menu, self, s -> true);
                ItemInspections.dispatch(player, menu, slot, s -> false);
                player.containerMenu = menu;
                ItemInspections.dispatch(player, menu, slot, s -> true);
                player.containerMenu = player.inventoryMenu;
                assertTrue(requests.isEmpty());
                ItemInspections.dispatch(player, menu, slot, s -> true);
                ItemInspections.dispatch(player, player.inventoryMenu, self, s -> true);
                assertEquals(List.of(9, 0), requests);
                assertEquals(1, player.inventoryMenu.getCarried().getCount());
                assertEquals(9, menu.getSlot(0).getItem().getCount());
                throw rollback;
            })));
        ItemInspections.dispatch(player, menu, slot, s -> true);
        assertEquals(List.of(9, 0), requests);
    }

    @Test void geometryPoliciesCanRegisterAnotherPolicyWithoutAffectingCurrentDispatch() {
        var first = BuiltInRegistries.MENU.getKey(MenuType.GENERIC_9x1);
        var second = BuiltInRegistries.MENU.getKey(MenuType.GENERIC_9x2);
        var once = new AtomicBoolean();
        var id = java.util.UUID.randomUUID();
        var rollback = new IllegalStateException();
        assertSame(rollback, assertThrows(IllegalStateException.class, () ->
            DesktopRegistrationScope.run("policy-test", () -> {
                DesktopClientApi.registerGeometryResetPolicy(first, key -> {
                    assertFalse(Thread.holdsLock(DesktopClientApi.class));
                    if (once.compareAndSet(false, true))
                        DesktopClientApi.registerGeometryResetPolicy(second, other -> !other.equals(id));
                    return true;
                });
                assertTrue(DesktopClientApi.allowsGeometryReset(id));
                assertFalse(DesktopClientApi.allowsGeometryReset(id));
                throw rollback;
            })));
        assertTrue(DesktopClientApi.allowsGeometryReset(id));
    }

    @Test void matcherPrioritySnapshotsAndAdvertisementsTrackDirectOverridesAndRollback() throws Exception {
        var type = menuType("matcher");
        var second = menuType("matcher_other");
        var menu = new TestMenu(type);
        var context = new DesktopWindowLookupContext(menu, type, net.minecraft.network.chat.Component.empty(),
            1, "fixture", 0, List.copyOf(menu.slots), 90, 90);
        var id = BuiltInRegistries.MENU.getKey(type);
        var otherId = BuiltInRegistries.MENU.getKey(second);
        var first = new DesktopNativeTemplate<TestMenu, Void>() { };
        var next = new DesktopNativeTemplate<TestMenu, Void>() { };
        var direct = new DesktopWindowDefinition<TestMenu, Void>() { };
        var once = new AtomicBoolean();
        var rollback = new IllegalStateException("rollback");
        assertSame(rollback, assertThrows(IllegalStateException.class, () ->
            DesktopRegistrationScope.run("matcher-test", () -> {
                var declared = new java.util.HashSet<MenuType<?>>(Set.of(type, second));
                DesktopClientApi.registerNativeMatcher(id, 5, declared, candidate -> {
                    if (once.compareAndSet(false, true)) DesktopClientApi.registerNativeMatcher(
                        BuiltInRegistries.MENU.getKey(MenuType.GENERIC_9x5), 10, Set.of(type), c -> true, c -> next);
                    return true;
                }, c -> first);
                declared.clear();
                DesktopClientApi.registerMatcher(otherId, 5, Set.of(type), c -> true, c -> fail("tie order"));
                assertThrows(IllegalStateException.class, () ->
                    DesktopClientApi.registerMatcher(id, 0, Set.of(second), c -> true, c -> direct));
                assertSame(first, DesktopClientApi.findDefinition(context));
                assertSame(next, DesktopClientApi.findDefinition(context));
                assertTrue(DesktopClientApi.nativeTemplateMenuIds().containsAll(List.of(id.toString(), otherId.toString())));
                assertSame(rollback, assertThrows(IllegalStateException.class, () ->
                    DesktopRegistrationScope.run("override", () -> {
                        DesktopClientApi.registerWindow(type, direct);
                        assertSame(direct, DesktopClientApi.findDefinition(context));
                        assertFalse(DesktopClientApi.nativeTemplateMenuIds().contains(id.toString()));
                        assertTrue(DesktopClientApi.supportedMenuIds().contains(id.toString()));
                        throw rollback;
                    })));
                assertSame(next, DesktopClientApi.findDefinition(context));
                assertTrue(DesktopClientApi.nativeTemplateMenuIds().contains(id.toString()));
                throw rollback;
            })));
        assertNull(DesktopClientApi.findDefinition(context));
        assertFalse(DesktopClientApi.supportedMenuIds().contains(id.toString()));
        assertFalse(DesktopClientApi.nativeTemplateMenuIds().contains(otherId.toString()));
        assertSame(rollback, assertThrows(IllegalStateException.class, () ->
            DesktopRegistrationScope.run("retry", () -> {
                DesktopClientApi.registerMatcher(id, 5, Set.of(type), c -> true, c -> direct);
                assertSame(direct, DesktopClientApi.findDefinition(context));
                throw rollback;
            })));
    }

    @Test void menuConstructionReleasesTheRegistryLockAndKeepsOpeningBytesPrivate() throws Exception {
        var type = menuType("factory");
        var menu = new TestMenu(type);
        var bytes = new byte[]{42};
        var rollback = new IllegalStateException("cleanup");
        assertSame(rollback, assertThrows(IllegalStateException.class, () ->
            DesktopRegistrationScope.run("factory", () -> {
                DesktopMenuFactories.register(type, (minecraft, player, id, data) -> {
                    assertFalse(Thread.holdsLock(DesktopMenuFactories.class));
                    data[0] = 0;
                    return menu;
                });
                assertSame(menu, DesktopMenuFactories.create(type, null, null, 1, bytes, null));
                assertEquals(42, bytes[0]);
                throw rollback;
            })));
        assertFalse(DesktopMenuFactories.hasFactory(type));
    }

    @Test void transitionFactoryReceivesOnlyTheSuppliedPredecessorAndRollsBack() throws Exception {
        var type = menuType("transition_factory");
        var previous = new TestMenu(type);
        var replacement = new TestMenu(type);
        var bytes = new byte[]{7};
        var rollback = new IllegalStateException("cleanup");
        assertSame(rollback, assertThrows(IllegalStateException.class, () ->
            DesktopRegistrationScope.run("transition_factory", () -> {
                DesktopMenuFactories.registerTransition(type, (minecraft, player, id, data, parent) -> {
                    assertFalse(Thread.holdsLock(DesktopMenuFactories.class));
                    assertEquals(7, data[0]);
                    data[0] = 0;
                    if (id == 2) assertSame(previous, parent);
                    else assertNull(parent);
                    return replacement;
                });
                assertSame(replacement, DesktopMenuFactories.create(type, null, null, 2, bytes, previous));
                assertSame(replacement, DesktopMenuFactories.create(type, null, null, 3, bytes, null));
                assertEquals(7, bytes[0]);
                throw rollback;
            })));
        assertFalse(DesktopMenuFactories.hasFactory(type));
    }

    @Test void logicalSlotTraversalResolvesSizeOnceAndPreservesSparseAdapterOrder() throws Exception {
        var type = menuType("sparse");
        var menu = new TestMenu(type);
        Slot left = menu.slots.get(0), right = menu.slots.get(1);
        assertEquals(1, DesktopMenuBindings.indexOf(menu, right));
        right.index = 0;
        assertEquals(1, DesktopMenuBindings.indexOf(menu, right), "Stale vanilla slot index");
        right.index = 1;
        var counts = new java.util.concurrent.atomic.AtomicInteger();
        DesktopMenuBindings.register(type, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu value) { counts.incrementAndGet(); return 3; }
            @Override public Slot slot(AbstractContainerMenu value, int id) {
                return switch (id) { case 0 -> right; case 2 -> left; default -> null; };
            }
        }, false);
        var snapshot = DesktopMenuBindings.all(menu);
        assertEquals(List.of(right, left), snapshot);
        assertEquals(1, counts.getAndSet(0));
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertEquals(2, DesktopMenuBindings.indexOf(menu, left));
        assertEquals(1, counts.get());
        assertEquals(-1, DesktopMenuBindings.indexOf(menu, null));

        Slot filtered = new Slot(new SimpleContainer(1), 0, 0, 0);
        var grid = SlotGridLayout.fit(54, 18, 3, 6);
        assertEquals(List.of(new DesktopSlotHit(2, 0, 0), new DesktopSlotHit(0, 36, 0)),
            grid.inventoryTargets(menu, List.of(left, filtered, right), 0, 0, 0, List.of(), 0, 0));
        assertEquals(2, InventoryDesktopScreen.SlotHit.resolve(left, 0, 0, menu, 1).slotId());
        assertNull(InventoryDesktopScreen.SlotHit.resolve(filtered, 18, 0, menu, 1));
    }

    @Test void vanillaQuickCraftUsesLogicalTargetCountOnEveryGameVersion() throws Exception {
        var menu = new TestMenu(menuType("quick_craft"));
        var carried = new ItemStack(net.minecraft.world.item.Items.SAND, 17);
        var slot = menu.slots.get(0);
        assertEquals(5, DesktopMenuBindings.quickCraftPlaceCount(menu, slot, 3, AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE, carried));
        assertEquals(1, DesktopMenuBindings.quickCraftPlaceCount(menu, slot, 3, AbstractContainerMenu.QUICKCRAFT_TYPE_GREEDY, carried));
        assertEquals(carried.getMaxStackSize(), DesktopMenuBindings.quickCraftPlaceCount(menu, slot, 3, AbstractContainerMenu.QUICKCRAFT_TYPE_CLONE, carried));
        assertEquals(0, DesktopMenuBindings.quickCraftPlaceCount(menu, slot, 0, AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE, carried));
    }

    @Test void adapterSortChecksOnlyTheCurrentRealSlot() throws Exception {
        var type = menuType("sort_adapter");
        var menu = new TestMenu(type);
        Slot virtual = menu.slots.get(0);
        Slot storage = menu.slots.get(1);
        var visits = new java.util.concurrent.atomic.AtomicInteger();
        DesktopMenuBindings.register(type, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu value) { return value.slots.size(); }
            @Override public boolean isVirtualSlot(AbstractContainerMenu value, Slot slot) { return slot == virtual; }
        }, false);
        DesktopMenuBindings.registerStorage(type, (m, s) -> { visits.incrementAndGet(); return true; });
        assertTrue(DesktopSortSlots.isStorage(menu));
        visits.set(0);
        assertFalse(DesktopSortSlots.storageSlot(menu, virtual));
        assertFalse(DesktopSortSlots.sourceSlot(menu, virtual));
        assertTrue(DesktopSortSlots.sourceSlot(menu, storage));
        assertEquals(1, visits.get(), "No full-menu scan or virtual adapter callback");
    }

    @Test void transferCapabilityRequiresAnExplicitServerHandler() throws Exception {
        Object session = HeadlessFixtures.serverSession(1, new TestMenu(menuType("transfer_opt_in")));
        Method supported = session.getClass().getDeclaredMethod(isLegacy() ? "transferSupported" : "recipeTransferSupported");
        supported.setAccessible(true);
        set(session, "serverHandler", new DesktopServerWindowHandler<TestMenu, Void>() { });
        assertEquals(false, supported.invoke(session));
        DesktopTransferHandler<TestMenu, Void> optIn = request -> DesktopTransferDecision.unsupported();
        set(session, "serverHandler", optIn);
        assertEquals(true, supported.invoke(session));
    }

    @Test void workspaceAndLifecycleChangesRollbackTogether() {
        var previous = DesktopClientApi.workspaceHost();
        var bookkeeping = new java.util.HashSet<String>();
        var invoked = new AtomicBoolean();
        assertThrows(IllegalStateException.class, () -> DesktopRegistrationScope.run("test:failed", () -> {
            DesktopClientApi.setWorkspaceHost(new com.salts_inventory_update.api.client.desktop.DesktopWorkspaceHost() {
                public boolean enabled() { return true; }
                public void opened(com.salts_inventory_update.api.client.desktop.DesktopWorkspace workspace) { }
            });
            bookkeeping.add("installed");
            com.salts_inventory_update.api.integration.DesktopEnvironment.onRegistrationRollback(bookkeeping::clear);
            DesktopClientApi.onClientTick(client -> invoked.set(true));
            DesktopClientApi.onClientStarted(client -> invoked.set(true));
            throw new IllegalStateException("abort");
        }));
        assertTrue(bookkeeping.isEmpty());
        assertSame(previous, DesktopClientApi.workspaceHost());
        com.salts_inventory_update.integration.DesktopClientEvents.STARTED.fireStartup(null);
        com.salts_inventory_update.integration.DesktopClientEvents.END_TICK.fire(null);
        assertFalse(invoked.get());
    }

    @Test void declaredRenderersAndPerInstanceEligibilityControlAutomaticCapture() throws Exception {
        MenuType<TestMenu> type = menuType("capability");
        TestMenu menu = new TestMenu(type);
        AtomicBoolean eligible = new AtomicBoolean(true);
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<TestMenu, Void>() {
            @Override public boolean supports(ServerPlayer player, TestMenu candidate) { return eligible.get(); }
        });
        Object sessions = sessions();
        set(sessions, "forcedMenuIds", Set.of());
        set(sessions, "supportedMenuIds", Set.of());
        ServerPlayer player = HeadlessFixtures.uninitialized(ServerPlayer.class);
        assertFalse(capture(player, sessions, menu), "Common registration alone keeps the original UI");
        DesktopClientApi.registerWindow(type, new DesktopWindowDefinition<TestMenu, Void>() { });
        String id = BuiltInRegistries.MENU.getKey(type).toString();
        assertTrue(DesktopClientApi.supportedMenuIds().contains(id));
        Object advertised = isLegacy() ? BuiltInRegistries.MENU.getKey(type) : id;
        set(sessions, "supportedMenuIds", Set.of(advertised));
        assertTrue(capture(player, sessions, menu));
        eligible.set(false);
        assertFalse(capture(player, sessions, menu), "A conditional layout can leave this instance on its normal UI");
        DesktopWindowDefinition<TestMenu, Void> replacement = new DesktopWindowDefinition<>() { };
        assertThrows(IllegalStateException.class, () -> DesktopClientApi.registerWindow(type, replacement));
    }

    @Test void failedProviderDoesNotAdvertiseItsPartiallyRegisteredRenderer() throws Exception {
        MenuType<TestMenu> type = menuType("rollback");
        String id = BuiltInRegistries.MENU.getKey(type).toString();
        assertThrows(IllegalStateException.class, () -> DesktopRegistrationScope.run("api_fixture", () -> {
            DesktopClientApi.registerWindow(type, new DesktopWindowDefinition<TestMenu, Void>() { });
            throw new IllegalStateException("Provider failed after registration");
        }));
        assertFalse(DesktopClientApi.supportedMenuIds().contains(id));
    }

    @Test void oneNativeQuickMoveOwnsBothSamplesAndPhysicalTransfers() throws Exception {
        var owner = HeadlessFixtures.playerWithInventory();
        var inventory = owner.getInventory();
        class SamplingMenu extends AbstractContainerMenu {
            int calls;
            boolean consume;
            SamplingMenu(MenuType<?> type) {
                super(type, 1);
                addSlot(new Slot(new SimpleContainer(10), 9, 0, 0));
                addSlot(new Slot(inventory, 9, 20, 0));
            }
            @Override public boolean stillValid(Player player) { return true; }
            @Override public ItemStack quickMoveStack(Player player, int index) {
                assertEquals(1, index);
                calls++;
                if (consume) getSlot(index).set(ItemStack.EMPTY);
                return ItemStack.EMPTY;
            }
        }
        MenuType<SamplingMenu> type = HeadlessFixtures.registerMenuType("api_fixture:native_inventory_move");
        var menu = new SamplingMenu(type);
        inventory.setItem(9, new ItemStack(net.minecraft.world.item.Items.OAK_PLANKS, 4));
        java.util.function.IntConsumer move = index -> menu.quickMoveStack(owner, index);
        assertFalse(PhysicalPlayerInventory.dispatchQuickMove(menu, inventory, 9, move));
        var enabled = new AtomicBoolean();
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<SamplingMenu, Void>() {
            @Override public boolean usesNativePlayerInventoryQuickMove(SamplingMenu candidate) {
                return candidate == menu && enabled.get();
            }
        });
        assertFalse(PhysicalPlayerInventory.dispatchQuickMove(menu, inventory, 9, move));
        enabled.set(true);
        assertFalse(PhysicalPlayerInventory.dispatchQuickMove(menu, inventory, 10, move));
        assertEquals(0, menu.calls);
        assertTrue(PhysicalPlayerInventory.dispatchQuickMove(menu, inventory, 9, move));
        assertEquals(1, menu.calls);
        assertEquals(4, inventory.getItem(9).getCount());
        menu.consume = true;
        assertTrue(PhysicalPlayerInventory.dispatchQuickMove(menu, inventory, 9, move));
        assertEquals(2, menu.calls);
        assertTrue(inventory.getItem(9).isEmpty());
    }

    @Test void customOwnershipClassifiesInventoryWrappersWithoutCoordinateAssumptions() throws Exception {
        MenuType<TestMenu> type = menuType("ownership");
        TestMenu menu = new TestMenu(type);
        Slot wrappedInventory = menu.slots.get(0);
        Slot machine = menu.slots.get(1);
        DesktopMenuBindings.register(type, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu value) { return value.slots.size(); }
            @Override public boolean isPlayerInventorySlot(AbstractContainerMenu value, Slot slot, Inventory inventory) {
                return slot == wrappedInventory;
            }
        }, false);
        Inventory inventory = HeadlessFixtures.playerWithInventory().getInventory();
        assertTrue(DesktopMenuBindings.isPlayerInventorySlot(menu, wrappedInventory, inventory));
        assertFalse(DesktopMenuBindings.isPlayerInventorySlot(menu, machine, inventory));
        Method collect = DesktopContainerSession.class.getDeclaredMethod("findContainerSlots", AbstractContainerMenu.class, Inventory.class);
        collect.setAccessible(true);
        assertEquals(List.of(machine), collect.invoke(null, menu, inventory));
    }

    @Test void helloAndModeRoundTripBothBoundedListsIndependently() throws Exception {
        var forced = List.of("api_fixture:forced");
        var supported = List.of("api_fixture:machine", "api_fixture:terminal");
        var hello = new DesktopHelloPayload(DesktopProtocol.VERSION, 17L, 7L, true, forced, supported);
        var mode = new DesktopModePayload(17L, 1L, false, forced, supported);
        assertEquals(hello, roundTrip(hello));
        assertEquals(mode, roundTrip(mode));
        assertThrows(IllegalArgumentException.class, () -> new DesktopHelloPayload(DesktopProtocol.VERSION, 17L,
            7L, true, forced, java.util.Collections.nCopies(DesktopProtocol.MAX_SUPPORTED_MENU_IDS + 1, "x:y")));
    }

    @Test void wireDecoderRejectsAnOversizedSupportedListBeforeAllocatingIt() throws Exception {
        FriendlyByteBuf buffer = buffer();
        try {
            buffer.writeLong(17L);
            buffer.writeVarLong(1L);
            buffer.writeBoolean(true);
            buffer.writeVarInt(0);
            buffer.writeVarInt(DesktopProtocol.MAX_SUPPORTED_MENU_IDS + 1);
            Constructor<?> decoder = DesktopModePayload.class.getDeclaredConstructor(buffer.getClass());
            decoder.setAccessible(true);
            var failure = assertThrows(InvocationTargetException.class, () -> decoder.newInstance(buffer));
            assertInstanceOf(IllegalArgumentException.class, failure.getCause());
        } finally { buffer.release(); }
    }

    @Test void openingDecoderRejectsUnknownFlagsBeforeReadingTheSnapshot() throws Exception {
        FriendlyByteBuf buffer = buffer();
        try {
            buffer.writeVarInt(1);
            if (!isLegacy()) buffer.writeLong(7L);
            buffer.writeVarInt(BuiltInRegistries.MENU.getId(MenuType.GENERIC_9x4));
            buffer.writeVarInt(0);
            buffer.writeVarInt(-1);
            buffer.writeVarInt(0);
            buffer.writeVarInt(2);
            buffer.writeByte(0x83);
            buffer.writeBoolean(false);
            var reader = DesktopOpenSessionPayload.class.getDeclaredConstructor(buffer.getClass());
            reader.setAccessible(true);
            var error = assertThrows(InvocationTargetException.class, () -> reader.newInstance(buffer));
            assertInstanceOf(IllegalArgumentException.class, error.getCause());
            assertEquals(1, buffer.readableBytes());
        } finally { buffer.release(); }
    }

    private static Object roundTrip(Object payload) throws Exception {
        FriendlyByteBuf buffer = buffer();
        try {
            Method write = payload.getClass().getDeclaredMethod("write", buffer.getClass());
            write.setAccessible(true);
            write.invoke(payload, buffer);
            Constructor<?> decoder = payload.getClass().getDeclaredConstructor(buffer.getClass());
            decoder.setAccessible(true);
            Object result = decoder.newInstance(buffer);
            assertEquals(0, buffer.readableBytes());
            return result;
        } finally { buffer.release(); }
    }

    @Test void companionOwnershipEnvelopeCopiesAndBoundsAuthenticatedOwnerIds() throws Exception {
        int menuId = BuiltInRegistries.MENU.getId(MenuType.GENERIC_9x1);
        int[] owners = {1, 3};
        var payload = new com.salts_inventory_update.network.DesktopMenuOpenDataPayload(7L, 20, 8L, menuId, -1,
            new byte[]{9, 4}, owners, true);
        owners[0] = 99;
        int[] returned = payload.companionOwnerIds(); returned[0] = 100;
        assertArrayEquals(new int[]{1, 3}, payload.companionOwnerIds());
        var decoded = (com.salts_inventory_update.network.DesktopMenuOpenDataPayload) roundTrip(payload);
        assertArrayEquals(new int[]{1, 3}, decoded.companionOwnerIds());
        assertArrayEquals(new byte[]{9, 4}, decoded.data());
        assertTrue(decoded.metadataOnly()); assertEquals(8L, decoded.sessionToken());
        assertThrows(IllegalArgumentException.class, () -> new com.salts_inventory_update.network.DesktopMenuOpenDataPayload(
            7L, 20, 8L, menuId, -1, new byte[0], new int[]{1, 1}, true));
        assertThrows(IllegalArgumentException.class, () -> new com.salts_inventory_update.network.DesktopMenuOpenDataPayload(
            7L, 20, 8L, menuId, -1, new byte[0], new int[]{20}, true));
        assertThrows(IllegalArgumentException.class, () -> new com.salts_inventory_update.network.DesktopMenuOpenDataPayload(
            7L, 20, 8L, menuId, -1, new byte[0], new int[0], true));
        FriendlyByteBuf buffer = buffer();
        try {
            buffer.writeLong(7L); buffer.writeVarInt(20); buffer.writeLong(8L); buffer.writeVarInt(menuId);
            buffer.writeVarInt(0); buffer.writeVarInt(0); buffer.writeVarInt(DesktopProtocol.MAX_DESKTOP_SESSIONS + 1);
            Constructor<?> reader = payload.getClass().getDeclaredConstructor(buffer.getClass()); reader.setAccessible(true);
            var error = assertThrows(InvocationTargetException.class, () -> reader.newInstance(buffer));
            assertInstanceOf(IllegalArgumentException.class, error.getCause());
        } finally { buffer.release(); }
    }

    private static FriendlyByteBuf buffer() throws Exception {
        if (isLegacy()) return new FriendlyByteBuf(Unpooled.buffer());
        Class<?> registryBuffer = Class.forName("net.minecraft.network.RegistryFriendlyByteBuf");
        Class<?> access = Class.forName("net.minecraft.core.RegistryAccess");
        Object empty = access.getField("EMPTY").get(null);
        return (FriendlyByteBuf) registryBuffer.getConstructor(ByteBuf.class, access).newInstance(Unpooled.buffer(), empty);
    }

    private static final class RecipeChest extends ChestMenu implements DesktopSortSlots.ChestPolicy {
        private boolean manual;
        RecipeChest(Inventory inventory) {
            super(MenuType.GENERIC_9x4, 1, inventory, new SimpleContainer(36), 4);
        }
        @Override public void salts_inventory_update$markManualChest() { manual = true; }
        @Override public boolean salts_inventory_update$manualChest() { return manual; }
    }

    @Test
    void disposalExcludesBothRecipeIngredientsAndEmptyReturnSlots() throws Exception {
        ServerPlayer player = HeadlessFixtures.playerWithInventory();
        var chest = new RecipeChest(player.getInventory());
        checkRecipeRole(player, chest, () -> DesktopSortSlots.markManualChest(chest));
        assertTrue(DesktopSortSlots.manualChest(chest));
        var type = menuType("dedicated_disposal");
        var bin = new TestMenu(type);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        checkRecipeRole(player, bin, () -> DesktopMenuBindings.registerManualStorage(type));
        assertFalse(DesktopSortSlots.manualChest(bin), "Dedicated menu types use the shared registration");
    }

    @SuppressWarnings("unchecked")
    private static void checkRecipeRole(ServerPlayer player, AbstractContainerMenu chest, Runnable reserve) throws Exception {
        Object sessions = sessions();
        Slot ingredient = chest.getSlot(0), free = chest.getSlot(1);
        ingredient.set(new ItemStack(net.minecraft.world.item.Items.DIRT, 9));
        Field sessionMap = sessions.getClass().getDeclaredField("sessions");
        sessionMap.setAccessible(true);
        ((Map<Integer, Object>) sessionMap.get(sessions)).put(1, HeadlessFixtures.serverSession(1, chest));
        Method scan = DesktopContainerSessions.class.getDeclaredMethod(
            isLegacy() ? "contextualSources" : "contextualRecipeSourceSlots",
            ServerPlayer.class, sessions.getClass(), AbstractContainerMenu.class, isLegacy() ? List.class : Set.class);
        scan.setAccessible(true);
        for (boolean disposal : List.of(false, true)) {
            if (disposal) reserve.run();
            var hover = (List<Slot>) scan.invoke(null, player, sessions, player.inventoryMenu, isLegacy() ? List.of() : Set.of());
            assertEquals(!disposal, hover.contains(ingredient));
            assertEquals(!disposal, hover.contains(free), "Hover clear must never return ingredients to disposal");
            var transfer = new RecipeSourcePool(player, Set.of());
            transfer.collect(chest);
            assertEquals(!disposal, transfer.slots().contains(ingredient));
            assertFalse(transfer.slots().contains(free), "JEI uses free player inventory cells only");
        }
    }

    @Test @SuppressWarnings("unchecked")
    void recipeSourceScanRejectsRevokedCompanionPermissionBeforeItsNextTick() throws Exception {
        ServerPlayer player = HeadlessFixtures.playerWithInventory();
        Object sessions = sessions();
        TestMenu menu = new TestMenu(MenuType.GENERIC_9x1), parentMenu = new TestMenu(MenuType.GENERIC_9x1);
        menu.slots.get(1).set(new ItemStack(net.minecraft.world.item.Items.DIRT, 9));
        Object parent = HeadlessFixtures.serverSession(1, parentMenu);
        Object child = HeadlessFixtures.serverSession(2, menu);
        Field sessionMap = sessions.getClass().getDeclaredField("sessions"); sessionMap.setAccessible(true);
        Map<Integer, Object> registered = (Map<Integer, Object>) sessionMap.get(sessions);
        registered.put(1, parent); registered.put(2, child);
        Class<?> companionType = Class.forName(DesktopContainerSessions.class.getName() + "$Companion");
        Constructor<?> companionCtor = companionType.getDeclaredConstructors()[0]; companionCtor.setAccessible(true);
        Object companion = companionCtor.newInstance(com.salts_inventory_update.api.desktop.DesktopInventoryIdentity.reference(menu), child, null);
        set(child, "companion", companion);
        AtomicBoolean permission = new AtomicBoolean(true);
        var provider = new net.minecraft.world.SimpleMenuProvider((id, inv, owner) -> menu, net.minecraft.network.chat.Component.literal("Tool"));
        var spec = new com.salts_inventory_update.api.server.desktop.DesktopCompanionSpec(
            com.salts_inventory_update.api.desktop.DesktopInventoryIdentity.reference(menu), provider, owner -> permission.get());
        Class<?> ownershipType = Class.forName(DesktopContainerSessions.class.getName() + "$CompanionOwnership");
        Constructor<?> ownershipCtor = ownershipType.getDeclaredConstructors()[0]; ownershipCtor.setAccessible(true);
        Object ownership = ownershipCtor.newInstance(player, sessions, companion, parent, spec);
        Field ownersField = companionType.getDeclaredField("owners"); ownersField.setAccessible(true);
        Map<Integer, Object> owners = (Map<Integer, Object>) ownersField.get(companion); owners.put(1, ownership);
        Method scan = List.of(DesktopContainerSessions.class.getDeclaredMethods()).stream()
            .filter(method -> method.getName().equals("jeiTransferSourceSlots")).findFirst().orElseThrow(); scan.setAccessible(true);
        java.util.concurrent.Callable<List<Slot>> sources = () -> {
            Object result = scan.getParameterCount() == 3
                ? scan.invoke(null, player, sessions, Set.of()) : scan.invoke(null, player, sessions, 1, Set.of());
            if (result instanceof List<?>) return (List<Slot>) result;
            // 1.21.1 identifies writable return storage separately from ingredient sources.
            Method slots = result.getClass().getDeclaredMethod("slots");
            Method storage = result.getClass().getDeclaredMethod("storage");
            slots.setAccessible(true);
            storage.setAccessible(true);
            List<Slot> inputs = (List<Slot>) slots.invoke(result);
            assertTrue(inputs.containsAll((List<Slot>) storage.invoke(result)));
            return inputs;
        };
        assertTrue(sources.call().contains(menu.slots.get(1)));
        permission.set(false);
        assertTrue(menu.stillValid(player), "Native menu validity alone does not grant companion permission");
        assertFalse(sources.call().contains(menu.slots.get(1)), "Revocation applies before the next lifecycle tick");
        assertEquals(9, menu.slots.get(1).getItem().getCount());
        Object secondParent = HeadlessFixtures.serverSession(3, parentMenu);
        registered.put(3, secondParent);
        var secondSpec = new com.salts_inventory_update.api.server.desktop.DesktopCompanionSpec(spec.identity(), provider, owner -> true);
        Object second = ownershipCtor.newInstance(player, sessions, companion, secondParent, secondSpec); owners.put(3, second);
        assertTrue(sources.call().contains(menu.slots.get(1)), "Another independently authorized owner keeps the source usable");
        registered.remove(3);
        assertFalse(sources.call().contains(menu.slots.get(1)), "A stale owner cannot retain recipe-transfer permission");
    }

    private static boolean isLegacy() { return DesktopHelloPayload.class.getInterfaces()[0].getSimpleName().equals("DesktopPacket"); }

    private static Object sessions() throws Exception {
        Class<?> type = Class.forName(DesktopContainerSessions.class.getName() + "$PlayerSessions");
        Constructor<?> constructor = type.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    @SuppressWarnings("unchecked")
    private static boolean capture(ServerPlayer player, Object sessions, TestMenu menu) throws Exception {
        Method method = List.of(DesktopContainerSessions.class.getDeclaredMethods()).stream()
            .filter(value -> value.getName().equals("isDesktopSupportedMenu")).findFirst().orElseThrow();
        method.setAccessible(true);
        if (!isLegacy()) return (boolean) method.invoke(null, player, sessions, menu);
        Field field = DesktopContainerSessions.class.getDeclaredField("PLAYERS");
        field.setAccessible(true);
        Map<Object, Object> players = (Map<Object, Object>) field.get(null);
        Object previous = players.put(player.connection, sessions);
        try { return (boolean) method.invoke(null, player, menu); }
        finally { if (previous == null) players.remove(player.connection); else players.put(player.connection, previous); }
    }

    private static MenuType<TestMenu> menuType(String name) throws Exception {
        return HeadlessFixtures.registerMenuType("api_fixture:" + name);
    }

    private static void set(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    @SuppressWarnings("unchecked")
    void failedSessionSetupReleasesTheIncomingMenuOnceAndKeepsTheOldOwner() throws Exception {
        ServerPlayer player = HeadlessFixtures.playerWithInventory();
        var profile = Player.class.getDeclaredField("gameProfile");
        profile.setAccessible(true);
        profile.set(player, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "Fixture"));

        var openingFailure = new IllegalStateException("opening");
        var removalFailure = new IllegalStateException("removal");
        class FailingMenu extends AbstractContainerMenu {
            int removals;
            boolean initialized;
            FailingMenu() { super(MenuType.GENERIC_9x1, 2); }
            @Override public void setCarried(ItemStack stack) {
                if (!initialized) {
                    initialized = true;
                    throw openingFailure;
                }
                super.setCarried(stack);
            }
            @Override public void removed(Player owner) {
                removals++;
                assertTrue(getCarried().isEmpty());
                throw removalFailure;
            }
            @Override public boolean stillValid(Player owner) { return true; }
            @Override public ItemStack quickMoveStack(Player owner, int id) { return ItemStack.EMPTY; }
        }
        var menu = new FailingMenu();
        Object sessions = sessions();
        var previous = HeadlessFixtures.serverSession(1, new TestMenu(MenuType.GENERIC_9x1));
        var incoming = HeadlessFixtures.serverSession(2, menu);
        Class<?> type = incoming.getClass();
        Field entries = sessions.getClass().getDeclaredField("sessions");
        entries.setAccessible(true);
        var registered = (Map<Integer, Object>) entries.get(sessions);
        registered.put(1, previous);
        var replace = sessions.getClass().getDeclaredMethod("replace", ServerPlayer.class, type, type);
        replace.setAccessible(true);
        var thrown = assertThrows(InvocationTargetException.class, () -> replace.invoke(sessions, player, previous, incoming));
        assertSame(openingFailure, thrown.getCause());
        assertEquals(Map.of(1, previous), registered);
        assertEquals(1, menu.removals);
        assertArrayEquals(new Throwable[]{removalFailure}, openingFailure.getSuppressed());
    }

    private static final class TestMenu extends AbstractContainerMenu {
        TestMenu(MenuType<?> type) {
            super(type, 1);
            var storage = new SimpleContainer(2);
            addSlot(new Slot(storage, 0, 280, 5));
            addSlot(new Slot(storage, 1, -20, 180));
        }
        @Override public boolean stillValid(Player player) { return true; }
        @Override public ItemStack quickMoveStack(Player player, int id) { return ItemStack.EMPTY; }
    }
}
