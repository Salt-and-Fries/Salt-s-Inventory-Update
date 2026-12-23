package org.siu.fixture;

import java.util.Optional;
import net.minecraft.client.KeyMapping;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Both Curios releases expose the same two-slot handler. Use the second
 * slot to catch integrations that always claim the first matching group. */
public final class RefinedGear {
    public static final String GROUP = "refinedstorage_curios_integration";
    public static final int INDEX = 1;
    private static final String API = "top.theillusivec4.curios.api.";

    private RefinedGear() {}

    private static Object slots(Player player) throws ReflectiveOperationException {
        var inventory = (Optional<?>) Class.forName(API + "CuriosApi")
                .getMethod("getCuriosInventory", LivingEntity.class).invoke(null, player);
        var handler = (Optional<?>) Class.forName(API + "type.capability.ICuriosItemHandler")
                .getMethod("getStacksHandler", String.class).invoke(inventory.orElseThrow(), GROUP);
        return Class.forName(API + "type.inventory.ICurioStacksHandler")
                .getMethod("getStacks").invoke(handler.orElseThrow());
    }

    private static Class<?> stackType() throws ReflectiveOperationException {
        return Class.forName(API + "type.inventory.IDynamicStackHandler");
    }

    public static ItemStack equipped(Player player) {
        try {
            return (ItemStack) stackType().getMethod("getStackInSlot", int.class).invoke(slots(player), INDEX);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Missing Refined Storage accessory slot", ex);
        }
    }

    public static void exchange(ServerPlayer player) {
        try {
            var held = player.getMainHandItem();
            var existing = equipped(player);
            if (held.isEmpty() == existing.isEmpty()) throw new IllegalStateException("Expected one wearable grid");
            stackType().getMethod("setStackInSlot", int.class, ItemStack.class).invoke(slots(player), INDEX, held);
            player.setItemInHand(InteractionHand.MAIN_HAND, existing);
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Unable to equip Refined Storage item", ex);
        }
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
