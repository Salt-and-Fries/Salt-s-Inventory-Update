package org.siu.fixture;

import net.minecraft.client.KeyMapping;

/** Force storage opens from the upstream V binding while a compatible tool is held. */
public final class ForceCraftFixture {
    public static final String ROD = "forcecraft:force_rod";
    public static final String CARD = "forcecraft:item_card";

    private ForceCraftFixture() {}

    public static void openTool() {
        try {
            var handler = Class.forName("com.mrbysco.forcecraft.client.KeybindHandler");
            HostedInput.click((KeyMapping) handler.getField("KEY_FORCE").get(null), () -> {});
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot press ForceCraft's force storage binding", failure);
        }
    }
}
