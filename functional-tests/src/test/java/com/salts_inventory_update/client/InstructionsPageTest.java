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
        if (com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1")) {
            assertEquals(base.get(1).sections(false), pages.get(1).sections(true),
                "Installing a browser must not add a standalone shelf binding");
        } else {
            assertEquals(3, pages.get(1).sections(true).get(0).lines().size());
        }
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
            Language.getInstance(), 1, "E", "Left Alt", "C", "H");
        var calls = new AtomicInteger();
        InstructionsPage.PageMeasure measure = (page, inputs, browser) -> {
            calls.incrementAndGet();
            assertEquals(261, inputs.contentWidth());
            return new InstructionsBody(List.of(), page.title().equals("Storage") ? 300 : browser ? 200 : 100);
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
        assertEquals(300, withHelp.bodies().get(15).height());
        guide.pages(false, List.of());
        assertEquals(100, guide.layout(metrics, measure).maximumHeight());
    }

    @Test
    void changedWidthResourceRevisionFontOrKeyLabelsInvalidateMeasurements() {
        var guide = new InstructionsPage.Guide();
        var font = HeadlessFixtures.uninitialized(Font.class);
        var language = Language.getInstance();
        var base = new InstructionsPage.Metrics(261, font, language, 1, "E", "Alt", "C", "H");
        InstructionsPage.PageMeasure measure = (page, inputs, browser) -> new InstructionsBody(List.of(), inputs.contentWidth());
        for (var changed : List.of(
                new InstructionsPage.Metrics(240, font, language, 1, "E", "Alt", "C", "H"),
                new InstructionsPage.Metrics(261, font, language, 2, "E", "Alt", "C", "H"),
                new InstructionsPage.Metrics(261, HeadlessFixtures.uninitialized(Font.class), language, 1, "E", "Alt", "C", "H"),
                new InstructionsPage.Metrics(261, font, language, 1, "I", "Alt", "C", "H"),
                new InstructionsPage.Metrics(261, font, language, 1, "E", "Control", "C", "H"),
                new InstructionsPage.Metrics(261, font, language, 1, "E", "Alt", "K", "H"),
                new InstructionsPage.Metrics(261, font, language, 1, "E", "Alt", "C", "J"))) {
            var previous = guide.layout(base, measure);
            var next = guide.layout(changed, measure);
            assertNotSame(previous, next);
            assertEquals(changed.contentWidth(), next.maximumHeight());
        }
    }

    @Test
    void controlsAndBrowserResolveKeysFromTheSameLayoutInputs() {
        var metrics = new InstructionsPage.Metrics(261, HeadlessFixtures.uninitialized(Font.class),
            Language.getInstance(), 1, "I", "Left Alt", "K", "J");
        var pages = new InstructionsPage.Guide().pages(true, List.of());
        var keys = pages.get(1).sections(true).stream().flatMap(section -> section.lines().stream())
            .flatMap(line -> line.resolvedBinds(metrics).stream()).toList();
        if (com.salts_inventory_update.VersionInfo.MINECRAFT_VERSION.equals("1.21.1")) {
            assertEquals(List.of("I", "K", "Hold I", "Esc", "Left Alt"), keys);
            var browser = pages.get(14).sections(true).stream().flatMap(section -> section.lines().stream()).toList();
            assertTrue(browser.stream().anyMatch(line -> line.text().contains("edge tab")));
            assertEquals(List.of("R", "U"), browser.stream().flatMap(line -> line.resolvedBinds(metrics).stream()).toList());
            return;
        }
        assertEquals(List.of("I", "K", "J", "Hold I", "Esc", "Left Alt"), keys);
        assertEquals(List.of("J"), pages.get(14).sections(true).stream().flatMap(section -> section.lines().stream())
            .filter(line -> line.text().equals("Toggle the browser window.")).findFirst().orElseThrow().resolvedBinds(metrics));
    }
}
