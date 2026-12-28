package com.salts_inventory_update.client;

import static org.junit.jupiter.api.Assertions.*;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext.CreativeItem;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

class CreativeCatalogTooltipTest {
    @Test void matchesOnlyTheHoveredObjectAndRestoresNestedAndFailingDraws() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var source = new ItemStack(new FixtureItem(Items.OAK_LOG, 64));
        var parent = new CreativeItem(CreativeModeTabs.searchTab(), "oak", source);
        var child = new CreativeItem(CreativeModeTabs.searchTab(), "#logs", source);
        var oak = parent.stack();
        var other = child.stack();
        assertNotSame(source, oak);
        assertNotSame(oak, other);
        assertNull(CreativeCatalog.tooltipFor(oak));
        assertThrows(IllegalStateException.class, () -> CreativeCatalog.withTooltip(parent, () -> {
            assertSame(parent, CreativeCatalog.tooltipFor(oak));
            assertNull(CreativeCatalog.tooltipFor(source));
            assertNull(CreativeCatalog.tooltipFor(other));
            assertThrows(IllegalArgumentException.class, () -> CreativeCatalog.withTooltip(child, () -> {
                assertNull(CreativeCatalog.tooltipFor(oak));
                assertSame(child, CreativeCatalog.tooltipFor(other));
                throw new IllegalArgumentException("nested tooltip");
            }));
            assertSame(parent, CreativeCatalog.tooltipFor(oak));
            assertNull(CreativeCatalog.tooltipFor(other));
            throw new IllegalStateException("outer tooltip");
        }));
        assertNull(CreativeCatalog.tooltipFor(oak));
        assertNull(CreativeCatalog.tooltipFor(other));
    }
}
