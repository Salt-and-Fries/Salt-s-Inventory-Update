package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Items created by publisher builders or a configured crop in an isolated game. */
public enum GeneratedItem {
    SULFUR(9, "kubejs:copper_sulfur", "Copper Ingot", "derivative-sulfur"),
    NITER(10, "kubejs:wheat_niter", "Wheat", "derivative-niter"),
    SUN(9, "kubejs:sun_ritual", "Sun Ritual", "packdata-ritual"),
    MOON(10, "kubejs:moon_ritual", "Moon Ritual", "packdata-companion"),
    SEEDS(10, "mysticalagriculture:sunstone_seeds", "Sunstone", "packdata-companion");

    public final int slot;
    public final String label;
    private final String id, source;

    GeneratedItem(int slot, String id, String source, String label) {
        this.slot = slot;
        this.id = id;
        this.source = source;
        this.label = label;
    }

    public static Pair pair(String scenario, String version) {
        return switch (scenario) {
            case "derivatives" -> new Pair("derivative-", SULFUR, NITER);
            case "packdata" -> new Pair("packdata-", SUN, version.equals("1.20.1") ? SEEDS : MOON);
            default -> throw new IllegalArgumentException(scenario);
        };
    }

    public record Pair(String prefix, GeneratedItem first, GeneratedItem second) {
        public java.util.List<GeneratedItem> items() { return java.util.List.of(first, second); }

        public void seed(ServerPlayer player, Function<String, Item> registry) {
            player.getInventory().clearContent();
            for (var material : items()) {
                var stack = new ItemStack(registry.apply(material.id));
                if (!material.matches(stack)) throw new IllegalStateException("Missing generated item " + material.id);
                player.getInventory().setItem(material.slot, stack);
            }
            player.inventoryMenu.broadcastFullState();
        }

        public boolean retained(Player player, boolean swapped) {
            var inventory = player.getInventory();
            return first.matches(inventory.getItem(swapped ? second.slot : first.slot))
                    && second.matches(inventory.getItem(swapped ? first.slot : second.slot))
                    && player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty();
        }
    }

    public boolean matches(ItemStack stack) {
        return stack.getCount() == 1 && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(id);
    }

    public boolean tooltip(Minecraft mc) { return tooltip(mc, ""); }

    public boolean tooltip(Minecraft mc, String suffix) {
        var stack = mc.player.getInventory().getItem(slot);
        var lines = Screen.getTooltipFromItem(mc, stack);
        if (!matches(stack) || !stack.getHoverName().getString().contains(source)) return false;
        if (this == SEEDS)
            return lines.stream().anyMatch(line -> line.getString().contains("Sunstone Seeds"));
        if (this == SUN || this == MOON) {
            String expected = this == SUN ? "Summon a bright spirit" : "Summon a night spirit";
            return stack.getItem().getClass().getSimpleName().equals("DummyTooltipItem")
                    && lines.stream().anyMatch(line -> line.getString().contains(expected));
        }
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
