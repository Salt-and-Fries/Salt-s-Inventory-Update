package com.salts_inventory_update.client;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class MenuAdvertisementTest {
    @Test void unchangedTicksReuseTheSnapshotAndPeriodicRefreshSeesLateMenus() {
        var scans = new AtomicInteger();
        var validations = new AtomicInteger();
        var menus = new ArrayList<>(List.of("test:chest"));
        var advertisement = new MenuAdvertisement(ids -> {
            validations.incrementAndGet();
            return ids;
        }, () -> {
            scans.incrementAndGet();
            return menus;
        });
        var forced = new ArrayList<>(List.of("test:forced"));
        var first = advertisement.sample(forced, true);
        for (int i = 1; i < 100; i++) assertSame(first, advertisement.sample(forced, false));
        assertEquals(1, scans.get());
        assertEquals(1, validations.get());
        forced.clear();
        assertTrue(advertisement.sample(forced, false).forced().isEmpty());
        assertEquals(List.of("test:forced"), first.forced());
        assertEquals(1, scans.get());
        assertEquals(2, validations.get());
        menus.add("test:late");
        assertEquals(List.of("test:chest"), first.supported());
        assertEquals(menus, advertisement.sample(forced, true).supported());
        assertEquals(2, scans.get());
        advertisement.invalidate();
        menus.clear();
        assertTrue(advertisement.sample(forced, false).supported().isEmpty());
        assertEquals(3, scans.get());
    }
}
