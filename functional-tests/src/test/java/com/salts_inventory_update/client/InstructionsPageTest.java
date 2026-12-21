package com.salts_inventory_update.client;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import org.junit.jupiter.api.Test;

import com.salts_inventory_update.api.client.desktop.DesktopHelpPage;
import com.salts_inventory_update.functionaltest.HeadlessFixtures;

import static org.junit.jupiter.api.Assertions.*;

final class InstructionsPageTest {
    @Test
    void guideTracksBrowserAndExtensionsWithoutRebuildingUnchangedPages() {
        var guide = new InstructionsPage.Guide();
        var base = guide.pages(false, List.of());
        assertEquals(14, base.size());
        assertEquals(2, base.get(1).sections(false).get(0).lines().size());
        var added = new DesktopHelpPage("Storage", "S", List.of(new DesktopHelpPage.Section("Use", List.of("Open"))));
        var pages = guide.pages(true, List.of(added));
        assertSame(pages, guide.pages(true, List.of(added)));
        assertEquals(3, pages.get(1).sections(true).get(0).lines().size());
        assertEquals("Recipe browser", pages.get(14).title());
        assertEquals("Storage", pages.get(15).title());
        assertEquals("Open", pages.get(15).sections(true).get(0).lines().get(0).text());
        assertThrows(UnsupportedOperationException.class, pages::clear);
        var removed = guide.pages(false, List.of(added));
        assertEquals("Storage", removed.get(14).title());
        assertEquals(base, guide.pages(false, List.of()));
    }

    @Test
    void bothSortButtonsRemainDistinct() {
        var sort = new InstructionsPage.Guide().pages(false, List.of()).get(6);
        var controls = sort.sections(false).get(0).lines();
        assertEquals(WindowControl.SORT_WINDOWS, controls.get(0).control());
        assertEquals(WindowControl.SORT_INVENTORY, controls.get(1).control());
    }

    @Test
    void unchangedFramesReuseMeasurementsAndContentChangesRebuildThem() {
        var guide = new InstructionsPage.Guide();
        var metrics = new InstructionsPage.Metrics(261, HeadlessFixtures.uninitialized(Font.class),
            Language.getInstance(), 1, "E", "Left Alt");
        var calls = new AtomicInteger();
        InstructionsPage.PageHeight measure = (page, width, browser) -> {
            calls.incrementAndGet();
            assertEquals(261, width);
            return page.title().equals("Storage") ? 300 : browser ? 200 : 100;
        };
        var initial = guide.layout(metrics, measure);
        assertEquals(100, initial.maximumHeight());
        assertEquals(14, calls.get());
        for (int i = 0; i < 100; i++) {
            guide.pages(false, List.of());
            assertSame(initial, guide.layout(metrics, measure));
        }
        assertEquals(14, calls.get());
        guide.pages(true, List.of());
        assertEquals(200, guide.layout(metrics, measure).maximumHeight());
        guide.pages(true, List.of(new DesktopHelpPage("Storage", "S", List.of())));
        var withHelp = guide.layout(metrics, measure);
        assertEquals(300, withHelp.maximumHeight());
        assertEquals(300, withHelp.heights().get(15));
        guide.pages(false, List.of());
        assertEquals(100, guide.layout(metrics, measure).maximumHeight());
    }

    @Test
    void changedWidthResourceRevisionFontOrKeyLabelsInvalidateMeasurements() {
        var guide = new InstructionsPage.Guide();
        var font = HeadlessFixtures.uninitialized(Font.class);
        var language = Language.getInstance();
        var base = new InstructionsPage.Metrics(261, font, language, 1, "E", "Alt");
        InstructionsPage.PageHeight measure = (page, width, browser) -> width;
        for (var changed : List.of(
                new InstructionsPage.Metrics(240, font, language, 1, "E", "Alt"),
                new InstructionsPage.Metrics(261, font, language, 2, "E", "Alt"),
                new InstructionsPage.Metrics(261, HeadlessFixtures.uninitialized(Font.class), language, 1, "E", "Alt"),
                new InstructionsPage.Metrics(261, font, language, 1, "I", "Alt"),
                new InstructionsPage.Metrics(261, font, language, 1, "E", "Control"))) {
            var previous = guide.layout(base, measure);
            var next = guide.layout(changed, measure);
            assertNotSame(previous, next);
            assertEquals(changed.contentWidth(), next.maximumHeight());
        }
    }
}
