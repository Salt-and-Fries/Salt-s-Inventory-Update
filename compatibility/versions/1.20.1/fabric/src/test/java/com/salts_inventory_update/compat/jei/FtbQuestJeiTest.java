package com.salts_inventory_update.compat.jei;

import static org.junit.jupiter.api.Assertions.*;
import com.salts_inventory_update.compat.ResourceIds;
import java.util.List;
import mezz.jei.api.IModPlugin;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

class FtbQuestJeiTest {
    public static final class Publisher implements IModPlugin {
        @Override public ResourceLocation getPluginUid() {
            return ResourceIds.of("ftbxmodcompat", "ftbquests_jei");
        }
    }

    public static final class Other implements IModPlugin {
        @Override public ResourceLocation getPluginUid() {
            return ResourceIds.of("example", "recipes");
        }
    }

    @Test void retainsExistingPluginsAndInstallsThePublisherOnce() throws ReflectiveOperationException {
        var original = List.<IModPlugin>of(new Other());
        var result = FtbQuestJei.appendMissing(original, Publisher.class);
        assertEquals(2, result.size());
        assertSame(original.get(0), result.get(0));
        assertInstanceOf(Publisher.class, result.get(1));
        assertSame(result, FtbQuestJei.appendMissing(result, Publisher.class));
        assertEquals(1, original.size());
    }

    @Test void leavesOtherProvidersAndExistingOwnersAlone() throws ReflectiveOperationException {
        var occupied = List.<IModPlugin>of(new IModPlugin() {
            @Override public ResourceLocation getPluginUid() { return new Publisher().getPluginUid(); }
        });
        assertSame(occupied, FtbQuestJei.appendMissing(occupied, Publisher.class));
        var empty = List.<IModPlugin>of();
        assertSame(empty, FtbQuestJei.appendMissing(empty, Other.class));
        var existing = List.<IModPlugin>of(new Other());
        assertSame(existing, FtbQuestJei.appendMissing(existing, Other.class));
    }
}
