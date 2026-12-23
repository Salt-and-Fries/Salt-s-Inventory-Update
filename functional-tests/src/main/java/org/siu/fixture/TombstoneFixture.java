package org.siu.fixture;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Trigger the mod's registered binding. Its own post-tick listener is
 * responsible for constructing the page with live player/capability data. */
public enum TombstoneFixture {
    KNOWLEDGE("Knowledge"), COMPENDIUM("Compendium"), CONFIG("Config");

    public final String label;
    private final String type;

    TombstoneFixture(String page) {
        label = "tb-" + page.toLowerCase(java.util.Locale.ROOT);
        type = "ovh.corail.tombstone.gui.Screen" + page;
    }

    public void open(String version) {
        String holder = version.equals("1.20.1") ? "event.ClientEventHandler" : "registry.ModKeybinds";
        try {
            Class<?> controls = Class.forName("ovh.corail.tombstone." + holder);
            var key = (KeyMapping) controls.getField("KEYBIND_" + name()).get(null);
            HostedInput.click(key, () -> {});
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Corail Tombstone binding " + name(), failure);
        }
    }

    public boolean visible(Object screen) {
        return screen != null && screen.getClass().getName().equals(type);
    }

    public boolean restored(Minecraft minecraft, double scale) {
        return minecraft.player.containerMenu == minecraft.player.inventoryMenu
                && minecraft.getWindow().getGuiScale() == scale;
    }
}
