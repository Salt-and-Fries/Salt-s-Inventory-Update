package org.siu.fixture;

import net.minecraft.client.KeyMapping;

/** Exercise the real configured key handler, network packet and held-item provider. */
public final class ArtificeFixture {
    public static final String INSERT = "irons_artifice:lead_core_modifier";
    public static final String MENU = "irons_artifice:gun";

    private ArtificeFixture() {}

    public static void open() {
        try {
            var key = (KeyMapping) Class.forName("io.redspace.irons_artifice.client.Keybinds")
                .getField("OPEN_MODIFIER_MENU").get(null);
            // The mod consumes the click from its regular client tick handler.
            HostedInput.click(key, () -> {});
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot activate the Artifice modifier key", failure);
        }
    }
}
