package com.salts_inventory_update.client;

import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe;
import com.salts_inventory_update.api.client.recipebrowser.RecipeIngredientOptions;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises the production screen without opening a game window or connecting a server. */
final class DesktopSlotGesturesTest {
    private static final boolean MOUSE_1211 = com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1");

    @BeforeAll
    static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        com.salts_inventory_update.functionaltest.HeadlessItemDefaults.bindStackCapacity();
    }

    @Test
    void suppressedReleaseCannotEraseAnInventoryDragOrTheDoubleClickAnchor() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(MOUSE_1211);
        var screen = screen(10);
        var menu = new TestMenu(2);
        var hits = window(screen, menu, 5, 10);
        press(screen, hits.get(0));
        Object anchor = nested("SlotKey", 5, 0);
        set(screen, "lastInventoryDragSlot", anchor);
        set(screen, "lastPrimitiveClickSlotKey", anchor);
        assertEquals(true, invoke(screen, "mouseClicked", 0.0, 0.0, 1));
        assertEquals(true, invoke(screen, "mouseReleased", 0.0, 0.0, 1));
        assertSame(anchor, get(screen, "lastInventoryDragSlot"));
        assertSame(anchor, get(screen, "lastPrimitiveClickSlotKey"));
        hover(screen, hits.get(1), 1.0);
        assertNotNull(get(screen, "dragDistribution"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void aSuppressedButtonCannotTakeOverAfterTheShelfIsReleased(int owner) throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(MOUSE_1211);
        var screen = screen(0);
        var shelves = (RecipeShelves)get(screen, "shelves");
        shelves.pressed = owner;
        int other = 1 - owner;
        assertEquals(true, invoke(screen, "mouseClicked", 80.0, 90.0, other));
        assertEquals(owner, shelves.pressed);
        assertEquals(true, invoke(screen, "mouseReleased", 80.0, 90.0, owner));
        assertEquals(-1, shelves.pressed);
        assertEquals(true, invoke(screen, "mouseDragged", 80.0, 92.0, other, 0.0, 2.0));
        assertEquals(true, invoke(screen, "mouseReleased", 80.0, 92.0, other));
        assertTrue(((java.util.Set<?>)get(screen, "suppressedPointerButtons")).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void aRecipeLayoutReceivesOnlyItsOwnRelease(int owner) throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(MOUSE_1211);
        var screen = screen(0);
        window(screen, new TestMenu(1), 5, 10);
        var panel = ((List<?>) get(screen, "windows")).get(0);
        set(screen, "draggingJeiRecipeLayoutWindow", panel);
        set(screen, "draggingJeiRecipeLayoutButton", owner);
        assertEquals(true, invoke(screen, "mouseReleased", 0.0, 0.0, 1 - owner));
        assertSame(panel, get(screen, "draggingJeiRecipeLayoutWindow"));
        assertEquals(owner, get(screen, "draggingJeiRecipeLayoutButton"));
    }

    @Test
    void cameraHandoffDisarmsAnOutstandingClosePress() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(MOUSE_1211);
        var screen = screen(0);
        window(screen, new TestMenu(1), 5, 10);
        var panel = ((List<?>) get(screen, "windows")).get(0);
        set(screen, "pressedControlWindow", panel);
        set(screen, "pressedControl", WindowControl.CLOSE);
        set(screen, "pressedCloseTargets", List.of(panel));
        assertEquals(true, invoke(screen, "mouseClicked", 0.0, 0.0, 1));
        assertEquals(true, invoke(screen, "mouseReleased", 0.0, 0.0, 1));
        assertSame(panel, get(screen, "pressedControlWindow"));
        invoke(screen, "setCameraControl", true);
        invoke(screen, "setCameraControl", false);
        assertNull(get(screen, "pressedControlWindow"));
        assertNull(get(screen, "pressedControl"));
        assertEquals(List.of(), get(screen, "pressedCloseTargets"));
    }

    @Test
    void earlierPlacementReplyDoesNotEraseTheNextClick() throws Exception {
        InventoryDesktopScreen screen = screen(32);
        TestMenu menu = new TestMenu(1);
        press(screen, hit(menu, 0));
        Object pending = get(screen, "pendingSlotClick");

        screen.setSharedCarried(new ItemStack(Items.DIRT, 31));
        assertSame(pending, get(screen, "pendingSlotClick"));
        invoke(screen, "completePendingSlotClick");
        assertNull(get(screen, "pendingSlotClick"));
        assertEquals(2, get(screen, "nextDebugClickId"), "The release must still dispatch its click");
    }

    @Test
    void countReplyPreservesDragAndLimitsTargetsToTheRemainingItems() throws Exception {
        InventoryDesktopScreen screen = screen(32);
        TestMenu menu = new TestMenu(5);
        press(screen, hit(menu, 0));
        Object drag = immediateDrag(AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE);
        for (int i = 0; i < 5; i++) invoke(drag, "add", hit(menu, i));
        set(screen, "dragDistribution", drag);

        screen.setSharedCarried(new ItemStack(Items.DIRT, 3));
        assertSame(drag, get(screen, "dragDistribution"));
        List<?> targets = (List<?>) invoke(screen, "previewDragTargets", drag);
        assertEquals(3, targets.size());
        assertEquals(0, invoke(screen, "dragPreviewRemaining", drag, targets));
        if (MOUSE_1211) {
            assertNotNull(invoke(screen, "dragSlotPreview", menu.getSlot(2)));
            assertNull(invoke(screen, "dragSlotPreview", menu.getSlot(3)), "A removed target must lose its preview");
        }
    }

    @Test
    void ingredientOptionsProtectOnlyTheCoveredSlotsUntilModifierRelease() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(MOUSE_1211);
        var screen = screen(0);
        var menu = new TestMenu(2);
        var hits = window(screen, menu, 5, 10);
        double x = (int) invoke(hits.get(0), "x") + 2;
        double y = (int) invoke(hits.get(0), "y") + 2;
        var grid = new RecipeIngredientOptions<Object>() {
            boolean held = true;
            public boolean held() { return held; }
            public boolean contains(double px, double py) { return Math.abs(x - px) < 8 && Math.abs(y - py) < 8; }
            public RecipeBrowserEntry ingredient(double px, double py) { return null; }
            public void draw(Object graphics, int px, int py) {}
            public void scroll(double delta) {}
            public boolean startDrag(double px, double py) { return false; }
            public void drag(double py) {}
            public void stopDrag() {}
        };
        var recipe = new RecipeBrowserRecipe("id", "type", null, 116, 54, "table", "layout");
        invoke(get(screen, "recipePin"), "open", new JeiRecipeLayoutPlacement(recipe, 200, 50, 0), grid);
        assertNull(invoke(screen, "slotAt", x, y));
        assertSame(menu.getSlot(1), invoke(invoke(screen, "slotAt", x + InventoryDesktopScreen.SLOT_SIZE, y), "slot"));
        grid.held = false;
        assertSame(menu.getSlot(0), invoke(invoke(screen, "slotAt", x, y), "slot"));
    }

    @Test
    void deferredClicksResolveLogicalSlotsIncludingExternalUpgrades() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(MOUSE_1211);
        var type = HeadlessFixtures.<TestMenu>menuType();
        var menu = new TestMenu(type, 1);
        var screen = screen(16);
        window(screen, menu, 5, 10);
        var upgrade = new Slot(new SimpleContainer(1), 0, -22, 0);
        var logical = new ArrayList<>(List.of(upgrade, menu.getSlot(0)));
        DesktopMenuBindings.register(type, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu ignored) { return logical.size(); }
            @Override public Slot slot(AbstractContainerMenu ignored, int id) { return logical.get(id); }
        }, false);
        Object key = nested("SlotKey", 5, 1);
        assertSame(upgrade, invoke(invoke(screen, "slotHit", nested("SlotKey", 5, 0)), "slot"));
        assertSame(menu.getSlot(0), invoke(invoke(screen, "slotHit", key), "slot"));
        logical.remove(0);
        assertNull(invoke(screen, "slotHit", key), "An out-of-date upgrade slot must no longer resolve");
    }

    @Test
    void storageUpgradePreviewUsesTheMenuCapacityAndDistributionPolicy() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(MOUSE_1211);
        var type = HeadlessFixtures.<TestMenu>menuType();
        DesktopMenuBindings.register(type, menu -> menu.slots.size(), false, null, null, new DesktopMenuBindings.GesturePolicy() {
            @Override public boolean canQuickCraft(AbstractContainerMenu menu, Slot slot, ItemStack carried) { return true; }
            @Override public int quickCraftMaxStackSize(AbstractContainerMenu menu, Slot slot, ItemStack carried) { return 128; }
            @Override public int quickCraftPlaceCount(AbstractContainerMenu menu, Slot slot, int count, int mode, ItemStack carried) {
                return slot.index == 0 ? 6 : 10;
            }
        });
        var screen = screen(16);
        var menu = new TestMenu(type, 2, 128);
        menu.getSlot(0).set(new ItemStack(Items.DIRT, 63));
        menu.getSlot(1).set(new ItemStack(Items.DIRT, 64));
        var drag = immediateDrag(AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE);
        for (int i = 0; i < 2; i++) invoke(drag, "add", hit(menu, i));
        set(screen, "dragDistribution", drag);
        var first = invoke(screen, "dragSlotPreview", menu.getSlot(0));
        var second = invoke(screen, "dragSlotPreview", menu.getSlot(1));
        assertEquals(69, ((ItemStack) invoke(first, "stack")).getCount());
        assertEquals(74, ((ItemStack) invoke(second, "stack")).getCount());
        assertEquals(0, invoke(screen, "dragPreviewRemaining", drag, invoke(screen, "previewDragTargets", drag)));
        assertEquals(63, menu.getSlot(0).getItem().getCount());
        assertEquals(64, menu.getSlot(1).getItem().getCount());
    }

    @Test
    void dragPreviewRespectsPhysicalCapacityAndSharesTheRemainingCursorAcrossPolicies() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(MOUSE_1211);
        var type = HeadlessFixtures.<TestMenu>menuType();
        DesktopMenuBindings.register(type, menu -> menu.slots.size(), false, null, null, new DesktopMenuBindings.GesturePolicy() {
            @Override public boolean canQuickCraft(AbstractContainerMenu menu, Slot slot, ItemStack carried) { return true; }
            @Override public int quickCraftMaxStackSize(AbstractContainerMenu menu, Slot slot, ItemStack carried) { return 128; }
            @Override public int quickCraftPlaceCount(AbstractContainerMenu menu, Slot slot, int count, int mode, ItemStack carried) {
                return 8;
            }
        });
        var screen = screen(10);
        var menu = new TestMenu(type, 4);
        menu.getSlot(0).set(new ItemStack(Items.DIRT, 63));
        menu.getSlot(3).set(new ItemStack(Items.DIRT, 64));
        Object drag = immediateDrag(AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE);
        for (int i = 0; i < 4; i++) invoke(drag, "add", hit(menu, i));
        set(screen, "dragDistribution", drag);
        var targets = (List<?>) invoke(screen, "previewDragTargets", drag);
        assertEquals(3, targets.size());
        int[] expected = {64, 8, 1};
        for (int i = 0; i < expected.length; i++) {
            Object preview = invoke(screen, "dragSlotPreview", menu.getSlot(i));
            assertEquals(expected[i], ((ItemStack) invoke(preview, "stack")).getCount());
        }
        assertNull(invoke(screen, "dragSlotPreview", menu.getSlot(3)));
        assertEquals(0, invoke(screen, "dragPreviewRemaining", drag, targets));
        assertEquals(10, ((ItemStack) get(screen, "sharedCarried")).getCount());
    }

    @Test
    void emptyCursorCancelsPlacementAndDrag() throws Exception {
        InventoryDesktopScreen screen = screen(2);
        press(screen, hit(new TestMenu(1), 0));
        set(screen, "dragDistribution", immediateDrag(AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE));
        screen.setSharedCarried(ItemStack.EMPTY);
        assertNull(get(screen, "pendingSlotClick"));
        assertNull(get(screen, "dragDistribution"));
    }

    @Test
    void aDifferentItemCancelsTheOldPlacement() throws Exception {
        InventoryDesktopScreen screen = screen(2);
        press(screen, hit(new TestMenu(1), 0));
        screen.setSharedCarried(new ItemStack(Items.SAND, 2));
        assertNull(get(screen, "pendingSlotClick"));
    }

    @Test
    void changedItemMetadataCancelsTheOldPlacement() throws Exception {
        InventoryDesktopScreen screen = screen(2);
        press(screen, hit(new TestMenu(1), 0));
        ItemStack renamed = new ItemStack(Items.DIRT, 2);
        var name = net.minecraft.network.chat.Component.literal("Different cursor item");
        try {
            ItemStack.class.getMethod("setHoverName", net.minecraft.network.chat.Component.class).invoke(renamed, name);
        } catch (NoSuchMethodException ignored) {
            Class<?> type = Class.forName("net.minecraft.core.component.DataComponentType");
            Object key = Class.forName("net.minecraft.core.component.DataComponents").getField("CUSTOM_NAME").get(null);
            ItemStack.class.getMethod("set", type, Object.class).invoke(renamed, key, name);
        }
        screen.setSharedCarried(renamed);
        assertNull(get(screen, "pendingSlotClick"));
    }

    @Test
    void cloneDragCanStillFillMoreSlotsThanTheCursorCount() throws Exception {
        InventoryDesktopScreen screen = screen(1);
        TestMenu menu = new TestMenu(5);
        Object drag = immediateDrag(AbstractContainerMenu.QUICKCRAFT_TYPE_CLONE);
        for (int i = 0; i < 5; i++) invoke(drag, "add", hit(menu, i));
        List<?> targets = (List<?>) invoke(screen, "previewDragTargets", drag);
        assertEquals(5, targets.size());
        if (MOUSE_1211) assertEquals(1, invoke(screen, "dragPreviewRemaining", drag, targets));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void movementInsideTheStartingSlotStaysAnOrdinaryClick(int buttonIndex) throws Exception {
        InventoryDesktopScreen screen = screen(32);
        List<?> hits = window(screen, new TestMenu(2), 5, 10);
        Object start = hits.get(0);
        press(screen, start, mouseButton(buttonIndex));
        Object pending = get(screen, "pendingSlotClick");

        for (double offset : new double[]{2.0D, 8.0D, 15.0D}) {
            hover(screen, start, offset);
            assertSame(pending, get(screen, "pendingSlotClick"));
            assertNull(get(screen, "dragDistribution"), "Motion within one slot must not start distribution");
            assertNull(invoke(screen, "activeDragPreview"));
            assertNull(invoke(screen, "dragSlotPreview", invoke(start, "slot")));
        }

        invoke(screen, "completePendingSlotClick");
        assertEquals(2, get(screen, "nextDebugClickId"), "Release must dispatch the ordinary placement click");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void enteringASecondSlotStartsDragAndReturningDoesNotCancelIt(int buttonIndex) throws Exception {
        InventoryDesktopScreen screen = screen(32);
        List<?> hits = window(screen, new TestMenu(2), 5, 10);
        press(screen, hits.get(0), mouseButton(buttonIndex));

        hover(screen, hits.get(1), 2.0D);
        Object drag = get(screen, "dragDistribution");
        assertNotNull(drag);
        assertEquals(2, invoke(drag, "size"));
        assertSame(drag, invoke(screen, "activeDragPreview"));
        List<?> targets = (List<?>) invoke(screen, "previewDragTargets", drag);
        assertEquals(buttonIndex == 0 ? 0 : 30, invoke(screen, "dragPreviewRemaining", drag, targets));

        hover(screen, hits.get(0), 8.0D);
        assertSame(drag, get(screen, "dragDistribution"));
        assertEquals(2, invoke(drag, "size"), "Revisiting a slot must not duplicate its target");
    }

    @Test
    void leavingTheSlotAndReturningWithoutAnotherTargetStaysAClick() throws Exception {
        InventoryDesktopScreen screen = screen(32);
        Object start = window(screen, new TestMenu(2), 5, 10).get(0);
        press(screen, start);

        // Window padding is outside every slot, but still inside the window.
        dragTo(screen, 12.0D, (double) (int) invoke(start, "y") + 2.0D);
        assertNull(get(screen, "dragDistribution"));
        hover(screen, start, 8.0D);
        assertNull(get(screen, "dragDistribution"));
        invoke(screen, "completePendingSlotClick");
        assertEquals(2, get(screen, "nextDebugClickId"));
    }

    @Test
    void anIncompatibleSecondSlotDoesNotStartDrag() throws Exception {
        InventoryDesktopScreen screen = screen(32);
        TestMenu menu = new TestMenu(2);
        menu.slots.get(1).set(new ItemStack(Items.SAND, 1));
        List<?> hits = window(screen, menu, 5, 10);
        press(screen, hits.get(0));

        hover(screen, hits.get(1), 2.0D);
        assertNull(get(screen, "dragDistribution"));
        hover(screen, hits.get(0), 2.0D);
        assertNull(get(screen, "dragDistribution"));
        invoke(screen, "completePendingSlotClick");
        assertEquals(2, get(screen, "nextDebugClickId"));
    }

    @Test
    void anUnacceptedSecondTargetDoesNotReplaceThePendingClick() throws Exception {
        InventoryDesktopScreen screen = screen(1);
        List<?> hits = window(screen, new TestMenu(2), 5, 10);
        press(screen, hits.get(0));

        hover(screen, hits.get(1), 2.0D);
        assertNull(get(screen, "dragDistribution"), "One carried item cannot be distributed to two slots");
        assertNull(invoke(screen, "activeDragPreview"));
        invoke(screen, "completePendingSlotClick");
        assertEquals(2, get(screen, "nextDebugClickId"));
    }

    @Test
    void equalSlotIndexesInDifferentWindowsAreDistinctTargets() throws Exception {
        InventoryDesktopScreen screen = screen(32);
        Object first = window(screen, new TestMenu(1), 5, 10).get(0);
        Object second = window(screen, new TestMenu(1), 6, 100).get(0);
        press(screen, first);

        hover(screen, second, 2.0D);
        Object drag = get(screen, "dragDistribution");
        assertNotNull(drag);
        assertEquals(2, invoke(drag, "size"));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 7, 17, 32, 63, 64})
    void crossMenuPreviewConservesItemsAtCapacityAndRejectsOtherItemTypes(int count) throws Exception {
        InventoryDesktopScreen screen = screen(count);
        TestMenu almostFull = new TestMenu(1), empty = new TestMenu(1), incompatible = new TestMenu(1);
        almostFull.slots.get(0).set(new ItemStack(Items.DIRT, 63));
        incompatible.slots.get(0).set(new ItemStack(Items.SAND, 4));
        Object first = nested("SlotHit", almostFull.slots.get(0), 0, 0, 0, almostFull, 5);
        Object second = nested("SlotHit", empty.slots.get(0), 0, 0, 0, empty, 6);
        Object wrong = nested("SlotHit", incompatible.slots.get(0), 0, 0, 0, incompatible, 7);
        Object drag = immediateDrag(AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE);
        for (Object hit : List.of(first, second, wrong, first, second)) invoke(drag, "add", hit);
        set(screen, "dragDistribution", drag);
        List<?> targets = (List<?>) invoke(screen, "previewDragTargets", drag);
        assertEquals(Math.min(count, 2), targets.size(), "Repeated hover must not add duplicate targets; sand rejects dirt");
        Object targetSlots = java.util.Arrays.stream(screen.getClass().getDeclaredMethods())
            .anyMatch(m -> m.getName().equals("dragPreviewSlots"))
                ? invoke(screen, "dragPreviewSlots", targets) : targets.size();
        int placed = 0;
        for (Object hit : targets) {
            Slot slot = (Slot) invoke(hit, "slot");
            Object preview = MOUSE_1211 ? invoke(screen, "dragSlotPreview", slot)
                : invoke(screen, "dragSlotPreview", hit, AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE, targetSlots);
            ItemStack stack = (ItemStack) invoke(preview, "stack");
            assertTrue(stack.getCount() <= 64);
            placed += stack.getCount() - slot.getItem().getCount();
        }
        assertEquals(count, placed + (int) invoke(screen, "dragPreviewRemaining", drag, targets));
        assertEquals(63, almostFull.slots.get(0).getItem().getCount(), "Preview cannot mutate a different mod's native menu");
        assertTrue(empty.slots.get(0).getItem().isEmpty());
        assertEquals(4, incompatible.slots.get(0).getItem().getCount());
    }

    @Test
    void secondViewOfOneStorageCellDoesNotSpendTheLastDragTarget() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(MOUSE_1211);
        var screen = screen(2);
        var first = new TestMenu(2);
        var second = new TestMenu(2);
        // Menu slot 1 in a second window exposes the first window's storage cell 0.
        Slot alias = new Slot(first.getSlot(0).container, 0, 18, 0);
        second.slots.set(1, alias);
        Object start = hit(first, 0);
        Object repeated = nested("SlotHit", alias, 1, 18, 0, second, 6);
        Object end = hit(first, 1);
        Object drag = immediateDrag(AbstractContainerMenu.QUICKCRAFT_TYPE_GREEDY);
        invoke(drag, "add", start);
        invoke(drag, "add", repeated);
        assertEquals(1, invoke(drag, "size"));
        assertEquals(true, invoke(drag, "contains", repeated));
        assertEquals(true, invoke(screen, "canAddDragDistributionSlot", drag, end));
        invoke(drag, "add", end);
        assertEquals(List.of(start, end), invoke(drag, "slots"));
        assertEquals(List.of(start, end), invoke(screen, "previewDragTargets", drag));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void deferredDragChoosesTheFirstWritableViewWithoutLosingTheNextCell(boolean firstWritable) throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(MOUSE_1211);
        var screen = screen(0);
        var first = new TestMenu(1);
        var second = new TestMenu(2);
        var storage = first.getSlot(0).container;
        first.slots.set(0, new Slot(storage, 0, 0, 0) {
            @Override public boolean mayPlace(ItemStack stack) { return firstWritable; }
        });
        second.slots.set(0, new Slot(storage, 0, 0, 0));
        Object start = window(screen, first, 5, 10).get(0);
        var other = window(screen, second, 6, 100);
        Field inFlight = DesktopContainerClient.class.getDeclaredField("inFlightMutation");
        inFlight.setAccessible(true);
        Object previous = inFlight.get(null);
        try {
            inFlight.set(null, HeadlessFixtures.uninitialized(inFlight.getType()));
            press(screen, start);
            hover(screen, other.get(0), 2.0);
            assertNotNull(get(screen, "dragDistribution"));
            assertNull(invoke(screen, "activeDragPreview"));
            screen.setSharedCarried(new ItemStack(Items.DIRT, 2));
        } finally {
            inFlight.set(null, previous);
        }
        // The pickup reply arrived between the alias and the next distinct cell.
        hover(screen, other.get(1), 2.0);
        Object drag = get(screen, "dragDistribution");
        assertEquals(List.of(start, other.get(0), other.get(1)), invoke(drag, "slots"));
        var targets = (List<?>) invoke(screen, "previewDragTargets", drag);
        assertEquals(List.of(firstWritable ? start : other.get(0), other.get(1)), targets);
        assertNotNull(invoke(screen, "dragSlotPreview", firstWritable ? first.getSlot(0) : second.getSlot(0)));
        assertNull(invoke(screen, "dragSlotPreview", firstWritable ? second.getSlot(0) : first.getSlot(0)));
        assertNotNull(invoke(screen, "dragSlotPreview", second.getSlot(1)));
        assertEquals(0, invoke(screen, "dragPreviewRemaining", drag, targets));
        assertTrue(storage.getItem(0).isEmpty());
        assertTrue(second.getSlot(1).getItem().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 7, 17, 32, 63, 64})
    void asynchronousCursorReductionAcrossDifferentMenusNeverOverAllocates(int count) throws Exception {
        InventoryDesktopScreen screen = screen(64);
        TestMenu first = new TestMenu(1), second = new TestMenu(1), third = new TestMenu(1);
        Object drag = immediateDrag(AbstractContainerMenu.QUICKCRAFT_TYPE_GREEDY);
        for (Object hit : List.of(nested("SlotHit", first.slots.get(0), 0, 0, 0, first, 5),
                                 nested("SlotHit", second.slots.get(0), 0, 0, 0, second, 6),
                                 nested("SlotHit", third.slots.get(0), 0, 0, 0, third, 7))) invoke(drag, "add", hit);
        set(screen, "dragDistribution", drag);
        screen.setSharedCarried(new ItemStack(Items.DIRT, count));
        List<?> targets = (List<?>) invoke(screen, "previewDragTargets", drag);
        assertEquals(Math.min(count, 3), targets.size());
        assertEquals(count - targets.size(), invoke(screen, "dragPreviewRemaining", drag, targets));
        assertTrue(first.slots.get(0).getItem().isEmpty());
        assertTrue(second.slots.get(0).getItem().isEmpty());
        assertTrue(third.slots.get(0).getItem().isEmpty());
    }

    @Test
    void computedPreviewMatchesDistributionWithoutMutatingMenuOrReturnedStacks() throws Exception {
        InventoryDesktopScreen screen = screen(16);
        TestMenu menu = new TestMenu(2);
        List<?> hits = window(screen, menu, 5, 10);
        Object owner = ((List<?>) get(screen, "windows")).get(0);
        installObserver(owner, new ArrayList<>());
        press(screen, hits.get(0));
        hover(screen, hits.get(1), 2.0);
        var snapshot = (com.salts_inventory_update.api.client.desktop.DesktopGestureSnapshot)
            invoke(screen, "apiGestureSnapshot", owner, 0, 0);
        assertEquals(com.salts_inventory_update.api.client.desktop.DesktopGesturePhase.DISTRIBUTING, snapshot.phase());
        assertEquals(2, snapshot.slots().size());
        assertEquals(8, snapshot.slot(5, 0).displayStack().getCount());
        assertEquals(8, snapshot.slot(5, 1).displayStack().getCount());
        snapshot.slot(5, 0).displayStack().setCount(99);
        assertEquals(8, snapshot.slot(5, 0).displayStack().getCount());
        assertTrue(menu.slots.get(0).getItem().isEmpty());
        assertTrue(menu.slots.get(1).getItem().isEmpty());
        snapshot.carriedPreview().setCount(99);
        assertNotEquals(99, snapshot.carriedPreview().getCount());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.slots().clear());
    }

    @Test
    void cancellationClearsPresentationAndEndsEachObservedGestureOnce() throws Exception {
        InventoryDesktopScreen screen = screen(16);
        List<?> hits = window(screen, new TestMenu(2), 5, 10);
        Object owner = ((List<?>) get(screen, "windows")).get(0);
        List<com.salts_inventory_update.api.client.desktop.DesktopGestureEvent> events = new ArrayList<>();
        installObserver(owner, events);
        press(screen, hits.get(0));
        hover(screen, hits.get(1), 2.0);
        long id = events.get(0).id();
        invoke(screen, "clearSlotInteractionState", "persistent-hide");
        invoke(screen, "clearSlotInteractionState", "duplicate-cleanup");
        assertEquals(List.of(
            com.salts_inventory_update.api.client.desktop.DesktopGestureEvent.Outcome.STARTED,
            com.salts_inventory_update.api.client.desktop.DesktopGestureEvent.Outcome.UPDATED,
            com.salts_inventory_update.api.client.desktop.DesktopGestureEvent.Outcome.CANCELLED),
            events.stream().map(com.salts_inventory_update.api.client.desktop.DesktopGestureEvent::outcome).toList());
        assertTrue(events.stream().allMatch(event -> event.id() == id));
        var cleared = (com.salts_inventory_update.api.client.desktop.DesktopGestureSnapshot)
            invoke(screen, "apiGestureSnapshot", owner, 0, 0);
        assertEquals(com.salts_inventory_update.api.client.desktop.DesktopGesturePhase.NONE, cleared.phase());
        assertTrue(cleared.slots().isEmpty());
    }

    @Test
    void aCompletedInputGestureHasAnObservableTerminalEventAndNoLingeringPreview() throws Exception {
        InventoryDesktopScreen screen = screen(16);
        List<?> hits = window(screen, new TestMenu(1), 5, 10);
        Object owner = ((List<?>) get(screen, "windows")).get(0);
        List<com.salts_inventory_update.api.client.desktop.DesktopGestureEvent> events = new ArrayList<>();
        installObserver(owner, events);
        press(screen, hits.get(0));
        invoke(screen, "clearPendingSlotClick", true, "release");
        invoke(screen, "clearPendingSlotClick");
        assertEquals(2, events.size());
        assertEquals(com.salts_inventory_update.api.client.desktop.DesktopGestureEvent.Outcome.COMPLETED, events.get(1).outcome());
        assertEquals(events.get(0).id(), events.get(1).id());
        var cleared = (com.salts_inventory_update.api.client.desktop.DesktopGestureSnapshot)
            invoke(screen, "apiGestureSnapshot", owner, 0, 0);
        assertEquals(com.salts_inventory_update.api.client.desktop.DesktopGesturePhase.NONE, cleared.phase());
    }

    @Test
    void hoveredUnselectedSlotIsPresentedAndSlotQueriesCanReadGestureState() throws Exception {
        InventoryDesktopScreen screen = screen(16);
        List<?> hits = window(screen, new TestMenu(2), 5, 10);
        Object owner = ((List<?>) get(screen, "windows")).get(0);
        installObserver(owner, new ArrayList<>());
        press(screen, hits.get(0));
        int x = (int) invoke(hits.get(1), "x") + 2;
        int y = (int) invoke(hits.get(1), "y") + 2;
        var snapshot = (com.salts_inventory_update.api.client.desktop.DesktopGestureSnapshot)
            invoke(screen, "apiGestureSnapshot", owner, x, y);
        var hovered = snapshot.slot(5, 1);
        assertNotNull(hovered);
        assertTrue(hovered.hovered());
        assertFalse(hovered.selected());
        assertTrue(hovered.eligible());
    }

    @Test
    void changingAnUnrelatedSubviewDoesNotCancelAnotherOwnersGesture() throws Exception {
        InventoryDesktopScreen screen = screen(16);
        List<?> firstHits = window(screen, new TestMenu(1), 5, 10);
        window(screen, new TestMenu(1), 6, 100);
        List<?> owners = (List<?>) get(screen, "windows");
        List<com.salts_inventory_update.api.client.desktop.DesktopGestureEvent> events = new ArrayList<>();
        installObserver(owners.get(0), events);
        installObserver(owners.get(1), new ArrayList<>());
        press(screen, firstHits.get(0));
        Object pending = get(screen, "pendingSlotClick");
        invoke(screen, "cancelApiInput", owners.get(1));
        assertSame(pending, get(screen, "pendingSlotClick"));
        invoke(screen, "cancelApiInput", owners.get(0));
        assertNull(get(screen, "pendingSlotClick"));
        assertEquals(com.salts_inventory_update.api.client.desktop.DesktopGestureEvent.Outcome.CANCELLED,
            events.get(events.size() - 1).outcome());
        assertEquals("author-layout-change", events.get(events.size() - 1).reason());
    }

    private static void installObserver(Object owner,
            List<com.salts_inventory_update.api.client.desktop.DesktopGestureEvent> events) throws Exception {
        set(owner, "apiInstanceId", java.util.UUID.randomUUID());
        set(owner, "apiDefinition", new com.salts_inventory_update.api.client.desktop.DesktopWindowDefinition<TestMenu, Object>() {
            public void gestureChanged(com.salts_inventory_update.api.client.desktop.DesktopWindowContext<TestMenu, Object> context,
                    com.salts_inventory_update.api.client.desktop.DesktopGestureEvent event) { events.add(event); }
            public com.salts_inventory_update.api.client.desktop.DesktopSlotHit slotAt(
                    com.salts_inventory_update.api.client.desktop.DesktopSlotContext<TestMenu, Object> context,
                    double mouseX, double mouseY) {
                context.gesture(); // A consumer may use gesture state when deciding slot visibility.
                for (int id = 0; id < context.model().slots.size(); id++) {
                    var slot = context.model().slots.get(id);
                    var hit = context.menuSlotHit(id, context.contentX() + slot.x, context.contentY() + slot.y, mouseX, mouseY);
                    if (hit != null) return hit;
                }
                return null;
            }
        });
    }

    private static List<?> window(InventoryDesktopScreen screen, TestMenu menu, int sessionId, int x) throws Exception {
        DesktopContainerSession session = HeadlessFixtures.uninitialized(DesktopContainerSession.class);
        set(session, "menu", menu);
        set(session, "sessionId", sessionId);
        set(session, "containerSlots", List.copyOf(menu.slots));
        Class<?> windowClass = Class.forName(InventoryDesktopScreen.class.getName() + "$InventoryWindow");
        Object window = HeadlessFixtures.uninitialized(windowClass);
        // Real windows start with an empty attachment list.
        set(window, "builtinAttachments", List.of());
        set(window, "apiSurface", com.salts_inventory_update.api.client.desktop.DesktopWindowSurface.SALT);
        Class<?> kindClass = Class.forName(InventoryDesktopScreen.class.getName() + "$WindowKind");
        Object containerKind = java.util.Arrays.stream(kindClass.getEnumConstants())
            .filter(kind -> ((Enum<?>) kind).name().equals("CONTAINER")).findFirst().orElseThrow();
        set(window, "kind", containerKind);
        set(window, "session", session);
        set(window, "title", net.minecraft.network.chat.Component.literal("Gesture fixture"));
        set(window, "x", x);
        set(window, "y", 10);
        set(window, "width", menu.slots.size() * InventoryDesktopScreen.SLOT_SIZE + 16);
        set(window, "height", 50);
        @SuppressWarnings("unchecked")
        List<Object> windows = (List<Object>) get(screen, "windows");
        windows.add(window);

        List<Object> hits = new ArrayList<>();
        for (int i = 0; i < menu.slots.size(); i++) {
            Object hit = invoke(screen, "slotAt", (double) (int) invoke(window, "contentX") + i * InventoryDesktopScreen.SLOT_SIZE + 2.0D,
                (double) (int) invoke(window, "contentY") + 2.0D);
            assertNotNull(hit);
            assertSame(menu.slots.get(i), invoke(hit, "slot"));
            hits.add(hit);
        }
        return hits;
    }

    private static void hover(InventoryDesktopScreen screen, Object hit, double offset) throws Exception {
        dragTo(screen, (double) (int) invoke(hit, "x") + offset, (double) (int) invoke(hit, "y") + offset);
    }

    private static void dragTo(InventoryDesktopScreen screen, double x, double y) throws Exception {
        if (MOUSE_1211) invoke(screen, "updateDragDistribution", x, y, 0.0D, 0.0D);
        else invoke(screen, "updateDragDistribution", x, y);
    }

    private static InventoryDesktopScreen screen(int count) throws Exception {
        var screen = DesktopScreenFixture.create();
        if (MOUSE_1211) {
            // Slot-lock checks need the owning player's physical inventory in this version.
            var player = HeadlessFixtures.uninitialized(net.minecraft.client.player.LocalPlayer.class);
            var inventory = HeadlessFixtures.inventory(player);
            var contents = Player.class.getDeclaredField("inventory");
            contents.setAccessible(true);
            contents.set(player, inventory);
            var menu = Player.class.getDeclaredField("inventoryMenu");
            menu.setAccessible(true);
            menu.set(player, new net.minecraft.world.inventory.InventoryMenu(inventory, true, player));
            set(screen, "owner", player);
        }
        set(screen, "sharedCarried", new ItemStack(Items.DIRT, count));
        set(screen, "nextDebugClickId", 1);
        return screen;
    }

    private static void press(InventoryDesktopScreen screen, Object hit) throws Exception {
        press(screen, hit, leftButton());
    }

    private static void press(InventoryDesktopScreen screen, Object hit, int buttonId) throws Exception {
        Method method = java.util.Arrays.stream(InventoryDesktopScreen.class.getDeclaredMethods())
            .filter(m -> m.getName().equals("beginPendingSlotClick")).findFirst().orElseThrow();
        Class<?> eventType = method.getParameterTypes()[1];
        Constructor<?> constructor = eventType.getDeclaredConstructors()[0];
        Class<?> buttonType = constructor.getParameterTypes()[2];
        Object button = buttonType == int.class ? buttonId
            : buttonType.getDeclaredConstructor(int.class, int.class).newInstance(buttonId, 0);
        Object event = constructor.newInstance(0.0D, 0.0D, button);
        assertEquals(true, invoke(screen, "beginPendingSlotClick", hit, event));
    }

    private static int leftButton() throws Exception {
        return mouseButton(0);
    }

    private static int mouseButton(int buttonIndex) throws Exception {
        try {
            return InputConstants.class.getField(buttonIndex == 0 ? "MOUSE_BUTTON_LEFT" : "MOUSE_BUTTON_RIGHT").getInt(null);
        } catch (NoSuchFieldException ignored) {
            return buttonIndex;
        }
    }

    private static Object hit(TestMenu menu, int index) throws Exception {
        return nested("SlotHit", menu.slots.get(index), index, 0, 0, menu, 5);
    }

    private static Object immediateDrag(int quickCraftType) throws Exception {
        return MOUSE_1211 ? nested("DragDistribution", leftButton(), quickCraftType, false)
            : nested("DragDistribution", leftButton(), quickCraftType);
    }

    private static Object nested(String name, Object... args) throws Exception {
        Class<?> type = Class.forName(InventoryDesktopScreen.class.getName() + "$" + name);
        Constructor<?> constructor = type.getDeclaredConstructors()[0];
        constructor.setAccessible(true);
        return constructor.newInstance(args);
    }

    private static Object invoke(Object target, String name, Object... args) throws Exception {
        Method method = java.util.Arrays.stream(target.getClass().getDeclaredMethods())
            .filter(m -> m.getName().equals(name) && m.getParameterCount() == args.length).findFirst().orElseThrow();
        method.setAccessible(true);
        return method.invoke(target, args);
    }

    private static Field field(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static void set(Object target, String name, Object value) throws Exception {
        field(target, name).set(target, value);
    }

    private static Object get(Object target, String name) throws Exception {
        return field(target, name).get(target);
    }

    private static final class TestMenu extends AbstractContainerMenu {
        TestMenu(int slots) {
            this(null, slots);
        }
        TestMenu(net.minecraft.world.inventory.MenuType<TestMenu> type, int slots) {
            this(type, slots, 0);
        }
        TestMenu(net.minecraft.world.inventory.MenuType<TestMenu> type, int slots, int upgradedLimit) {
            super(type, 5);
            SimpleContainer container = new SimpleContainer(slots);
            for (int i = 0; i < slots; i++) {
                int x = i * InventoryDesktopScreen.SLOT_SIZE;
                addSlot(upgradedLimit == 0 ? new Slot(container, i, x, 0) : new Slot(container, i, x, 0) {
                    @Override public int getMaxStackSize(ItemStack stack) { return upgradedLimit; }
                });
            }
        }

        @Override public boolean stillValid(Player player) { return true; }
        @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    }
}
