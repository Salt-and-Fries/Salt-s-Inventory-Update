package com.salts_inventory_update.server;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

final class PlayerMenuClickSnapshotsTest {
    private PlayerMenuClickSnapshots history;
    private List<Slot> slots;
    private ItemStack cursor;
    private static final long NOW=1_000_000_000L;

    @BeforeAll static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();Bootstrap.bootStrap();
        com.salts_inventory_update.functionaltest.HeadlessItemDefaults.bindStackCapacity();
    }
    @BeforeEach void setup(){
        history=new PlayerMenuClickSnapshots();SimpleContainer contents=new SimpleContainer(3);
        contents.setItem(0,new ItemStack(Items.DIRT));mark(contents.getItem(0),4);
        slots=List.of(new Slot(contents,0,0,0),new Slot(contents,1,0,0),new Slot(contents,2,0,0));
        cursor=new ItemStack(Items.SAND,3);remember(10);
    }
    private static void mark(ItemStack stack,int value) {
        try {
            try {
                Object tag=ItemStack.class.getMethod("getOrCreateTag").invoke(stack);
                tag.getClass().getMethod("putInt",String.class,int.class).invoke(tag,"siu_charge",value);
            } catch (NoSuchMethodException componentsEra) {
                Object key=Class.forName("net.minecraft.core.component.DataComponents").getField("CUSTOM_NAME").get(null);
                Class<?> type=Class.forName("net.minecraft.core.component.DataComponentType");
                ItemStack.class.getMethod("set",type,Object.class).invoke(stack,key,net.minecraft.network.chat.Component.literal("charge:"+value));
            }
        } catch (ReflectiveOperationException error) {throw new AssertionError(error);}
    }
    private void remember(int revision){history.remember(revision,slots,cursor,NOW);}
    private boolean permits(){return history.permits(10,1,slots,cursor,cursor.copy(),s->s==slots.get(0),NOW+100_000_000L);}
    private boolean quickMove(int slot, boolean fromPlayer) {
        return history.permitsQuickMove(11, slot, fromPlayer, slots, cursor,
                candidate -> candidate == slots.get(0), NOW + 100_000_000L);
    }

    private boolean deposit(int slot) {
        return history.permitsCursorDeposit(10, slot, slots, cursor, cursor.copy(), s -> true, NOW + 1);
    }

    @Test void cursorDepositCanCrossOnlyUnrelatedAdditions() {
        assertFalse(deposit(1));
        slots.get(2).set(new ItemStack(Items.COBBLESTONE));
        assertTrue(deposit(1));
        assertTrue(deposit(net.minecraft.world.inventory.AbstractContainerMenu.SLOT_CLICKED_OUTSIDE));
        assertFalse(deposit(0));
        assertFalse(deposit(2));
        assertFalse(deposit(-1));
        assertFalse(history.permitsCursorDeposit(10, 1, slots, cursor, cursor, s -> s != slots.get(2), NOW + 1));
        assertFalse(history.permitsCursorDeposit(10, 1, slots, cursor, cursor, s -> s != slots.get(1), NOW + 1));
        assertFalse(history.permitsCursorDeposit(10, 1, slots, cursor, ItemStack.EMPTY, s -> true, NOW + 1));
        assertFalse(history.permitsCursorDeposit(10, 1, slots, cursor, cursor, s -> true, NOW + 2_000_000_001L));
        cursor.shrink(1);
        assertFalse(deposit(1));
    }

    @Test void cursorDepositRejectsReplacementRemovalAndMenuChanges() {
        slots.get(0).getItem().grow(1);
        assertTrue(deposit(1));
        mark(slots.get(0).getItem(), 9);
        assertFalse(deposit(1));
        slots.get(0).set(new ItemStack(Items.COBBLESTONE, 4));
        assertFalse(deposit(1));
        slots.get(0).set(ItemStack.EMPTY);
        assertFalse(deposit(1));
        slots.get(0).set(new ItemStack(Items.DIRT, 2));
        mark(slots.get(0).getItem(), 4);
        slots = List.of(slots.get(0), new Slot(new SimpleContainer(1), 0, 0, 0), slots.get(2));
        assertFalse(deposit(1));
    }

    @Test void quickMoveRequiresOnlyLockedMetadataDriftInEitherDirection() {
        cursor = ItemStack.EMPTY;
        slots.get(1).set(new ItemStack(Items.OAK_LOG, 3));
        remember(11);
        assertFalse(quickMove(1, true), "no passive update explains the old revision");
        mark(slots.get(0).getItem(), 5);
        assertTrue(quickMove(1, true));
        assertTrue(quickMove(0, false), "a detached slot index is not a player index");
        assertFalse(quickMove(0, true));
        assertFalse(quickMove(-1, true));
        assertFalse(quickMove(slots.size(), true));
        assertFalse(history.permitsQuickMove(11, 1, true, slots, cursor, slot -> false, NOW + 1));
        assertFalse(history.permitsQuickMove(11, 1, true, slots, cursor, slot -> true, NOW + 2_000_000_001L));
        slots.get(1).getItem().shrink(1);
        assertFalse(quickMove(1, true));
        assertFalse(quickMove(0, false));
    }

    @Test void quickMoveRejectsOccupiedCursorBeforeOrAfterAndSourceReplacement() {
        remember(11);
        mark(slots.get(0).getItem(), 5);
        assertFalse(quickMove(1, true));
        var carried = cursor;
        cursor = ItemStack.EMPTY;
        assertFalse(quickMove(1, true));
        history.clear();
        remember(11);
        mark(slots.get(0).getItem(), 6);
        cursor = carried;
        assertFalse(quickMove(1, true));
        cursor = ItemStack.EMPTY;
        slots.get(0).set(new ItemStack(Items.SAND));
        assertFalse(quickMove(1, true));
    }

    @Test void publishesNativeCursorChangesWithoutAnOpenDetachedMenu() {
        var menu = new net.minecraft.world.inventory.AbstractContainerMenu(null, 0) {
            @Override public boolean stillValid(net.minecraft.world.entity.player.Player player) { return true; }
            @Override public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int slot) { return ItemStack.EMPTY; }
        };
        assertFalse(history.needsCursorUpdate(menu, menu, false));
        menu.setCarried(cursor);
        assertFalse(history.needsCursorUpdate(menu, null, false), "a different menu owns its own cursor");
        assertTrue(history.needsCursorUpdate(menu, menu, false));
        var payload = history.publishCursor(menu);
        history.expire(Long.MAX_VALUE);
        assertFalse(history.needsCursorUpdate(menu, menu, false));
        cursor.setCount(2);
        assertEquals(3, payload.getCount());
        assertTrue(history.needsCursorUpdate(menu, menu, false));
        history.publishCursor(menu);
        mark(cursor, 8);
        assertTrue(history.needsCursorUpdate(menu, menu, false));
        history.publishCursor(menu);
        history.clear();
        assertTrue(history.needsCursorUpdate(menu, menu, false), "new connection must not reuse the old cursor");
        history.publishCursor(menu);
        menu.setCarried(ItemStack.EMPTY);
        assertTrue(history.needsCursorUpdate(menu, menu, false));
        assertTrue(history.publishCursor(menu).isEmpty());
        assertFalse(history.needsCursorUpdate(menu, menu, false));
        menu.incrementStateId();
        assertFalse(history.needsCursorUpdate(menu, menu, false), "idle unrelated slots need no publication");
        assertTrue(history.needsCursorUpdate(menu, menu, true), "a detached menu needs the revised player state");
    }

    @Test void exactPassiveTickMayOnlyExplainAnotherSlotsPickup() {
        var source = slots.get(0).getItem();
        try (var rule = DesktopMenuBindings.registerPassiveMetadata(Items.DIRT, (published, live) -> {
            var expected = new ItemStack(Items.DIRT);
            mark(expected, 4);
            if (!ItemStack.matches(expected, published)) return false;
            mark(published, 5);
            boolean match = ItemStack.matches(published, live);
            live.shrink(1);
            return match;
        })) {
            mark(source, 5);
            assertFalse(history.permits(10, 0, slots, cursor, cursor, s -> false, NOW + 1));
            assertFalse(history.permits(10, 1, slots, cursor, ItemStack.EMPTY, s -> false, NOW + 1));
            assertFalse(history.permits(10, 1, slots, ItemStack.EMPTY, cursor, s -> false, NOW + 1));
            assertTrue(history.permits(10, 1, slots, cursor, cursor, s -> false, NOW + 1));
            assertEquals(1, source.getCount(), "the delegate mutated the live stack");
            assertTrue(history.permits(10, 1, slots, cursor, cursor, s -> false, NOW + 1),
                    "the delegate mutated the immutable publication");
            assertFalse(history.permits(10, 1, slots, cursor, cursor, s -> false, NOW + 2_000_000_001L));
            mark(source, 6);
            assertFalse(history.permits(10, 1, slots, cursor, cursor, s -> false, NOW + 2));
            mark(source, 5);
            slots.get(2).set(new ItemStack(Items.COAL));
            assertFalse(history.permits(10, 1, slots, cursor, cursor, s -> false, NOW + 2));
            slots.get(2).set(ItemStack.EMPTY);
        }
        assertFalse(history.permits(10, 1, slots, cursor, cursor, s -> false, NOW + 3), "removed registration");
    }

    @Test void passiveRuleCannotApproveSourceCountOrReplacementOrQuickTransfer() {
        try (var rule = DesktopMenuBindings.registerPassiveMetadata(Items.DIRT, (old, live) -> true)) {
            cursor = ItemStack.EMPTY;
            remember(11);
            mark(slots.get(0).getItem(), 5);
            assertFalse(history.permitsQuickMove(11, 1, true, slots, cursor, s -> false, NOW + 1));
            slots.get(0).getItem().setCount(2);
            assertFalse(history.permits(11, 1, slots, cursor, cursor, s -> false, NOW + 1));
            slots.get(0).set(new ItemStack(Items.SAND));
            assertFalse(history.permits(11, 1, slots, cursor, cursor, s -> false, NOW + 1));
        }
    }

    @Test void idleInventoryScansOnlyNewRevisionsAndOnlyStoresRelevantProof() {
        int[] reads = {0};
        var menu = new net.minecraft.world.inventory.AbstractContainerMenu(null, 0) {
            {
                addSlot(new Slot(new SimpleContainer(1), 0, 0, 0) {
                    @Override public ItemStack getItem() { reads[0]++; return super.getItem(); }
                });
                addSlot(PlayerMenuClickSnapshotsTest.this.slots.get(1));
            }
            @Override public boolean stillValid(net.minecraft.world.entity.player.Player player) { return true; }
            @Override public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int slot) {
                return ItemStack.EMPTY;
            }
        };
        var idle = new PlayerMenuClickSnapshots();
        try (var rule = DesktopMenuBindings.registerPassiveMetadata(Items.DIRT, (old, live) -> true)) {
            var slot = menu.getSlot(0);
            slot.set(new ItemStack(Items.SAND));
            assertFalse(idle.needsCursorUpdate(menu, menu, false));
            int prior = reads[0];
            for (int i = 0; i < 40; i++) assertFalse(idle.needsCursorUpdate(menu, menu, false));
            assertEquals(prior, reads[0]);
            slot.set(new ItemStack(Items.DIRT));
            menu.incrementStateId();
            assertFalse(idle.needsCursorUpdate(menu, menu, false));
            int revision = menu.getStateId();
            assertFalse(idle.permits(revision, 1, menu.slots, ItemStack.EMPTY, ItemStack.EMPTY, s -> false, System.nanoTime()));
            mark(slot.getItem(), 8);
            menu.incrementStateId();
            assertFalse(idle.needsCursorUpdate(menu, menu, false));
            assertTrue(idle.permits(revision, 1, menu.slots, ItemStack.EMPTY, ItemStack.EMPTY, s -> false, System.nanoTime()));
            assertFalse(idle.permitsQuickMove(revision, 1, true, menu.slots, ItemStack.EMPTY, s -> true, System.nanoTime()));
            idle.clear();
            assertFalse(idle.permits(revision, 1, menu.slots, ItemStack.EMPTY, ItemStack.EMPTY, s -> false, System.nanoTime()));
        }
    }

    @ParameterizedTest @ValueSource(booleans={true,false})
    void aPublishedCursorChangeGetsItsOwnNativeRevisionBeforeSnapshotting(boolean nativeCursorAdvancesRevision) throws Exception {
        var menu=new net.minecraft.world.inventory.AbstractContainerMenu(null,0) {
            { for(Slot slot:PlayerMenuClickSnapshotsTest.this.slots) this.addSlot(slot); }
            @Override public boolean stillValid(net.minecraft.world.entity.player.Player player){return true;}
            @Override public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player,int slot){return ItemStack.EMPTY;}
        };
        var setter=java.util.Arrays.stream(net.minecraft.world.inventory.AbstractContainerMenu.class.getMethods())
            .filter(method->method.getName().equals("setSynchronizer")).findFirst().orElseThrow();
        Object synchronizer=java.lang.reflect.Proxy.newProxyInstance(setter.getParameterTypes()[0].getClassLoader(),
            setter.getParameterTypes(),(proxy,method,args)->{
                if(method.getName().equals("createSlot")){
                    ItemStack[] last={ItemStack.EMPTY};
                    return java.lang.reflect.Proxy.newProxyInstance(method.getReturnType().getClassLoader(),
                        new Class<?>[]{method.getReturnType()},(tracker,operation,values)->{
                            if(operation.getName().equals("force")){last[0]=((ItemStack)values[0]).copy();return null;}
                            if(operation.getName().equals("matches"))return ItemStack.matches(last[0],(ItemStack)values[0]);
                            throw new AssertionError("Unexpected native tracker operation: "+operation);
                        });
                }
                if((nativeCursorAdvancesRevision&&method.getName().equals("sendCarriedChange"))||method.getName().equals("sendSlotChange")
                        ||method.getName().equals("sendInitialData")) menu.incrementStateId();
                return null;
            });
        setter.invoke(menu,synchronizer);
        var published=new PlayerMenuClickSnapshots();
        published.rememberPublished(menu,NOW);
        int before=menu.getStateId();
        published.rememberPublished(menu,NOW);
        assertEquals(before,menu.getStateId(),"An unchanged publication must not allocate another revision");
        menu.setCarried(cursor.copy());
        published.rememberPublished(menu,NOW+1);
        int revision=menu.getStateId();
        assertNotEquals(before,revision,"A new cursor cannot reuse an already published immutable revision");
        mark(slots.get(0).getItem(),5);
        assertTrue(published.permits(revision,1,menu.slots,menu.getCarried(),cursor.copy(),
            slot->slot==slots.get(0),NOW+2));
        assertFalse(published.permits(before,1,menu.slots,menu.getCarried(),cursor.copy(),
            slot->slot==slots.get(0),NOW+2));
        slots.get(1).set(new ItemStack(Items.DIRT));
        assertFalse(published.permits(revision,1,menu.slots,menu.getCarried(),cursor.copy(),slot->true,NOW+2));
    }
    @Test void lockedSourceMetadataCanTickWhileReturningTheUnchangedCursor(){
        mark(slots.get(0).getItem(),5);assertTrue(permits());
    }
    @Test void changedClickedContentsStillReject(){
        slots.get(1).set(new ItemStack(Items.DIRT));assertFalse(permits());
    }
    @Test void changedOtherEditableContentsStillReject(){
        slots.get(2).set(new ItemStack(Items.SAND));assertFalse(permits());
    }
    @Test void changedOtherEditableMetadataStillReject(){
        slots.get(2).set(new ItemStack(Items.DIRT));remember(11);
        mark(slots.get(2).getItem(),8);
        assertFalse(history.permits(11,1,slots,cursor,cursor.copy(),s->s==slots.get(0),NOW+1));
    }
    @Test void changedAuthoritativeCursorStillReject(){cursor.setCount(2);assertFalse(permits());}
    @Test void changedClientCursorStillReject(){
        assertFalse(history.permits(10,1,slots,cursor,new ItemStack(Items.SAND,2),s->true,NOW+1));
    }
    @Test void cursorMetadataMustRemainExact(){
        cursor=new ItemStack(Items.DIRT);remember(11);mark(cursor,3);
        assertFalse(history.permits(11,1,slots,cursor,cursor.copy(),s->true,NOW+1));
    }
    @Test void lockedSourceCountChangeStillReject(){slots.get(0).getItem().setCount(2);assertFalse(permits());}
    @Test void lockedSourceTypeChangeStillReject(){slots.get(0).set(new ItemStack(Items.SAND));assertFalse(permits());}
    @Test void clickedLockedSourceMetadataStillReject(){
        mark(slots.get(0).getItem(),5);
        assertFalse(history.permits(10,0,slots,cursor,cursor.copy(),s->true,NOW+1));
    }
    @Test void sourceMustStillBeLocked(){
        mark(slots.get(0).getItem(),5);
        assertFalse(history.permits(10,1,slots,cursor,cursor.copy(),s->false,NOW+1));
    }
    @Test void expiredAndUnknownRevisionsStillReject(){
        assertFalse(history.permits(10,1,slots,cursor,cursor.copy(),s->true,NOW+2_000_000_001L));
        assertFalse(history.permits(99,1,slots,cursor,cursor.copy(),s->true,NOW+1));
    }
    @Test void equalItemsInAReplacedSlotTopologyStillReject(){
        List<Slot> replacement=new ArrayList<>(slots);replacement.set(1,new Slot(new SimpleContainer(1),0,0,0));
        assertFalse(history.permits(10,1,replacement,cursor,cursor.copy(),s->true,NOW+1));
    }
    @Test void aRevisionCannotBeOverwrittenWithAnUnpublishedEditableChange(){
        slots.get(1).set(new ItemStack(Items.DIRT));remember(10);assertFalse(permits());
    }
    @Test void oldRevisionsAreBoundedAndConnectionResetClearsThem(){
        for(int i=11;i<=42;i++)remember(i);
        assertFalse(permits());assertTrue(history.permits(42,1,slots,cursor,cursor.copy(),s->true,NOW+1));
        history.clear();assertFalse(history.permits(42,1,slots,cursor,cursor.copy(),s->true,NOW+1));
    }
    @Test void outOfRangeOrResizedInventoryStillReject(){
        assertFalse(history.permits(10,-1,slots,cursor,cursor.copy(),s->true,NOW+1));
        assertFalse(history.permits(10,3,slots,cursor,cursor.copy(),s->true,NOW+1));
        assertFalse(history.permits(10,1,slots.subList(0,2),cursor,cursor.copy(),s->true,NOW+1));
    }
    @Test void idleExpiryDiscardsOnlyExpiredRevisions() {
        history.remember(11, slots, cursor, NOW + 100);
        history.expire(NOW + 2_000_000_001L);
        // An old timestamp would otherwise allow the retired state to match.
        assertFalse(permits());
        assertTrue(history.permits(11, 1, slots, cursor, cursor.copy(), slot -> true, NOW + 2_000_000_001L));
    }
}
