package com.salts_inventory_update.server;

import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.internal.desktop.DesktopOutputSlots;
import com.salts_inventory_update.internal.desktop.InventorySortPlan;
import com.salts_inventory_update.internal.desktop.SmartInventoryOrder;
import com.salts_inventory_update.internal.desktop.DesktopFavorites;
import com.salts_inventory_update.network.DesktopPackets.*;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class InventorySortTest {
    private ServerPlayer player;
    private Object sessions;
    private final Comparator<ItemStack> order = (a, b) -> new SmartInventoryOrder().comparator().compare(a, b);

    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion(); Bootstrap.bootStrap();
    }

    @BeforeEach void setup() throws Exception {
        player = HeadlessFixtures.playerWithInventory();
        sessions = SortWindowsTest.construct("PlayerSessions");
    }

    private static SortWindowsTest.TestMenu menu(int size) { return new SortWindowsTest.TestMenu(size); }
    private List<ItemStack> plan(SortWindowsTest.TestMenu menu) {
        return InventorySortPlan.create(menu.slots, new SmartInventoryOrder().comparator()).orElseThrow();
    }
    private boolean execute(SortWindowsTest.TestMenu menu, List<Slot> slots) throws Throwable {
        Method method = Arrays.stream(DesktopContainerSessions.class.getDeclaredMethods())
            .filter(m -> m.getName().equals("executeInventorySort")).findFirst().orElseThrow();
        method.setAccessible(true);
        try { return (boolean) method.invoke(null, player, sessions, menu, slots, new SmartInventoryOrder().comparator()); }
        catch (InvocationTargetException e) { throw e.getCause(); }
    }

    @Test void categoriesPutResourcesFirstAndBulkTerrainLast() throws Exception {
        withTags(Items.DIAMOND, List.of("c:gems", "c:gems/diamond"), () -> {
            var menu = menu(9).put(0, Items.DIRT, 3).put(1, Items.OAK_PLANKS, 4).put(2, Items.BONE, 5)
                .put(3, Items.APPLE, 6).put(4, Items.DIAMOND_SWORD, 1).put(5, Items.IRON_INGOT, 7).put(6, Items.DIAMOND, 8);
            var sorted = plan(menu);
            assertEquals(List.of(Items.DIAMOND, Items.IRON_INGOT, Items.DIAMOND_SWORD, Items.APPLE, Items.BONE, Items.OAK_PLANKS, Items.DIRT),
                sorted.stream().filter(s -> !s.isEmpty()).map(ItemStack::getItem).toList());
        });
    }

    @Test void commonTagsRecognizeAnItemWithoutAnIngotIdentifier() throws Exception {
        withTags(Items.BONE, List.of("c:ingots", "c:ingots/test_metal"), () ->
            assertTrue(order.compare(new ItemStack(Items.BONE), new ItemStack(Items.APPLE)) < 0));
    }

    @Test void datapackCategoryOverrideTakesPrecedence() throws Exception {
        withTags(Items.DIRT, List.of("salts_inventory_update:sort/valuables"), () ->
            assertTrue(order.compare(new ItemStack(Items.DIRT), new ItemStack(Items.APPLE)) < 0));
    }

    @Test void materialFamiliesStayTogether() {
        var m = menu(4).put(0, Items.SPRUCE_PLANKS, 1).put(1, Items.OAK_LOG, 1)
            .put(2, Items.SPRUCE_LOG, 1).put(3, Items.OAK_PLANKS, 1);
        var sorted = plan(m);
        assertTrue(sorted.subList(0, 2).stream().allMatch(s -> s.is(Items.OAK_LOG) || s.is(Items.OAK_PLANKS)));
        assertTrue(sorted.subList(2, 4).stream().allMatch(s -> s.is(Items.SPRUCE_LOG) || s.is(Items.SPRUCE_PLANKS)));
    }

    @Test void favoritesArePartOfTheStackAndRespectExistingCustomData() {
        for (boolean custom : List.of(true, false)) {
            var original = new ItemStack(Items.DIAMOND, 11);
            if (custom) {
                var tag = new net.minecraft.nbt.CompoundTag();
                tag.putString("mod:owner", "Sam");
                original.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                    net.minecraft.world.item.component.CustomData.of(tag));
            }
            var marked = DesktopFavorites.toggled(original);
            assertFalse(DesktopFavorites.isFavorite(original));
            assertTrue(DesktopFavorites.isFavorite(marked));
            assertFalse(ItemStack.isSameItemSameComponents(original, marked));
            assertTrue(ItemStack.matches(original, DesktopFavorites.toggled(marked)));
            var half = marked.split(5);
            assertTrue(DesktopFavorites.isFavorite(half) && DesktopFavorites.isFavorite(marked));
            assertEquals(11, half.getCount() + marked.getCount());
        }
    }

    @Test void mergesStacksAndPreservesCustomComponents() {
        var m = menu(5).put(0, Items.IRON_INGOT, 40).put(1, Items.IRON_INGOT, 40).put(2, Items.IRON_INGOT, 5);
        m.slots.get(2).getItem().set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Keepsake"));
        var sorted = plan(m);
        assertEquals(85, sorted.stream().mapToInt(ItemStack::getCount).sum());
        assertEquals(List.of(64, 16, 5), sorted.stream().filter(s -> !s.isEmpty()).map(ItemStack::getCount).toList());
        assertEquals("Keepsake", sorted.get(2).getHoverName().getString());
        assertEquals(40, m.slots.get(0).getItem().getCount(), "Planning must not mutate live stacks");
    }

    @Test void damagedEquipmentRemainsDistinctAndBetterConditionComesFirst() {
        var m = menu(3).put(0, Items.DIAMOND_SWORD, 1).put(1, Items.IRON_SWORD, 1).put(2, Items.DIAMOND_SWORD, 1);
        m.slots.get(0).getItem().set(DataComponents.DAMAGE, 100);
        var sorted = plan(m);
        assertTrue(sorted.get(0).is(Items.DIAMOND_SWORD)); assertEquals(0, sorted.get(0).getDamageValue());
        assertEquals(100, sorted.get(1).getDamageValue()); assertTrue(sorted.get(2).is(Items.IRON_SWORD));
    }

    @Test void obeysPerSlotStackLimits() {
        var m = menu(3).put(0, Items.IRON_INGOT, 28);
        for (int i = 0; i < 3; i++) { final int index = i;
            m.slots.set(i, new Slot(m.storage, index, 0, 0) { @Override public int getMaxStackSize(ItemStack stack) { return 16; } });
        }
        assertEquals(List.of(16, 12, 0), plan(m).stream().map(ItemStack::getCount).toList());
    }

    /** Simulate an upgraded storage handler, whose count may exceed SimpleContainer's limit. */
    static SortWindowsTest.TestMenu storage(boolean upgraded, int... counts) {
        var type = HeadlessFixtures.menuType();
        if (upgraded) {
            DesktopMenuBindings.register(type, menu -> menu.slots.size(), false, null, null,
                new DesktopMenuBindings.GesturePolicy() {
                    @Override public int quickCraftMaxStackSize(AbstractContainerMenu menu, Slot slot, ItemStack stack) {
                        return slot.getMaxStackSize(stack);
                    }
                });
        }
        var storage = new SortWindowsTest.TestMenu(type, counts.length);
        for (int i = 0; i < counts.length; i++) {
            int count = counts[i];
            var slot = new Slot(storage.storage, i, 0, 0) {
                ItemStack stock = new ItemStack(Items.DIRT, count);
                @Override public int getMaxStackSize(ItemStack stack) { return 128; }
                @Override public ItemStack getItem() { return stock; }
                @Override public boolean mayPlace(ItemStack stack) { return stack.is(Items.DIRT); }
                @Override public void set(ItemStack stack) { stock = stack; }
            };
            slot.index = i;
            storage.slots.set(i, slot);
        }
        return storage;
    }

    @Test void sparseMaximumSizeStorageCanMergeAndSortWithoutPayingForUnchangedCells() throws Throwable {
        int size = com.salts_inventory_update.protocol.DesktopProtocol.MAX_OPEN_SESSION_ITEMS;
        var large = menu(size).put(size - 1, Items.DIRT, 30).put(size - 2, Items.DIRT, 20);
        assertTrue(execute(large, large.slots));
        assertEquals(50, large.getSlot(0).getItem().getCount());
        assertEquals(50, large.total());
        assertTrue(execute(large, large.slots));
        assertEquals(50, large.total());
    }

    @Test void excessiveSplitsAreRefusedBeforeAnyStorageWrite() throws Throwable {
        int size = com.salts_inventory_update.protocol.DesktopProtocol.MAX_OPEN_SESSION_ITEMS;
        var large = menu(size).put(size - 1, Items.DIRT, 64).put(size - 2, Items.DIRT, 64);
        int[] writes = {0};
        // Two occupied inputs are cheap to plan, but 128 one-item writes exceed the verification cap.
        for (int i = 0; i < 128; i++) {
            var cell = new Slot(large.storage, i, 0, 0) {
                @Override public int getMaxStackSize(ItemStack stack) { return 1; }
                @Override public void setByPlayer(ItemStack stack, ItemStack before) {
                    writes[0]++;
                    super.setByPlayer(stack, before);
                }
            };
            cell.index = i;
            large.slots.set(i, cell);
        }
        assertFalse(execute(large, large.slots));
        assertEquals(0, writes[0]);
        assertEquals(64, large.getSlot(size - 1).getItem().getCount());
        assertEquals(64, large.getSlot(size - 2).getItem().getCount());
        assertEquals(128, large.total());
    }

    @Test void upgradedSortKeepsOversizedStacksAndOrdinarySortKeepsTheItemLimit() throws Throwable {
        var upgraded = storage(true, 91, 69);
        assertTrue(execute(upgraded, upgraded.slots));
        assertEquals(128, upgraded.getSlot(0).getItem().getCount());
        assertEquals(32, upgraded.getSlot(1).getItem().getCount());
        assertEquals(160, upgraded.total());
        var ordinary = storage(false, 50, 45);
        assertTrue(execute(ordinary, ordinary.slots));
        assertEquals(64, ordinary.getSlot(0).getItem().getCount());
        assertEquals(31, ordinary.getSlot(1).getItem().getCount());
    }

    @Test void controllerAndServerAgreeOnOversizedAndVirtualDestinations() {
        var output = new ItemStack(Items.DIRT, 4);
        var upgraded = storage(true, 124);
        var ordinary = storage(false, 64);
        var type = HeadlessFixtures.menuType();
        DesktopMenuBindings.register(type, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
            @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) { return true; }
        }, false, null, null, null);
        var virtual = new SortWindowsTest.TestMenu(type, 1);
        for (var menu : List.of(upgraded, ordinary, virtual)) {
            assertEquals(menu == upgraded, DesktopOutputSlots.fits(player, menu, output, menu.slots, Slot::isActive));
            assertEquals(menu == upgraded, DesktopContainerSessions.craftOutputFits(player, menu, output, menu.slots));
        }
    }

    @Test void directedCraftUsesOnlyAuthorizedRoomForEachWholeBatch() {
        var dirt = new ItemStack(Items.DIRT, 4);
        var upgraded = storage(true, 124, 0);
        var batch = DesktopContainerSessions.contextualCraftTargets(player, upgraded, dirt, upgraded.slots, Map.of());
        assertEquals(List.of(upgraded.getSlot(0)), batch);
        assertTrue(DesktopContainerSessions.craftOutputFits(player, upgraded, dirt, batch));
        upgraded.getSlot(0).getItem().grow(1);
        assertFalse(DesktopContainerSessions.craftOutputFits(player, upgraded, dirt, batch));
        assertEquals(upgraded.slots,
            DesktopContainerSessions.contextualCraftTargets(player, upgraded, dirt, upgraded.slots, Map.of()));
        var sand = new ItemStack(Items.SAND, 4);
        assertTrue(DesktopContainerSessions.contextualCraftTargets(player, upgraded, sand, upgraded.slots, Map.of()).isEmpty());
        assertFalse(DesktopContainerSessions.craftOutputFits(player, upgraded, sand, upgraded.slots));
        var ordinary = storage(false, 64);
        assertTrue(DesktopContainerSessions.contextualCraftTargets(player, ordinary, dirt, ordinary.slots, Map.of()).isEmpty());
        assertFalse(DesktopContainerSessions.craftOutputFits(player, ordinary, dirt, ordinary.slots));
    }

    @Test void hoverClearUsesEachStorageMenusLimitAndRejectsPartialReturns() {
        var grid = menu(2).put(0, Items.DIRT, 1);
        var ordinary = storage(false, 64);
        var upgraded = storage(true, 64);
        var targets = new LinkedHashMap<Slot, AbstractContainerMenu>();
        targets.put(ordinary.getSlot(0), ordinary);
        assertNull(DesktopContainerSessions.planRecipeHoverClear(player, grid.slots, targets));
        targets.put(upgraded.getSlot(0), upgraded);
        var planned = DesktopContainerSessions.planRecipeHoverClear(player, grid.slots, targets);
        assertNotNull(planned);
        assertEquals(64, planned.sourceStacks().get(ordinary.getSlot(0)).getCount());
        assertEquals(65, planned.sourceStacks().get(upgraded.getSlot(0)).getCount());

        grid.put(1, Items.DIRT, 64);
        assertNull(DesktopContainerSessions.planRecipeHoverClear(player, grid.slots, targets));
        assertEquals(65, grid.total());
        assertEquals(64, ordinary.total());
        assertEquals(64, upgraded.total());
    }

    @Test void recipeSwapReturnsDisplacedItemsOnlyToAuthorizedStorage() {
        var grid = menu(1).put(0, Items.DIRT, 1);
        var ingredient = menu(1).put(0, Items.SAND, 2);
        var input = new RecipeTransfer.Requirement(grid.getSlot(0), List.of(new ItemStack(Items.SAND)));
        for (boolean upgraded : List.of(false, true)) {
            var storage = storage(upgraded, 64);
            var sources = DesktopContainerSessions.recipeSources(List.of(ingredient.getSlot(0), storage.getSlot(0)),
                Map.of(storage.getSlot(0), storage));
            var plan = RecipeTransfer.simulate(player, grid.slots, List.of(input), sources, false, 1);
            if (!upgraded) {
                assertNull(plan);
                assertEquals(1, grid.count(Items.DIRT));
                assertEquals(2, ingredient.total());
                assertEquals(64, storage.total());
                continue;
            }
            assertNotNull(plan);
            assertTrue(plan.commit());
            assertEquals(65, storage.count(Items.DIRT));
            assertEquals(1, grid.count(Items.SAND));
            assertEquals(1, ingredient.total());
        }
    }

    @Test void upgradedStorageDoesNotRaiseTheRecipeGridLimit() {
        var grid = storage(true, 0);
        var supply = storage(true, 100);
        var sources = DesktopContainerSessions.recipeSources(supply.slots, Map.of(supply.getSlot(0), supply));
        var input = new RecipeTransfer.Requirement(grid.getSlot(0), List.of(new ItemStack(Items.DIRT, 2)));
        var plan = RecipeTransfer.simulate(player, grid.slots, List.of(input), sources, true, 64);
        assertNotNull(plan);
        assertTrue(plan.commit());
        assertEquals(64, grid.total());
        assertEquals(36, supply.total());
    }

    @Test void hoverClearKeepsTheGridAndRestoresEarlierStorageWhenALaterSlotRefuses() {
        var grid = menu(1).put(0, Items.DIRT, 2);
        var storage = menu(2).put(0, Items.DIRT, 63);
        storage.slots.set(1, new Slot(storage.storage, 1, 0, 0) {
            @Override public void set(ItemStack stack) { /* refused by the backing handler */ }
        });
        var targets = new LinkedHashMap<Slot, AbstractContainerMenu>();
        targets.put(storage.getSlot(0), storage);
        targets.put(storage.getSlot(1), storage);
        var planned = DesktopContainerSessions.planRecipeHoverClear(player, grid.slots, targets);
        assertNotNull(planned);
        assertThrows(IllegalStateException.class, planned::commit);
        assertEquals(2, grid.count(Items.DIRT));
        assertEquals(63, storage.count(Items.DIRT));
        assertTrue(storage.getSlot(1).getItem().isEmpty());
    }

    @Test void rejectedHoverReturnStillHasItsItemForTheFallbackSlot() {
        var target = menu(2);
        target.slots.set(0, new Slot(target.storage, 0, 0, 0) {
            @Override public void set(ItemStack stack) { /* no write */ }
        });
        var borrowed = new ItemStack(Items.DIRT, 1);
        DesktopContainerSessions.insertHoverReturn(target, target.getSlot(0), borrowed);
        assertEquals(1, borrowed.getCount());
        DesktopContainerSessions.insertHoverReturn(target, target.getSlot(1), borrowed);
        assertTrue(borrowed.isEmpty());
        assertEquals(1, target.count(Items.DIRT));
    }

    @Test void throwingNotificationCannotDuplicateAnAlreadyReturnedItem() {
        var target = menu(1).put(0, Items.DIRT, 2);
        target.slots.set(0, new Slot(target.storage, 0, 0, 0) {
            @Override public void set(ItemStack stack) {
                super.set(stack);
                throw new IllegalStateException("notification failed");
            }
        });
        var borrowed = new ItemStack(Items.DIRT, 1);
        assertThrows(IllegalStateException.class, () ->
            DesktopContainerSessions.insertHoverReturn(target, target.getSlot(0), borrowed));
        assertTrue(borrowed.isEmpty());
        assertEquals(3, target.count(Items.DIRT));
    }

    @SuppressWarnings("unchecked")
    private void restoreBorrowedGrid(SortWindowsTest.TestMenu grid, SortWindowsTest.TestMenu origin) throws Exception {
        var open = sessions.getClass().getDeclaredField("sessions");
        open.setAccessible(true);
        ((Map<Integer, Object>) open.get(sessions)).put(7, HeadlessFixtures.serverSession(7, origin));
        var hover = SortWindowsTest.construct("RecipeHover", 1, 1L, grid, 0L);
        var field = hover.getClass().getDeclaredField("placements");
        field.setAccessible(true);
        var placements = (List<Object>) field.get(hover);
        for (int i = 0; i < grid.slots.size(); i++) {
            Slot target = grid.getSlot(i);
            placements.add(SortWindowsTest.construct("HoverPlacement", target, origin.getSlot(i),
                target.getItem().copy(), -1L, target.getItem()));
        }
        var restore = DesktopContainerSessions.class.getDeclaredMethod("restoreRecipeHoverIngredients",
            ServerPlayer.class, sessions.getClass(), hover.getClass());
        restore.setAccessible(true);
        try { restore.invoke(null, player, sessions, hover); }
        finally { assertTrue(placements.isEmpty(), "A second cleanup must not retry borrowed units"); }
    }

    @Test void hoverCancellationReturnsLastUnitToEmptyFilteredOrigin() throws Exception {
        var grid = menu(1).put(0, Items.DIRT, 1);
        var origin = storage(true, 0);
        assertFalse(origin.getSlot(0).mayPlace(ItemStack.EMPTY));
        restoreBorrowedGrid(grid, origin);
        assertEquals(0, grid.total());
        assertEquals(1, origin.count(Items.DIRT));
        assertEquals(0, player.getInventory().countItem(Items.DIRT));
    }

    @Test void failedHoverRemovalLeavesUntouchedItemsInGridAndContinuesCleanup() {
        var grid = menu(2).put(0, Items.DIRT, 1).put(1, Items.SAND, 1);
        var origin = menu(2);
        grid.slots.set(0, new Slot(grid.storage, 0, 0, 0) {
            @Override public ItemStack remove(int amount) { throw new IllegalStateException("blocked"); }
        });
        var failure = assertThrows(InvocationTargetException.class, () -> restoreBorrowedGrid(grid, origin)).getCause();
        assertEquals("blocked", failure.getMessage());
        assertEquals(1, grid.count(Items.DIRT));
        assertEquals(0, origin.count(Items.DIRT));
        assertEquals(0, player.getInventory().countItem(Items.DIRT));
        assertEquals(0, grid.count(Items.SAND));
        assertEquals(1, origin.count(Items.SAND));
    }

    @Test void failedCraftingNotificationReturnsAlreadyRemovedHoverIngredientWithComponents() {
        var grid = new SortWindowsTest.TestMenu(1) {
            @Override public void slotsChanged(net.minecraft.world.Container container) {
                if (container.isEmpty()) throw new IllegalStateException("crafting update");
            }
        };
        var input = new TransientCraftingContainer(grid, 1, 1);
        var borrowed = new ItemStack(Items.DIRT);
        borrowed.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Borrowed"));
        input.setItem(0, borrowed.copy());
        grid.slots.set(0, new Slot(input, 0, 0, 0));
        var origin = menu(1);
        var failure = assertThrows(InvocationTargetException.class, () -> restoreBorrowedGrid(grid, origin)).getCause();
        assertEquals("crafting update", failure.getMessage());
        assertTrue(input.isEmpty());
        assertTrue(ItemStack.matches(borrowed, origin.getSlot(0).getItem()));
        assertEquals(0, player.getInventory().countItem(Items.DIRT));
    }

    @Test void partialHoverRemovalFailureReturnsOnlyTheObservedDecrease() {
        var grid = menu(1).put(0, Items.DIRT, 3);
        var origin = menu(1);
        grid.slots.set(0, new Slot(grid.storage, 0, 0, 0) {
            @Override public ItemStack remove(int amount) {
                super.remove(1);
                throw new IllegalStateException("partial");
            }
        });
        var failure = assertThrows(InvocationTargetException.class, () -> restoreBorrowedGrid(grid, origin)).getCause();
        assertEquals("partial", failure.getMessage());
        assertEquals(2, grid.count(Items.DIRT));
        assertEquals(1, origin.count(Items.DIRT));
        assertEquals(0, player.getInventory().countItem(Items.DIRT));
    }

    @Test void hoverRemovalAccountsForActualGridChangesEvenWhenSlotsMisreportThem() throws Exception {
        var grid = menu(3).put(0, Items.DIRT, 1).put(1, Items.SAND, 1).put(2, Items.GRAVEL, 2);
        var origin = menu(3);
        grid.slots.set(0, new Slot(grid.storage, 0, 0, 0) {
            @Override public ItemStack remove(int amount) {
                super.remove(amount);
                return ItemStack.EMPTY;
            }
        });
        grid.slots.set(1, new Slot(grid.storage, 1, 0, 0) {
            @Override public ItemStack remove(int amount) { return getItem().copy(); }
        });
        grid.slots.set(2, new Slot(grid.storage, 2, 0, 0) {
            @Override public ItemStack remove(int amount) {
                super.remove(1);
                return getItem(); // a live reference to the remaining stack
            }
        });
        restoreBorrowedGrid(grid, origin);
        assertEquals(0, grid.count(Items.DIRT));
        assertEquals(1, origin.count(Items.DIRT));
        assertEquals(1, grid.count(Items.SAND));
        assertEquals(0, origin.count(Items.SAND));
        assertEquals(0, player.getInventory().countItem(Items.SAND));
        assertEquals(1, grid.count(Items.GRAVEL));
        assertEquals(1, origin.count(Items.GRAVEL));
    }

    @Test void hoverRemovalNeverInfersBorrowedUnitsFromAReplacedStack() throws Exception {
        var grid = menu(2).put(0, Items.DIRT, 1).put(1, Items.SAND, 1);
        var origin = menu(2);
        for (int i = 0; i < 2; i++) {
            grid.slots.set(i, new Slot(grid.storage, i, 0, 0) {
                @Override public ItemStack remove(int amount) {
                    ItemStack removed = super.remove(amount);
                    set(new ItemStack(Items.GRAVEL));
                    return getContainerSlot() == 0 ? ItemStack.EMPTY : removed;
                }
            });
        }
        restoreBorrowedGrid(grid, origin);
        assertEquals(2, grid.count(Items.GRAVEL));
        assertEquals(0, origin.count(Items.DIRT));
        assertEquals(1, origin.count(Items.SAND));
        assertEquals(0, player.getInventory().countItem(Items.DIRT));
    }

    @Test void failingHoverNotificationsStillReturnEveryUnitAndReportTheFailures() {
        var grid = menu(3).put(0, Items.DIRT, 1).put(1, Items.SAND, 1).put(2, Items.GRAVEL, 1);
        var origin = menu(3);
        for (int i = 0; i < 2; i++) {
            origin.slots.set(i, new Slot(origin.storage, i, 0, 0) {
                @Override public void set(ItemStack stack) {
                    super.set(stack);
                    throw new IllegalStateException("notification " + getContainerSlot());
                }
            });
        }
        var failure = assertThrows(InvocationTargetException.class, () -> restoreBorrowedGrid(grid, origin)).getCause();
        assertEquals("notification 0", failure.getMessage());
        assertEquals(1, failure.getSuppressed().length);
        assertEquals("notification 1", failure.getSuppressed()[0].getMessage());
        assertEquals(0, grid.total());
        assertEquals(3, origin.total());
        assertTrue(origin.getSlot(2).getItem().is(Items.GRAVEL));
        assertEquals(0, player.getInventory().countItem(Items.DIRT));
        assertEquals(0, player.getInventory().countItem(Items.SAND));
    }

    @Test void throwingBeforeHoverWriteUsesFallbackStorageAndReportsFailure() {
        var grid = menu(1).put(0, Items.DIRT, 1);
        var origin = menu(1);
        origin.slots.set(0, new Slot(origin.storage, 0, 0, 0) {
            @Override public void set(ItemStack stack) { throw new IllegalStateException("unavailable"); }
        });
        var failure = assertThrows(InvocationTargetException.class, () -> restoreBorrowedGrid(grid, origin)).getCause();
        assertEquals("unavailable", failure.getMessage());
        assertEquals(0, grid.total());
        assertEquals(0, origin.total());
        assertEquals(1, player.getInventory().countItem(Items.DIRT));
    }

    @Test void hoverCancellationCanReturnTheBorrowedItemAboveTheVanillaLimit() {
        var returning = new ItemStack(Items.DIRT, 1);
        var ordinary = storage(false, 64);
        DesktopContainerSessions.insertHoverReturn(ordinary, ordinary.getSlot(0), returning);
        assertEquals(64, ordinary.total());
        assertEquals(1, returning.getCount());
        var upgraded = storage(true, 64);
        DesktopContainerSessions.insertHoverReturn(upgraded, upgraded.getSlot(0), returning);
        assertEquals(65, upgraded.total());
        assertTrue(returning.isEmpty());
        var full = storage(true, 128);
        var extra = new ItemStack(Items.DIRT, 1);
        DesktopContainerSessions.insertHoverReturn(full, full.getSlot(0), extra);
        assertEquals(128, full.total());
        assertEquals(1, extra.getCount());
    }

    @Test void impossibleRestrictedLayoutIsRefusedWithoutChangingContents() {
        var m = menu(2).put(0, Items.IRON_INGOT, 64).put(1, Items.IRON_INGOT, 64);
        m.slots.set(1, new Slot(m.storage, 1, 0, 0) { @Override public boolean mayPlace(ItemStack stack) { return false; } });
        assertTrue(InventorySortPlan.create(m.slots, order).isEmpty()); assertEquals(128, m.total());
    }

    @Test void fullInventorySortIsIdempotentAndConservesEveryStack() throws Throwable {
        var m = menu(4).put(0, Items.DIRT, 64).put(1, Items.IRON_INGOT, 40).put(2, Items.GRAVEL, 3).put(3, Items.IRON_INGOT, 40);
        assertTrue(execute(m, m.slots));
        var first = m.slots.stream().map(s -> s.getItem().copy()).toList();
        assertTrue(execute(m, m.slots));
        for (int i = 0; i < first.size(); i++) assertTrue(ItemStack.matches(first.get(i), m.slots.get(i).getItem()));
        assertEquals(147, m.total()); assertEquals(80, m.count(Items.IRON_INGOT));
    }

    @Test void protectedSlotsAreNotRearranged() throws Throwable {
        var m = menu(3).put(0, Items.DIRT, 10).put(1, Items.IRON_INGOT, 5).put(2, Items.BONE, 9);
        assertTrue(execute(m, List.of(m.slots.get(0), m.slots.get(1))));
        assertTrue(m.slots.get(2).getItem().is(Items.BONE)); assertEquals(9, m.slots.get(2).getItem().getCount());
    }

    @Test void callbackChangingProtectedNeighbourRollsBack() {
        var m = menu(3).put(0, Items.DIRT, 10).put(1, Items.IRON_INGOT, 5).put(2, Items.BONE, 9);
        boolean[] fired = {false};
        m.slots.set(0, new Slot(m.storage, 0, 0, 0) {
            @Override public void setByPlayer(ItemStack stack, ItemStack before) {
                super.setByPlayer(stack, before);
                if (!fired[0]) { fired[0] = true; m.put(2, Items.DIRT, 1); }
            }
        });
        assertThrows(IllegalStateException.class, () -> execute(m, List.of(m.slots.get(0), m.slots.get(1))));
        assertEquals(10, m.count(Items.DIRT)); assertEquals(5, m.count(Items.IRON_INGOT)); assertEquals(9, m.count(Items.BONE));
    }

    @Test void nonemptyCursorDoesNotSort() throws Throwable {
        var m = menu(2).put(0, Items.DIRT, 10).put(1, Items.IRON_INGOT, 5);
        player.inventoryMenu.setCarried(new ItemStack(Items.APPLE));
        assertFalse(execute(m, m.slots)); assertTrue(m.slots.get(0).getItem().is(Items.DIRT));
    }

    @Test void malformedPayloadIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new DesktopSortInventoryPayload(1, 0, 1, new DesktopSessionReference(0, 1, 0)));
        assertThrows(IllegalArgumentException.class, () -> new DesktopSortInventoryPayload(1, 1, 0, new DesktopSessionReference(0, 1, 0)));
        assertThrows(IllegalArgumentException.class, () -> new DesktopSortInventoryPayload(1, 1, 1, null));
    }


    @Test void emptyStorageCellsNeedNoPickupPermissionToReceiveSortedItems() throws Throwable {
        var m = menu(4).put(2, Items.DIRT, 10).put(3, Items.IRON_INGOT, 5);
        for (int i = 0; i < 4; i++) {
            m.slots.set(i, new Slot(m.storage, i, 0, 0) {
                @Override public boolean mayPickup(Player player) { return hasItem(); }
            });
        }
        assertTrue(execute(m, m.slots));
        assertTrue(m.slots.get(0).hasItem()); assertTrue(m.slots.get(1).hasItem());
        assertFalse(m.slots.get(2).hasItem()); assertFalse(m.slots.get(3).hasItem());
        assertEquals(15, m.total()); assertEquals(5, m.count(Items.IRON_INGOT));
    }

    @Test void occupiedCellsWithoutPickupPermissionStillRejectSorting() {
        var m = menu(2).put(0, Items.DIRT, 10).put(1, Items.IRON_INGOT, 5);
        m.slots.set(0, new Slot(m.storage, 0, 0, 0) {
            @Override public boolean mayPickup(Player player) { return false; }
        });
        assertThrows(IllegalStateException.class, () -> execute(m, m.slots));
        assertEquals(10, m.slots.get(0).getItem().getCount());
        assertTrue(m.slots.get(0).getItem().is(Items.DIRT));
        assertEquals(15, m.total());
    }

    private static void withTags(Item item, List<String> tags, Runnable check) throws Exception {
        var holder = item.builtInRegistryHolder(); var original = holder.tags().toList();
        Method bind = Holder.Reference.class.getDeclaredMethod("bindTags", Collection.class); bind.setAccessible(true);
        try {
            bind.invoke(holder, tags.stream().map(id -> TagKey.create(Registries.ITEM, ResourceLocation.parse(id))).toList());
            check.run();
        } finally { bind.invoke(holder, original); }
    }

    @Test void seededMixedNativeSortingPreservesEveryNamedItemAndProtectedCell() throws Throwable {
        var keys = new java.util.ArrayList<ItemStack>();
        for (var item : java.util.List.of(Items.DIRT, Items.IRON_INGOT, Items.BONE, Items.OAK_PLANKS)) {
            for (int variant = 0; variant < 3; variant++) {
                var key = new ItemStack(item, 1);
                var name = net.minecraft.network.chat.Component.literal("Regression variant " + variant);
                try { ItemStack.class.getMethod("setHoverName", net.minecraft.network.chat.Component.class).invoke(key, name); }
                catch (NoSuchMethodException modern) {
                    var type = Class.forName("net.minecraft.core.component.DataComponentType");
                    var component = Class.forName("net.minecraft.core.component.DataComponents").getField("CUSTOM_NAME").get(null);
                    ItemStack.class.getMethod("set", type, Object.class).invoke(key, component, name);
                }
                keys.add(key);
            }
        }
        int successful = 0;
        for (int seed = 0; seed < 80; seed++) {
            var random = new java.util.Random(0x51A7L + seed);
            var m = menu(27); var mutable = new java.util.ArrayList<Slot>();
            for (int i = 0; i < m.slots.size(); i++) {
                final int index = i, limit = seed == 0 ? 64 : 16 << random.nextInt(3);
                var key = keys.get(random.nextInt(keys.size()));
                if (random.nextInt(3) != 0) m.storage.setItem(i, key.copyWithCount(1 + random.nextInt(limit)));
                final boolean restricted = seed != 0 && i % 5 == 0;
                var slot = new Slot(m.storage, index, 0, 0) {
                    @Override public int getMaxStackSize(ItemStack stack) { return limit; }
                    @Override public boolean mayPlace(ItemStack stack) { return !restricted || stack.is(key.getItem()); }
                };
                m.slots.set(i, slot);
                if (seed == 0 || i % 7 != 0) mutable.add(slot);
            }
            var before = m.slots.stream().map(s -> s.getItem().copy()).toList();
            boolean sorted = execute(m, mutable);
            if (sorted) successful++;
            for (var key : keys) {
                int expected = before.stream().filter(s -> !s.isEmpty() && ItemStack.matches(s.copyWithCount(1), key)).mapToInt(ItemStack::getCount).sum();
                int actual = m.slots.stream().map(Slot::getItem).filter(s -> !s.isEmpty() && ItemStack.matches(s.copyWithCount(1), key)).mapToInt(ItemStack::getCount).sum();
                assertEquals(expected, actual, "Named-item ledger at seed " + seed);
            }
            for (int i = 0; i < m.slots.size(); i++) {
                var slot = m.slots.get(i); var stack = slot.getItem();
                assertTrue(stack.isEmpty() || keys.stream().anyMatch(k -> ItemStack.matches(stack.copyWithCount(1), k)), "No new item or metadata");
                assertTrue(stack.isEmpty() || stack.getCount() <= slot.getMaxStackSize(stack), "Native cell capacity");
                if (!sorted || !mutable.contains(slot)) assertTrue(ItemStack.matches(before.get(i), stack), "Refusal and protected-cell immutability");
            }
            if (sorted) {
                var first = m.slots.stream().map(s -> s.getItem().copy()).toList();
                assertTrue(execute(m, mutable), "A successful layout can be sorted again");
                for (int i = 0; i < first.size(); i++) assertTrue(ItemStack.matches(first.get(i), m.slots.get(i).getItem()), "Sorting idempotence");
            }
        }
        assertTrue(successful > 0, "The scenarios exercise successful sorting as well as safe refusals");
    }
}
