package com.salts_inventory_update.compat.betterblockz;

import com.salts_inventory_update.api.desktop.DesktopItemVariants;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** BetterBlockZ 0.2.10 uses a raw menu slot index. SIU authenticates the exact menu and slot instead. */
public final class BetterBlockVariants implements DesktopItemVariants {
    private static final String MOD = "betterblockz";
    private static Set<Item> members = Set.of();
    private final Method unsafe;

    private BetterBlockVariants(Method unsafe) { this.unsafe = unsafe; }

    public static void install(String version) {
        if (version.equals("0.2.10-1.20.1-forge") || version.equals("0.2.10-1.21.1-neoforge"))
            CompatibilityRegistrations.register(MOD, BetterBlockVariants::bind);
    }

    private static void bind() {
        try {
            var blocks = Class.forName("net.ricmc.betterblockz.block.ModBlocks");
            var families = new ArrayList<List<Item>>();
            // These are the exact families used by InventoryScrollHandler and BlockInteractEvents.
            var variants = (Map<?, ?>) blocks.getField("VARIANTS").get(null);
            for (var row : variants.values()) add(families, List.of((Object[]) row));
            for (var name : List.of("CYBERLIGHT_THIN", "CYBERLIGHT_THIN_ALT", "CYBERLIGHT_BAR", "CYBERLIGHT_BAR_VERTICAL"))
                add(families, (List<?>) blocks.getField(name).get(null));
            var handler = Class.forName("net.ricmc.betterblockz.BlockInteractEvents")
                    .getMethod("isUnsafeSlot", Slot.class, ItemStack.class);
            members = DesktopItemVariants.register(families, new BetterBlockVariants(handler));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing BetterBlockZ inventory controls", failure);
        }
    }

    private static void add(List<List<Item>> families, List<?> row) {
        if (row.size() < 2) return;
        families.add(row.stream().map(entry -> ((Block) ((Supplier<?>) entry).get()).asItem()).toList());
    }

    @Override public boolean allows(Slot slot) {
        try {
            return !(boolean) unsafe.invoke(null, slot, slot.getItem());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot check BetterBlockZ slot", failure);
        }
    }

    @Override public boolean modifierHeld() { return Client.held(); }

    public static void installClient() {
        if (!members.isEmpty()) CompatibilityRegistrations.register(MOD, Client::bind);
    }

    private static final class Client {
        private static net.minecraft.client.KeyMapping modifier;

        static void bind() {
            try {
                // Read the same lazily-created key as InventoryScrollHandler, including later rebinds.
                modifier = (net.minecraft.client.KeyMapping) Class.forName("net.ricmc.betterblockz.client.keymap.ModKeyMappings")
                        .getMethod("getBlockzScrollModifier").invoke(null);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing BetterBlockZ scroll modifier", failure);
            }
            com.salts_inventory_update.api.client.desktop.DesktopMouseFocus.register((code, button, hovered) ->
                    !button && code == key() && members.contains(hovered.getItem()));
            com.salts_inventory_update.api.client.desktop.DesktopHotbarChord.register(
                    new com.salts_inventory_update.compat.nativewindows.VariantModifier(modifier, members::contains));
        }

        private static int key() {
            if (modifier == null || modifier.isUnbound()) return -1;
            var key = modifier.getKey();
            return key.getType() == com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM ? key.getValue() : -1;
        }

        static boolean held() {
            int key = key();
            return key >= 0 && com.mojang.blaze3d.platform.InputConstants.isKeyDown(
                    net.minecraft.client.Minecraft.getInstance().getWindow().getWindow(), key);
        }
    }
}
