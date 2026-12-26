package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Inventory items produced by the publisher's KubeJS builders in the derivatives profile. */
public enum TheurgyDerivative {
    SULFUR(9, "copper_sulfur", "Copper Ingot", "derivative-sulfur"),
    NITER(10, "wheat_niter", "Wheat", "derivative-niter");

    public final int slot;
    public final String label;
    private final String id, source;

    TheurgyDerivative(int slot, String id, String source, String label) {
        this.slot = slot;
        this.id = "kubejs:" + id;
        this.source = source;
        this.label = label;
    }

    public static void seed(ServerPlayer player, Function<String, Item> registry) {
        player.getInventory().clearContent();
        for (var material : values()) {
            var stack = new ItemStack(registry.apply(material.id));
            if (!material.matches(stack)) throw new IllegalStateException("Missing scripted item " + material.id);
            player.getInventory().setItem(material.slot, stack);
        }
        player.inventoryMenu.broadcastFullState();
    }

    public boolean matches(ItemStack stack) {
        return stack.getCount() == 1 && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(id);
    }

    public static boolean retained(Player player, boolean swapped) {
        var inventory = player.getInventory();
        return SULFUR.matches(inventory.getItem(swapped ? NITER.slot : SULFUR.slot))
            && NITER.matches(inventory.getItem(swapped ? SULFUR.slot : NITER.slot))
            && player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty();
    }

    public boolean tooltip(Minecraft mc) { return tooltip(mc, ""); }

    public boolean tooltip(Minecraft mc, String suffix) {
        var stack = mc.player.getInventory().getItem(slot);
        var lines = Screen.getTooltipFromItem(mc, stack);
        if (!matches(stack) || !stack.getHoverName().getString().contains(source)) return false;
        var key = "item." + id.replace(':', '.') + ".tooltip" + suffix;
        for (var line : lines) {
            var text = line.getContents();
            try {
                if (text.getClass().getSimpleName().equals("TranslatableContents")
                        && key.equals(text.getClass().getMethod("getKey").invoke(text))) {
                    String rendered = line.getString();
                    return !rendered.isBlank() && !rendered.contains("%s") && !rendered.equals(key);
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unable to identify generated KubeJS tooltip", failure);
            }
        }
        return false;
    }
}
