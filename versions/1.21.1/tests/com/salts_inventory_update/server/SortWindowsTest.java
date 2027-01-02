package com.salts_inventory_update.server;

import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import com.salts_inventory_update.internal.desktop.DesktopSortSlots;
import com.salts_inventory_update.network.DesktopPackets.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SortWindowsTest {
    private ServerPlayer player;
    private Object sessions;
    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    @BeforeEach void setup() throws Exception {
        player = HeadlessFixtures.playerWithInventory();
        sessions = construct("PlayerSessions");
    }
    static Object construct(String name, Object... args) throws Exception {
        Class<?> type = Class.forName(DesktopContainerSessions.class.getName() + "$" + name);
        for (Constructor<?> ctor : type.getDeclaredConstructors()) {
            if (ctor.getParameterCount() == args.length) { ctor.setAccessible(true); return ctor.newInstance(args); }
        }
        throw new AssertionError(name);
    }
    void sort(TestMenu source, List<TestMenu> targets, boolean shift, int focus) throws Exception {
        List<Object> sources = new ArrayList<>(); List<ItemStack> snapshots = new ArrayList<>();
        for (Slot slot : source.slots) if (slot.hasItem()) {
            sources.add(construct("SlotSource", 0, source, slot, null)); snapshots.add(slot.getItem().copy());
        }
        List<Object> destinations = new ArrayList<>();
        for (int i = 0; i < targets.size(); i++) {
            TestMenu target = targets.get(i);
            Object authorization = construct("SessionAuthorization", i + 1, target, null, "");
            destinations.add(construct("SortDestination", authorization, List.copyOf(target.slots),
                target.slots.stream().map(slot -> slot.getItem().copy()).toList()));
        }
        Method method = Arrays.stream(DesktopContainerSessions.class.getDeclaredMethods())
            .filter(m -> m.getName().equals("executeSortTransfers")).findFirst().orElseThrow();
        method.setAccessible(true);
        try { method.invoke(null, player, sessions, sources, snapshots, destinations, focus, shift); }
        catch (InvocationTargetException e) { throw new AssertionError(e.getCause()); }
    }
    @Test void fiveWindowExample() throws Exception {
        TestMenu source = new TestMenu(5).put(0, Items.BONE, 5).put(1, Items.IRON_INGOT, 6)
            .put(2, Items.SAND, 7).put(3, Items.GRAVEL, 8).put(4, Items.GOLD_INGOT, 9);
        TestMenu first = new TestMenu(4).put(0, Items.DIRT, 1).put(1, Items.SAND, 1);
        TestMenu second = new TestMenu(4).put(0, Items.IRON_INGOT, 1).put(1, Items.DIAMOND, 1);
        TestMenu third = new TestMenu(4).put(0, Items.ROTTEN_FLESH, 1).put(1, Items.BONE, 1);
        TestMenu empty = new TestMenu(4);
        sort(source, List.of(first, second, third, empty), false, -1);
        assertEquals(6, third.count(Items.BONE)); assertEquals(7, second.count(Items.IRON_INGOT));
        assertEquals(8, first.count(Items.SAND)); assertEquals(8, source.count(Items.GRAVEL));
        assertEquals(9, source.count(Items.GOLD_INGOT)); assertEquals(0, empty.total()); assertEquals(17, source.total());
    }
    @Test void focusedBeforeEmptyAndPartialCapacity() throws Exception {
        TestMenu source = new TestMenu(1).put(0, Items.GRAVEL, 12);
        TestMenu empty = new TestMenu(2);
        TestMenu focus = new TestMenu(1).put(0, Items.GRAVEL, 60);
        sort(source, List.of(empty, focus), true, 2);
        assertEquals(64, focus.total()); assertEquals(8, empty.total()); assertEquals(0, source.total());
        source.put(0, Items.GOLD_INGOT, 3);
        TestMenu populatedFocus = new TestMenu(2).put(0, Items.DIRT, 1);
        TestMenu anotherEmpty = new TestMenu(1);
        sort(source, List.of(anotherEmpty, populatedFocus), true, 2);
        assertEquals(3, populatedFocus.count(Items.GOLD_INGOT)); assertEquals(0, anotherEmpty.total());
    }
    @Test void fullExactMatchesContinueToTagsThenFallback() throws Exception {
        TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("sort_test", "metals"));
        Method bind = Holder.Reference.class.getDeclaredMethod("bindTags", Collection.class); bind.setAccessible(true);
        var iron = Items.IRON_INGOT.builtInRegistryHolder(); var gold = Items.GOLD_INGOT.builtInRegistryHolder();
        var ironTags = iron.tags().toList(); var goldTags = gold.tags().toList();
        try {
            bind.invoke(iron, List.of(tag)); bind.invoke(gold, List.of(tag));
            TestMenu source = new TestMenu(1).put(0, Items.IRON_INGOT, 12);
            TestMenu exact = new TestMenu(1).put(0, Items.IRON_INGOT, 64);
            TestMenu tagged = new TestMenu(2).put(0, Items.GOLD_INGOT, 1);
            TestMenu focused = new TestMenu(2);
            sort(source, List.of(exact, tagged, focused), false, 3);
            assertEquals(12, source.total()); assertEquals(1, tagged.total());
            sort(source, List.of(exact, tagged, focused), true, 3);
            assertEquals(12, tagged.count(Items.IRON_INGOT)); assertEquals(0, focused.total());
        } finally { bind.invoke(iron, ironTags); bind.invoke(gold, goldTags); }
    }
    @Test void exactBeatsFocusedEmptyRegardlessOfOpeningOrder() throws Exception {
        TestMenu source = new TestMenu(1).put(0, Items.DIRT, 10);
        TestMenu empty = new TestMenu(1);
        TestMenu exact = new TestMenu(1).put(0, Items.DIRT, 1);
        sort(source, List.of(empty, exact), true, 1);
        assertEquals(11, exact.total()); assertEquals(0, empty.total());
    }
    @Test void noDestinationOrFullDestinationPreservesItems() throws Exception {
        TestMenu source = new TestMenu(1).put(0, Items.DIRT, 10);
        sort(source, List.of(), true, -1); assertEquals(10, source.total());
        TestMenu full = new TestMenu(1).put(0, Items.DIRT, 64);
        sort(source, List.of(full), true, 1); assertEquals(10, source.total()); assertEquals(64, full.total());
    }
    @Test void sourceSnapshotPreventsCallbackIntroducedWork() throws Exception {
        TestMenu source = new TestMenu(2).put(0, Items.DIRT, 3).put(1, Items.SAND, 4);
        source.slots.set(0, new Slot(source.storage, 0, 0, 0) {
            @Override public void onTake(Player player, ItemStack taken) { source.put(1, Items.GOLD_INGOT, 9); }
        });
        TestMenu target = new TestMenu(4).put(0, Items.DIRT, 1).put(1, Items.GOLD_INGOT, 1);
        sort(source, List.of(target), true, 1);
        assertEquals(9, source.count(Items.GOLD_INGOT)); assertEquals(1, target.count(Items.GOLD_INGOT));
    }
    @Test void outputCallbacksReceiveActualExtractedCount() throws Exception {
        TestMenu source = new TestMenu(1).put(0, Items.IRON_INGOT, 12);
        int[] quick = {0}; int[] taken = {0};
        source.slots.set(0, new Slot(source.storage, 0, 0, 0) {
            @Override protected void onQuickCraft(ItemStack stack, int count) { quick[0] += count; }
            @Override public void onTake(Player player, ItemStack stack) { taken[0] += stack.getCount(); }
        });
        TestMenu target = new TestMenu(1).put(0, Items.IRON_INGOT, 60);
        sort(source, List.of(target), false, -1);
        assertEquals(4, quick[0]); assertEquals(4, taken[0]); assertEquals(8, source.total());
    }
    @Test void closedDestinationIsSkipped() throws Exception {
        TestMenu source = new TestMenu(1).put(0, Items.DIRT, 5);
        TestMenu closed = new TestMenu(1).put(0, Items.DIRT, 1); closed.valid = false;
        sort(source, List.of(closed), true, 1); assertEquals(5, source.total()); assertEquals(1, closed.total());
    }
    @Test void duplicatePhysicalSlotCannotReceiveItsOwnItems() throws Exception {
        TestMenu source = new TestMenu(1).put(0, Items.DIRT, 5);
        TestMenu duplicate = new TestMenu(1); duplicate.slots.set(0, source.slots.get(0));
        sort(source, List.of(duplicate), true, 1); assertEquals(5, source.total());
    }
    @Test void distinctRepresentationsOfOnePhysicalSlotCannotDuplicateTransfers() throws Exception {
        TestMenu source = new TestMenu(1).put(0, Items.IRON_INGOT, 12);
        TestMenu target = new TestMenu(1).put(0, Items.IRON_INGOT, 60);
        TestMenu alias = new TestMenu(1);
        alias.slots.set(0, new Slot(target.storage, 0, 100, 100));
        assertNotSame(target.slots.get(0), alias.slots.get(0));
        sort(source, List.of(target, alias), true, 1);
        assertEquals(64, target.total()); assertEquals(8, source.total());
        TestMenu selfAlias = new TestMenu(1);
        selfAlias.slots.set(0, new Slot(source.storage, 0, 200, 200));
        sort(source, List.of(selfAlias), true, 1);
        assertEquals(8, source.total(), "Separate Slot objects cannot transfer into their own physical source");
    }

    @Test void largeStorageDoesNotExhaustTransactionBudget() throws Exception {
        TestMenu source = new TestMenu(36);
        for (int i = 0; i < 36; i++) source.put(i, Items.DIRT, 64);
        TestMenu large = new TestMenu(2048);
        sort(source, List.of(large), true, -1);
        assertEquals(0, source.total()); assertEquals(36 * 64, large.total());
    }
    @Test void storageAndProcessorRolesAreExplicit() throws Exception {
        assertTrue(DesktopSortSlots.isStorage(HeadlessFixtures.uninitialized(ChestMenu.class)));
        assertFalse(DesktopSortSlots.isStorage(HeadlessFixtures.uninitialized(FurnaceMenu.class)));
        assertTrue(DesktopSortSlots.isSource(HeadlessFixtures.uninitialized(BrewingStandMenu.class)));
        assertFalse(DesktopSortSlots.isSource(HeadlessFixtures.uninitialized(CraftingMenu.class)));
    }
    @Test void shiftMovingDualUseFuelPrefersTheMatchingCookingInputEvenWhenBlocked() throws Exception {
        var recipes = new RecipeManager(net.minecraft.core.HolderLookup.Provider.create(java.util.stream.Stream.empty()));
        var charcoal = new SmeltingRecipe("", CookingBookCategory.MISC, Ingredient.of(Items.BIRCH_LOG),
            new ItemStack(Items.CHARCOAL), 0.15f, 200);
        recipes.replaceRecipes(List.of(new RecipeHolder<>(ResourceLocation.withDefaultNamespace("charcoal"), charcoal)));
        var level = HeadlessFixtures.uninitialized(net.minecraft.server.level.ServerLevel.class);
        var logs = new ItemStack(Items.BIRCH_LOG, 3);
        var furnace = new FurnaceMenu(1, player.getInventory());
        var smoker = new SmokerMenu(2, player.getInventory());
        var blast = new BlastFurnaceMenu(3, player.getInventory());
        assertSame(furnace.getSlot(0), DesktopContainerSessions.furnaceFuelTarget(furnace, logs, recipes, level));
        furnace.getSlot(0).set(new ItemStack(Items.BIRCH_LOG, 64));
        assertSame(furnace.getSlot(0), DesktopContainerSessions.furnaceFuelTarget(furnace, logs, recipes, level));
        assertSame(furnace.getSlot(1), DesktopContainerSessions.furnaceFuelTarget(furnace, new ItemStack(Items.COAL), recipes, level));
        assertSame(smoker.getSlot(1), DesktopContainerSessions.furnaceFuelTarget(smoker, logs, recipes, level));
        assertSame(blast.getSlot(1), DesktopContainerSessions.furnaceFuelTarget(blast, logs, recipes, level));
        recipes.replaceRecipes(List.of());
        assertSame(furnace.getSlot(1), DesktopContainerSessions.furnaceFuelTarget(furnace, logs, recipes, level));
    }
    @Test void processorSlotsExcludeInputsAndFuel() throws Exception {
        Field slots = AbstractContainerMenu.class.getDeclaredField("slots"); slots.setAccessible(true);
        FurnaceMenu furnace = HeadlessFixtures.uninitialized(FurnaceMenu.class);
        BrewingStandMenu brewing = HeadlessFixtures.uninitialized(BrewingStandMenu.class);
        TestMenu fixture = new TestMenu(5);
        slots.set(furnace, fixture.slots); slots.set(brewing, fixture.slots);
        for (int i = 0; i < 5; i++) {
            assertEquals(i == 2, DesktopSortSlots.sourceSlot(furnace, fixture.slots.get(i)));
            assertEquals(i < 3, DesktopSortSlots.sourceSlot(brewing, fixture.slots.get(i)));
        }
    }
    @Test void mainInventoryExcludesHotbarAndEquipment() throws Exception {
        var inventory = player.getInventory();
        var slots = net.minecraft.core.NonNullList.<Slot>create();
        for (int i = 0; i < 41; i++) slots.add(new Slot(inventory, i, 0, 0));
        Field menuSlots = AbstractContainerMenu.class.getDeclaredField("slots"); menuSlots.setAccessible(true);
        menuSlots.set(player.inventoryMenu, slots);
        Method method = DesktopContainerSessions.class.getDeclaredMethod("mainInventorySlots", ServerPlayer.class);
        method.setAccessible(true);
        @SuppressWarnings("unchecked") List<Slot> selected = (List<Slot>) method.invoke(null, player);
        assertEquals(27, selected.size());
        assertTrue(selected.stream().allMatch(slot -> slot.getContainerSlot() >= 9 && slot.getContainerSlot() < 36));
    }
    @Test void destinationSnapshotDoesNotAcquireNewTagMatches() throws Exception {
        TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("sort_test", "metals"));
        Method bind = Holder.Reference.class.getDeclaredMethod("bindTags", Collection.class); bind.setAccessible(true);
        var iron = Items.IRON_INGOT.builtInRegistryHolder(); var gold = Items.GOLD_INGOT.builtInRegistryHolder();
        var oldIron = iron.tags().toList(); var oldGold = gold.tags().toList();
        try {
            bind.invoke(iron, List.of(tag)); bind.invoke(gold, List.of(tag));
            TestMenu source = new TestMenu(2).put(0, Items.IRON_INGOT, 5).put(1, Items.GOLD_INGOT, 5);
            TestMenu empty = new TestMenu(2); TestMenu focus = new TestMenu(2).put(0, Items.DIRT, 1);
            // Focus initially rejects iron, which falls back to empty. Gold must still prefer focus,
            // even though the previously empty chest now contains a metal.
            focus.slots.set(1, new Slot(focus.storage, 1, 0, 0) {
                @Override public boolean mayPlace(ItemStack stack) { return stack.is(Items.GOLD_INGOT); }
            });
            sort(source, List.of(empty, focus), true, 2);
            assertEquals(5, empty.count(Items.IRON_INGOT)); assertEquals(0, empty.count(Items.GOLD_INGOT));
            assertEquals(5, focus.count(Items.GOLD_INGOT));
        } finally { bind.invoke(iron, oldIron); bind.invoke(gold, oldGold); }
    }
    @Test void differentComponentsDoNotMerge() throws Exception {
        TestMenu source = new TestMenu(1).put(0, Items.DIRT, 5);
        source.slots.get(0).getItem().set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
            net.minecraft.network.chat.Component.literal("Named dirt"));
        TestMenu target = new TestMenu(2).put(0, Items.DIRT, 2);
        sort(source, List.of(target), false, -1);
        assertEquals(2, target.slots.get(0).getItem().getCount());
        assertEquals(5, target.slots.get(1).getItem().getCount());
        assertNotNull(target.slots.get(1).getItem().get(net.minecraft.core.component.DataComponents.CUSTOM_NAME));
    }

    @Test void duplicateNetworkDestinationsAreRejected() {
        var source = new DesktopSessionReference(0, 1L, 0); var target = new DesktopSessionReference(1, 2L, 0);
        assertThrows(IllegalArgumentException.class, () -> new DesktopSortWindowsPayload(1, 1, 1, source,
            List.of(target, target), -1, true));
        assertThrows(IllegalArgumentException.class, () -> new DesktopSortWindowsPayload(1, 1, 1, source, List.of(), -1, true));
    }
    @Test void leftDragDistributesEvenlyLikePreview() {
        assertDragPlacement(AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE, 10);
    }

    @Test void rightDragPlacesOneLikePreview() {
        assertDragPlacement(AbstractContainerMenu.QUICKCRAFT_TYPE_GREEDY, 1);
    }

    @Test void cloneDragFillsStacksLikePreview() {
        assertDragPlacement(AbstractContainerMenu.QUICKCRAFT_TYPE_CLONE, 64);
    }

    private boolean move(TestMenu source, int index, TestMenu target, QuickMoveWorkBudget budget) throws Exception {
        var from = construct("SlotSource", 1, source, source.getSlot(index), null);
        var method = DesktopContainerSessions.class.getDeclaredMethod("moveSlotStack", ServerPlayer.class,
            sessions.getClass(), from.getClass(), AbstractContainerMenu.class, List.class, QuickMoveWorkBudget.class);
        method.setAccessible(true);
        return (boolean) method.invoke(null, player, sessions, from, target, target.slots, budget);
    }

    @Test void directedMoveRespectsMenuLimitsEvenWhenTheHandlerAcceptsMore() throws Exception {
        for (boolean upgraded : new boolean[] {false, true}) {
            var source = InventorySortTest.storage(true, 128);
            var target = InventorySortTest.storage(upgraded, 62, 0);
            assertTrue(move(source, 0, target, new QuickMoveWorkBudget(1_000_000)));
            assertEquals(upgraded ? 128 : 64, target.getSlot(0).getItem().getCount());
            assertEquals(upgraded ? 62 : 64, target.getSlot(1).getItem().getCount());
            assertEquals(upgraded ? 0 : 62, source.total());
            assertEquals(190, source.total() + target.total());
        }
    }

    @Test void directedMoveCanFillTheLastCellInAMaximumSizeMenu() throws Exception {
        var source = new TestMenu(1).put(0, Items.DIRT, 64);
        int size = com.salts_inventory_update.protocol.DesktopProtocol.MAX_OPEN_SESSION_ITEMS;
        var target = new TestMenu(size);
        for (int i = 0; i < size - 1; i++) target.put(i, Items.DIRT, 64);
        assertTrue(move(source, 0, target, new QuickMoveWorkBudget(1_000_000)));
        assertEquals(0, source.total());
        assertEquals(64, target.getSlot(size - 1).getItem().getCount());
        assertEquals(size * 64, target.total());
    }

    @Test void planningCannotSilentlyConsumeANeighbouringStack() throws Exception {
        var source = new TestMenu(1).put(0, Items.DIRT, 12);
        var target = new TestMenu(2).put(1, Items.DIAMOND, 3);
        target.slots.set(0, new Slot(target.storage, 0, 0, 0) {
            private boolean first = true;
            @Override public boolean mayPlace(ItemStack stack) {
                if (first) {
                    first = false;
                    target.storage.setItem(1, ItemStack.EMPTY);
                }
                return true;
            }
        });
        var failure = assertThrows(InvocationTargetException.class, () ->
                move(source, 0, target, new QuickMoveWorkBudget(1_000_000)));
        assertInstanceOf(IllegalStateException.class, failure.getCause());
        assertEquals(12, source.count(Items.DIRT));
        assertEquals(3, target.count(Items.DIAMOND));
        assertEquals(0, target.count(Items.DIRT));
        assertTrue(player.inventoryMenu.getCarried().isEmpty());
    }

    @Test void partialHandlerNeedsRoomToVerifyEveryRetryOrTheMoveRollsBack() throws Exception {
        var source = new TestMenu(1).put(0, Items.DIRT, 12);
        var target = new TestMenu(2);
        target.slots.set(0, new Slot(target.storage, 0, 0, 0) {
            @Override public ItemStack safeInsert(ItemStack stack) {
                return super.safeInsert(stack, 1);
            }
        });
        // The first advertised insertion fits. The handler accepts only one, requiring a retry.
        int oneAttempt = 2 + (3 + 2) * 3;
        var failure = assertThrows(InvocationTargetException.class, () ->
            move(source, 0, target, new QuickMoveWorkBudget(oneAttempt)));
        assertInstanceOf(IllegalStateException.class, failure.getCause());
        assertEquals(12, source.total());
        assertEquals(0, target.total());
        assertTrue(move(source, 0, target, new QuickMoveWorkBudget(oneAttempt + 3 * 3)));
        assertEquals(0, source.total());
        assertEquals(1, target.getSlot(0).getItem().getCount());
        assertEquals(11, target.getSlot(1).getItem().getCount());
    }

    @Test void oneGestureCanEmptyADoubleChestIntoLargeStorage() throws Exception {
        TestMenu chest = new TestMenu(54), storage = new TestMenu(108);
        for (int i = 0; i < 54; i++) {
            chest.put(i, Items.DIRT, 64);
            storage.put(i, Items.DIRT, 63);
        }
        var budget = new QuickMoveWorkBudget(1_000_000);
        for (int i = 0; i < 54; i++) assertTrue(move(chest, i, storage, budget), "source " + i);
        assertEquals(0, chest.total());
        assertEquals(54 * (63 + 64), storage.count(Items.DIRT));
        assertEquals(10, storage.getSlot(107).getItem().getCount());
        assertTrue(player.inventoryMenu.getCarried().isEmpty());
    }

    @Test void everySplitIsCoveredBeforeTheFirstInsertionAndChargedToTheBatch() throws Exception {
        TestMenu source = new TestMenu(2).put(0, Items.DIRT, 2).put(1, Items.DIRT, 2);
        TestMenu target = new TestMenu(2).put(0, Items.DIRT, 63).put(1, Items.DIRT, 63);
        int[] writes = {0};
        target.slots.set(0, new Slot(target.storage, 0, 0, 0) {
            @Override public ItemStack safeInsert(ItemStack stack) {
                writes[0]++;
                return super.safeInsert(stack);
            }
        });
        // Two target snapshots, three complete passes per insertion, two final passes.
        int cost = 2 + (3 * 2 + 2) * 3;
        var failed = assertThrows(InvocationTargetException.class, () ->
            move(source, 0, target, new QuickMoveWorkBudget(cost - 1)));
        assertInstanceOf(IllegalStateException.class, failed.getCause());
        assertEquals(0, writes[0]);
        assertEquals(4, source.total());
        assertEquals(126, target.total());

        var shared = new QuickMoveWorkBudget(cost);
        assertTrue(move(source, 0, target, shared));
        assertEquals(1, writes[0]);
        assertEquals(128, target.total());
        assertThrows(IllegalStateException.class, () -> shared.consume(1));
        assertEquals(2, source.total());
    }

    private boolean drag(int type, TestMenu... menus) throws Exception {
        List<Object> targets = new ArrayList<>();
        for (int id = 1; id <= menus.length; id++) {
            TestMenu menu = menus[id - 1];
            Object authorization = construct("SessionAuthorization", id, menu, null, "");
            for (int index = 0; index < menu.slots.size(); index++) {
                targets.add(construct("AuthorizedSlot", new DesktopSlotReference(id, 1, 0, index),
                    authorization, menu.getSlot(index)));
            }
        }
        Method method = DesktopContainerSessions.class.getDeclaredMethod("executeDrag", ServerPlayer.class,
            sessions.getClass(), List.class, ItemStack.class, int.class);
        method.setAccessible(true);
        return (boolean) method.invoke(null, player, sessions, targets, player.inventoryMenu.getCarried().copy(), type);
    }

    @Test void crossWindowDragPreservesTheRemainderAndHonoursEachLimit() throws Exception {
        var storage = InventorySortTest.storage(true, 62);
        var regular = new TestMenu(1).put(0, Items.DIRT, 60);
        player.inventoryMenu.setCarried(new ItemStack(Items.DIRT, 13));
        assertTrue(drag(AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE, storage, regular));
        assertEquals(68, storage.total());
        assertEquals(64, regular.total());
        assertEquals(3, player.inventoryMenu.getCarried().getCount());
    }

    @Test void dragPlanningCannotEraseAStackInAnotherWindow() throws Exception {
        var first = new TestMenu(1);
        var second = new TestMenu(1).put(0, Items.DIAMOND, 3);
        first.slots.set(0, new Slot(first.storage, 0, 0, 0) {
            @Override public boolean mayPlace(ItemStack stack) {
                second.storage.setItem(0, ItemStack.EMPTY);
                return true;
            }
        });
        player.inventoryMenu.setCarried(new ItemStack(Items.DIRT, 12));
        var error = assertThrows(InvocationTargetException.class, () ->
            drag(AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE, first, second));
        assertInstanceOf(IllegalStateException.class, error.getCause());
        assertEquals(0, first.total());
        assertEquals(3, second.count(Items.DIAMOND));
        assertEquals(12, player.inventoryMenu.getCarried().getCount());
    }

    @Test void dragRollsBackWhenTheFirstInsertionReducesTheSecondSlotsCapacity() throws Exception {
        var menu = new TestMenu(2);
        menu.slots.set(1, new Slot(menu.storage, 1, 0, 0) {
            @Override public int getMaxStackSize(ItemStack stack) {
                return menu.getSlot(0).hasItem() ? 1 : 64;
            }
        });
        player.inventoryMenu.setCarried(new ItemStack(Items.DIRT, 10));
        var error = assertThrows(InvocationTargetException.class, () ->
            drag(AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE, menu));
        assertInstanceOf(IllegalStateException.class, error.getCause());
        assertEquals(0, menu.total());
        assertEquals(10, player.inventoryMenu.getCarried().getCount());
    }

    private void assertDragPlacement(int type, int expected) {
        TestMenu menu = new TestMenu(3);
        ItemStack carried = new ItemStack(Items.DIRT, 32);
        int preview = AbstractContainerMenu.getQuickCraftPlaceCount(new HashSet<>(menu.slots), type, carried);
        assertEquals(expected, preview);
        assertEquals(preview, com.salts_inventory_update.api.desktop.DesktopMenuBindings.quickCraftPlaceCount(
            menu, menu.slots.get(0), 3, type, carried));
        var defaultPolicy = new com.salts_inventory_update.api.desktop.DesktopMenuBindings.GesturePolicy() {};
        assertEquals(preview, defaultPolicy.quickCraftPlaceCount(menu, menu.slots.get(0), 3, type, carried));
    }

    static class TestMenu extends AbstractContainerMenu {
        final SimpleContainer storage; boolean valid = true;
        TestMenu(int size) { this(MenuType.GENERIC_9x3, size); }
        TestMenu(MenuType<?> type, int size) {
            super(type, 1); storage = new SimpleContainer(size);
            for (int i = 0; i < size; i++) addSlot(new Slot(storage, i, 0, 0));
        }
        TestMenu put(int index, Item item, int count) { storage.setItem(index, new ItemStack(item, count)); return this; }
        int count(Item item) { return slots.stream().map(Slot::getItem).filter(s -> s.is(item)).mapToInt(ItemStack::getCount).sum(); }
        int total() { return slots.stream().map(Slot::getItem).mapToInt(ItemStack::getCount).sum(); }
        @Override public boolean stillValid(Player player) { return valid; }
        @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    }
}
