package com.salts_inventory_update.compat.nativewindows;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

class CreativeTooltipLabelsTest {
    private static final Component TITLE = Component.literal("Task Screen");
    private static final Component MOD = Component.literal("FTB Quests");
    private static final Component ID = Component.literal("ftbquests:task_screen");

    @Test void requireAnOwnerOnlyBeforeRemainingDetails() {
        var tab = Component.literal("Functional Blocks");
        var advanced = new CreativeTooltipLines.Labels(List.of(TITLE, tab, ID), 2);
        assertTrue(advanced.needsOwner(MOD));
        assertFalse(advanced.needsOwner(null));
        assertFalse(new CreativeTooltipLines.Labels(List.of(TITLE, tab), 2).needsOwner(MOD));
        assertFalse(new CreativeTooltipLines.Labels(List.of(TITLE, ID), 0).needsOwner(MOD));
    }

    @Test void moddedTabsSuppressOnlyTheirOwnOwner() {
        var labels = new CreativeTooltipLines.Labels(List.of(TITLE, Component.literal("Functional Blocks"),
                Component.literal("FTB QUESTS - Blocks"), ID), 3);
        assertFalse(labels.needsOwner(MOD));
        assertTrue(labels.needsOwner(Component.literal("Other Tools")));
    }
}
