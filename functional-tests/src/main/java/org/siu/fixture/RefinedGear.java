package org.siu.fixture;

import net.minecraft.client.KeyMapping;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Both Curios releases expose the same two-slot handler. Use the second
 * slot to catch integrations that always claim the first matching group. */
public final class RefinedGear {
    public static final String GROUP = "refinedstorage_curios_integration";
    public static final int INDEX = 1;
    private static final CurioGear GEAR = new CurioGear(GROUP, INDEX);

    private RefinedGear() {}

    public static ItemStack equipped(Player player) {
        return GEAR.equipped(player);
    }

    public static void exchange(ServerPlayer player) {
        GEAR.exchange(player);
    }

    public static void open(String name) {
        try {
            var mappings = Class.forName("com.refinedmods.refinedstorage.common.content.KeyMappings");
            var getter = switch (name) {
                case "rs-worn-portable_grid_item" -> "getOpenPortableGrid";
                case "rs-worn-wireless_grid" -> "getOpenWirelessGrid";
                case "rs-worn-wireless_autocrafting_monitor" -> "getOpenWirelessAutocraftingMonitor";
                default -> throw new IllegalArgumentException(name);
            };
            var mapping = (KeyMapping) mappings.getMethod(getter).invoke(mappings.getField("INSTANCE").get(null));
            // NeoForge consumes these bindings during InputEvent.Key, never on a tick.
            // Run that same handler before the fixture restores the original binding.
            var input = Class.forName("com.refinedmods.refinedstorage.common.AbstractClientModInitializer")
                    .getDeclaredMethod("handleInputEvents");
            input.setAccessible(true);
            HostedInput.click(mapping, () -> input.invoke(null));
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Wireless control unavailable for " + name, ex);
        }
    }
}
