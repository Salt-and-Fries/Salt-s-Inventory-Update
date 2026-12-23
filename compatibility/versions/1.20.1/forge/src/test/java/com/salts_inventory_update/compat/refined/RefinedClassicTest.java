package com.salts_inventory_update.compat.refined;

import com.salts_inventory_update.compat.SessionFragments;

import com.refinedmods.refinedstorage.api.network.grid.GridType;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class RefinedClassicTest {
    @Test void addonRoutesDoNotAliasTheBaseMenusOrInventCreativeCableTiers() {
        var keys = ClassicTiers.menus(List.of("grid", "crafting_monitor"));
        assertEquals(53, keys.size());
        assertTrue(keys.contains("creativewirelesstransmitter:creative_wireless_transmitter"));
        assertEquals(keys.size(), keys.stream().distinct().count());
        assertTrue(keys.containsAll(List.of("refinedstorage:grid", "extrastorage:netherite_crafter",
                "cabletiers:mega_requester", "cabletiers:ultra_disk_manipulator", "extradisks:infinite_fluid_storage_block",
                "rsinsertexportupgrade:insert_upgrade", "rsinsertexportupgrade:export_upgrade")));
        assertFalse(keys.contains("cabletiers:creative_requester"));
    }

    @Test void requesterKeepsItsAmountFieldAndDropsOnlyTheInventoryCaption() {
        for (int rows : List.of(2, 4, 6)) {
            int top = 36 + 18 * rows;
            var player = slot(0, 7, top, true);
            var field = new DesktopWindowBounds(85, top - 14, 82, 12);
            var plan = layout("TieredRequesterScreen", 211, top + 82, List.of(player), List.of());
            assertEquals(1, plan.placements(field).size());
            assertTrue(plan.sourceAt(9, top - 12).isEmpty());
            assertTrue(plan.placements(player.bounds()).isEmpty());
            assertTrue(plan.regions().stream().noneMatch(region -> region.exterior()));
        }
    }

    @Test void interfaceExpandsOnlyTheBodyWhileKeepingUpgradeSocketsOutside() {
        for (int imageWidth : List.of(211, 247, 283)) {
            var rail = slot(0, imageWidth - 25, 4, false);
            var right = slot(1, imageWidth - 60, 19, false);
            var player = slot(2, 7, 183, true);
            var plan = layout("TieredInterfaceScreen", imageWidth, 267, List.of(rail, right, player), List.of());
            assertTrue(plan.placements(rail.bounds()).get(0).exterior());
            assertFalse(plan.placements(right.bounds()).get(0).exterior());
            assertTrue(plan.placements(player.bounds()).isEmpty());
            assertTrue(plan.sourceAt(6, 6).isPresent());
        }
    }

    @Test void upgradeSelectorsRetainEveryPlayerCellAndTheTwoExportSockets() {
        for (int width : List.of(176, 210)) {
            var slots = new ArrayList<DesktopNativeView.Slot>();
            for (int i = 0; i < 36; ++i)
                slots.add(slot(i, 7 + 18 * (i % 9), 80 + 18 * (i / 9) + (i < 27 ? 0 : 4), true));
            if (width == 210) for (int j = 0; j < 2; j++) slots.add(slot(36 + j, 186, 5 + 18 * j, false));
            var plan = layout("UpgradeScreen", width, 163, slots, List.of());
            for (var cell : slots) {
                var placements = plan.placements(cell.bounds());
                assertEquals(1, placements.size());
                assertEquals(!cell.player(), placements.get(0).exterior());
            }
        }
    }

    @Test void selectionMessagesMatchTheEditorTypeAndAddressExactlyOneInventory() {
        int[] cells = new int[36];
        cells[35] = 1;
        assertTrue(ClassicTiers.selections(0, 1, cells, 0));
        cells[35] = 18;
        assertFalse(ClassicTiers.selections(0, 1, cells, 0));
        assertTrue(ClassicTiers.selections(1, 0, cells, 1));
        cells[0] = 19;
        assertFalse(ClassicTiers.selections(1, 0, cells, 1));
        cells[0] = -1;
        assertFalse(ClassicTiers.selections(1, 0, cells, 1));
        assertFalse(ClassicTiers.selections(1, 0, new int[35], 0));
        assertFalse(ClassicTiers.selections(1, 0, new int[37], 1));
        assertFalse(ClassicTiers.selections(1, 2, new int[36], 1));
        assertFalse(ClassicTiers.selections(0, 1, new int[36], 2));
    }

    @Test void sameTypeObserversRestoreAfterNestedUpdateAndFailure() {
        var scope = new ClassicScope<Object>();
        var first = new Object();
        var second = new Object();
        assertNull(scope.current());
        scope.with(first, () -> {
            assertSame(first, scope.current());
            scope.with(second, () -> assertSame(second, scope.current()));
            assertSame(first, scope.current());
            assertThrows(IllegalArgumentException.class, () -> scope.with(second, () -> {
                assertSame(second, scope.current());
                throw new IllegalArgumentException("Malformed update");
            }));
            assertSame(first, scope.current());
        });
        assertNull(scope.current());
        assertThrows(IllegalStateException.class, () -> scope.with(first, () -> {
            throw new IllegalStateException("Closed");
        }));
        assertNull(scope.current());
    }

    private static DesktopNativeView.Slot slot(int index, int x, int y, boolean player) {
        return new DesktopNativeView.Slot(index, new DesktopWindowBounds(x, y, 18, 18), player, true);
    }

    private static DesktopNativeView.Widget button(int y) {
        return new DesktopNativeView.Widget("side-" + y, "button", null,
                new DesktopWindowBounds(-20, y, 18, 18), true, true);
    }

    private static DesktopNativeLayout layout(String type, int width, int height, List<DesktopNativeView.Slot> slots,
                                              List<DesktopNativeView.Widget> controls) {
        var image = new DesktopWindowBounds(0, 0, width, height);
        return ClassicLayout.compose(new DesktopNativeView("rs." + type, image, image, slots, controls),
                type.equals("GridScreen") ? GridType.NORMAL : null);
    }

    @Test void portableGridRetainsSearchCellsFilterRailDiskAndTabRowAcrossSizes() {
        for (int rows : List.of(3, 6, 12, 23)) {
            int end = 19 + 18 * rows;
            var player = slot(5, 7, end + 15, true);
            var disk = slot(4, 203, 5, false);
            var lastFilter = slot(3, 203, 91, false);
            var search = new DesktopNativeView.Widget("search", "field", null,
                    new DesktopWindowBounds(81, 7, 82, 9), true, true);
            var tabs = new DesktopNativeView.Widget("rs-tabs", "tabs", null,
                    new DesktopWindowBounds(0, -27, 195, 27), true, true);
            var plan = layout("GridScreen", 227, end + 98, List.of(player, disk, lastFilter), List.of(search, tabs));
            assertTrue(plan.placements(player.bounds()).isEmpty());
            assertTrue(plan.sourceAt(6, 6).isEmpty());
            assertEquals(1, plan.placements(search.bounds()).size());
            assertEquals(1, plan.placements(new DesktopWindowBounds(7, 19, 162, rows * 18)).size());
            for (var panel : List.of(tabs.bounds(), lastFilter.bounds(), disk.bounds()))
                assertTrue(plan.placements(panel).get(0).exterior());
        }
    }

    @Test void steppedGridFooterPreservesPatternCellsWithoutTheOrphanedEdge() {
        for (int rows : List.of(3, 11, 22)) {
            int end = 19 + rows * 18;
            for (GridType type : List.of(GridType.CRAFTING, GridType.PATTERN)) {
                boolean pattern = type == GridType.PATTERN;
                var image = new DesktopWindowBounds(0, 0, 227, end + (pattern ? 169 : 156));
                var player = slot(7, 7, end + (pattern ? 85 : 72), true);
                var view = new DesktopNativeView("rs.GridScreen", image, image, List.of(player), List.of());
                var plan = ClassicLayout.compose(view, type);
                assertTrue(plan.sourceAt(175 - 4, end + (pattern ? 59 : 1) - 4).isEmpty());
                if (pattern) {
                    for (int input : List.of(3, 39))
                        assertEquals(1, plan.placements(new DesktopWindowBounds(171, end + input, 18, 18)).size());
                }
                assertEquals(1, plan.placements(new DesktopWindowBounds(25, end + 4, 54, 54)).size());
            }
        }
    }

    @Test void interfaceKeepsOperationLabelsWhileOtherWindowsRemoveRepeatedTitles() {
        var slots = List.of(slot(0, 7, 19, false), slot(1, 7, 133, true));
        var input = layout("InterfaceScreen", 211, 215, slots, List.of());
        var other = layout("FluidInterfaceScreen", 211, 215, slots, List.of());
        assertTrue(input.sourceAt(6, 6).isPresent());
        assertTrue(input.sourceAt(6, 40).isPresent());
        assertTrue(other.sourceAt(6, 6).isEmpty());
        assertTrue(other.sourceAt(6, 40).isPresent());
    }

    @Test void shallowConstructorWrapsSideControlsWithoutCoveringUpgradeSockets() {
        var controls = List.of(button(6), button(26), button(46), button(66));
        var plan = layout("ConstructorScreen", 211, 137,
                List.of(slot(0, 7, 54, true), slot(1, 186, 59, false)), controls);
        var cells = controls.stream().map(w -> plan.placements(w.bounds()).get(0).bounds()).toList();
        assertTrue(cells.get(3).x() < cells.get(0).x());
        assertEquals(4, cells.stream().distinct().count());
        assertTrue(plan.placements(new DesktopWindowBounds(186, 59, 18, 18)).get(0).exterior());
    }

    @Test void partialSnapshotsAreDiscardedOnCloseMalformedInputAndFreshStart() {
        var parts = new ArrayList<byte[]>();
        SessionFragments.send(new byte[32768], parts::add);
        var stream = new SessionFragments();
        assertNull(stream.receive(parts.get(0)));
        stream.clear();
        assertThrows(IllegalArgumentException.class, () -> stream.receive(parts.get(1)));
        assertNull(stream.receive(parts.get(0)));
        assertThrows(IllegalArgumentException.class, () -> stream.receive(new byte[7]));
        assertThrows(IllegalArgumentException.class, () -> stream.receive(parts.get(1)));
        assertNull(stream.receive(parts.get(0)));
        byte[] replacement = {1, 3, 7};
        SessionFragments.send(replacement, data -> {
            assertArrayEquals(replacement, stream.receive(data));
            return true;
        });
        assertThrows(IllegalArgumentException.class, () -> stream.receive(parts.get(1)));
        assertThrows(IllegalArgumentException.class, () -> SessionFragments.send(new byte[0], parts::add));
    }

    @Test void twoInterleavedGridsHaveIndependentSnapshotStreamsAndRejectInvalidContinuation() {
        byte[] payload = new byte[78039];
        new java.util.Random(23).nextBytes(payload);
        var fragments = new ArrayList<byte[]>();
        SessionFragments.send(payload, fragments::add);
        assertEquals(4, fragments.size());
        assertTrue(fragments.stream().allMatch(data -> data.length < 32768));
        var first = new SessionFragments();
        var second = new SessionFragments();
        assertNull(first.receive(fragments.get(0)));
        assertThrows(IllegalArgumentException.class, () -> second.receive(fragments.get(1)));
        assertThrows(IllegalArgumentException.class, () -> first.receive(fragments.get(2)));
        byte[] forged = ByteBuffer.allocate(9).putInt(Integer.MAX_VALUE).putInt(0).put((byte) 7).array();
        assertThrows(IllegalArgumentException.class, () -> second.receive(forged));
        assertNull(second.receive(fragments.get(0)));
        for (int i = 1; i < 3; ++i) {
            assertNull(first.receive(fragments.get(i)));
            assertNull(second.receive(fragments.get(i)));
        }
        assertArrayEquals(payload, first.receive(fragments.get(3)));
        assertArrayEquals(payload, second.receive(fragments.get(3)));
        assertThrows(IllegalArgumentException.class, () -> second.receive(fragments.get(3)));
    }
}
