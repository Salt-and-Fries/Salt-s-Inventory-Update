package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Verify the pack's actual KubeJS or KubeGroovy tooltip with the installed scripts unchanged. */
public final class PackScripts {
    public static final String ORE = "allthemodium:allthemodium_ore";
    private final Item ore;
    private ItemStack previous;

    public PackScripts(Item ore) { this.ore = ore; }

    public void seed(Player player) {
        previous = player.getInventory().getItem(FlyPonder.SLOT).copy();
        FlyPonder.seed(player, ore);
    }

    public boolean ready(Minecraft mc) {
        return FlyPonder.retained(mc.player, ore);
    }

    public void verify(Minecraft mc) {
        var stack = mc.player.getInventory().getItem(FlyPonder.SLOT);
        var lines = Screen.getTooltipFromItem(mc, stack).stream().map(line -> line.getString()).toList();
        if (!ready(mc) || lines.stream().noneMatch(s -> s.contains("Needs at least Netherite"))
                || lines.stream().noneMatch(s -> s.contains("Deep Dark Biome")))
            throw new IllegalStateException("Missing pack ore mining instructions " + lines);
    }

    public void restore(Player player, Item expected) {
        if (!FlyPonder.retained(player, expected) || player.containerMenu != player.inventoryMenu)
            throw new IllegalStateException("Unexpected item or menu after pack script checks");
        player.getInventory().setItem(FlyPonder.SLOT, previous);
        player.inventoryMenu.broadcastFullState();
    }

    public boolean restored(Minecraft mc) {
        return ItemStack.matches(previous, mc.player.getInventory().getItem(FlyPonder.SLOT))
                && mc.player.inventoryMenu.getCarried().isEmpty();
    }
}
