package com.salts_inventory_update.client;

import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.SaltsInventoryRuntime;
import com.salts_inventory_update.network.DesktopPackets;
import com.salts_inventory_update.protocol.DesktopConnectionState;
import com.salts_inventory_update.protocol.DesktopProtocol;
import java.lang.reflect.Field;
import java.util.Deque;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

import static org.junit.jupiter.api.Assertions.*;

@Isolated("Exercises the live client mutation queue and temporarily supplies a headless Minecraft instance")
class DesktopHoverQueueTest {
    @Test
    void delayedAckKeepsOneBeginAheadOfLatestUpdateAndImmediateExitRetainsOnlyEnd() throws Exception {
        var hoverSession = clientField("recipeHoverSession");
        var tick = DesktopContainerClient.class.getDeclaredMethod("tickRecipeHover");
        tick.setAccessible(true);
        assertEquals(-1, hoverSession.getInt(null));
        whileAwaitingAck("click", queue -> {
            hoverSession.setInt(null, 7);
            try {
                for (int i = 0; i < 4; i++) tick.invoke(null);
                Object begin = queue.getFirst();
                assertTrue(DesktopContainerClient.updateRecipeHover(7, null));
                Object firstUpdate = queue.getLast();
                // Sixty seconds exceeds the old 256-entry capacity at one retry per four ticks.
                for (int i = 0; i < 1_200; i++) tick.invoke(null);
                assertTrue(DesktopContainerClient.updateRecipeHover(7, null));
                assertEquals(2, queue.size());
                assertSame(begin, queue.getFirst());
                assertNotSame(firstUpdate, queue.getLast());
                DesktopContainerClient.endRecipeHover(7);
                DesktopContainerClient.endRecipeHover(7);
                assertEquals(1, queue.size());
                var label = queue.getFirst().getClass().getDeclaredMethod("label");
                label.setAccessible(true);
                assertEquals("recipe-hover-end", label.invoke(queue.getFirst()));
            } finally {
                DesktopContainerClient.endRecipeHover(7);
            }
        });
    }

    @Test
    void queuedBundleExitUsesFreshRevisionAndNeverClearsAReplacementBundle() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var instance = field(Minecraft.class, "instance");
        Object previousClient = instance.get(null);
        var token = clientField("playerSessionToken");
        long previousToken = token.getLong(null);
        var container = new SimpleContainer(46);
        var bundleItem = new FixtureItem(Items.BUNDLE, 1);
        var bundle = new ItemStack(bundleItem);
        var contents = new BundleContents.Mutable();
        contents.tryInsert(new ItemStack(new FixtureItem(Items.DIRT, 64)));
        bundle.set(DataComponents.BUNDLE_CONTENTS, contents.toImmutable());
        BundleItem.toggleSelectedItem(bundle, 0);
        container.setItem(9, bundle);
        assertEquals(0, BundleItem.getSelectedItemIndex(bundle));

        try {
            var client = headlessClient(container);
            instance.set(null, client);
            token.setLong(null, 3L);
            whileAwaitingAck("bundle-select", queue -> {
                assertTrue(DesktopContainerClient.queueBundleDeselect(DesktopPackets.PLAYER_MENU_SESSION, 9, bundle));
                assertEquals(0, BundleItem.getSelectedItemIndex(bundle), "Queued exit must wait for server sync");
                assertEquals(1, queue.size());
                Object queued = queue.getFirst();
                assertTrue(DesktopContainerClient.clickSlot(1, DesktopPackets.PLAYER_MENU_SESSION, 9, 0,
                    ContainerInput.QUICK_MOVE, ItemStack.EMPTY));
                assertEquals(2, queue.size());
                assertSame(queued, queue.getFirst(), "Clear the selection before moving the bundle");
                var menu = client.player.inventoryMenu;
                menu.incrementStateId();
                // The authoritative scroll sync replaces the local stack with an equal copy.
                container.setItem(9, bundle.copy());
                var request = assertInstanceOf(DesktopPackets.DesktopBundleSelectPayload.class, packetFor(queued));
                assertEquals(menu.getStateId(), request.target().stateId());
                assertEquals(9, request.target().slotIndex());
                assertEquals(-1, request.selectedItemIndex());

                container.setItem(9, new ItemStack(bundleItem));
                assertNull(packetFor(queued), "Changed contents must invalidate a delayed deselection");
            });
        } finally {
            instance.set(null, previousClient);
            token.setLong(null, previousToken);
        }
    }

    private static Object packetFor(Object queued) throws ReflectiveOperationException {
        var factory = field(queued.getClass(), "factory").get(queued);
        var create = factory.getClass().getDeclaredMethod("create", long.class);
        create.setAccessible(true);
        return create.invoke(factory, 2L);
    }

    // Headless tests have no world-loaded components. Keep fixture components off the global registry.
    private static final class FixtureItem extends Holder.Reference<Item> {
        FixtureItem(Item item, int capacity) {
            super(Type.STAND_ALONE, BuiltInRegistries.ITEM, BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow(), item);
            bindComponents(DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, capacity).build());
        }
    }

    // As in the cursor revision fixture, avoid starting the renderer or a client network connection.
    private static Minecraft headlessClient(SimpleContainer container) throws ReflectiveOperationException {
        var client = HeadlessFixtures.uninitialized(Minecraft.class);
        client.player = HeadlessFixtures.uninitialized(LocalPlayer.class);
        var menu = HeadlessFixtures.uninitialized(InventoryMenu.class);
        var slots = NonNullList.<Slot>create();
        for (int i = 0; i < container.getContainerSize(); i++) slots.add(new Slot(container, i, 0, 0));
        field(AbstractContainerMenu.class, "slots").set(menu, slots);
        field(Player.class, "inventoryMenu").set(client.player, menu);
        return client;
    }

    @FunctionalInterface
    private interface QueueCheck {
        void run(Deque<?> queue) throws Exception;
    }

    private static void whileAwaitingAck(String label, QueueCheck check) throws Exception {
        var connection = (DesktopConnectionState) clientField("CONNECTION").get(null);
        var queue = (Deque<?>) clientField("MUTATION_QUEUE").get(null);
        var inFlight = clientField("inFlightMutation");
        var constructor = inFlight.getType().getDeclaredConstructor(long.class, String.class, long.class);
        constructor.setAccessible(true);
        boolean enabled = SaltsInventoryRuntime.isConfiguredEnabled();
        assertTrue(queue.isEmpty());
        assertNull(inFlight.get(null));
        assertEquals(DesktopConnectionState.Phase.UNNEGOTIATED, connection.phase());
        try {
            SaltsInventoryRuntime.setConfiguredEnabled(true);
            connection.begin(1L, 0L);
            long capability = DesktopPackets.CAP_MULTI_MENU_GESTURES;
            assertTrue(connection.acknowledge(DesktopProtocol.VERSION, 1L, 2L, capability, true, capability));
            inFlight.set(null, constructor.newInstance(1L, label, System.nanoTime()));
            check.run(queue);
        } finally {
            queue.clear();
            inFlight.set(null, null);
            connection.reset();
            SaltsInventoryRuntime.setConfiguredEnabled(enabled);
        }
    }

    private static Field clientField(String name) throws ReflectiveOperationException {
        return field(DesktopContainerClient.class, name);
    }

    private static Field field(Class<?> type, String name) throws ReflectiveOperationException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
}
