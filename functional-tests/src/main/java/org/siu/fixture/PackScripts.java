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

    public void verify(Minecraft mc, boolean atm10) {
        if (atm10) checkKubeTweaks();
        var stack = mc.player.getInventory().getItem(FlyPonder.SLOT);
        var lines = Screen.getTooltipFromItem(mc, stack).stream().map(line -> line.getString()).toList();
        if (!ready(mc) || lines.stream().noneMatch(s -> s.contains("Needs at least Netherite"))
                || lines.stream().noneMatch(s -> s.contains("Deep Dark Biome")))
            throw new IllegalStateException("Missing pack ore mining instructions " + lines);
    }

    // KubeJS Tweaks publishes the live JEI handle for scripts and supplies the
    // AE2 in-world tooltip service loader. Neither hook creates a new window.
    private static void checkKubeTweaks() {
        try {
            var globals = (java.util.Map<?, ?>) Class.forName("dev.latvian.mods.kubejs.plugin.builtin.BuiltinKubeJSPlugin")
                    .getField("GLOBAL").get(null);
            var runtime = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
            if (runtime == null || globals.get("jeiRuntime") != runtime)
                throw new IllegalStateException("Scripts did not receive the active JEI runtime");
            var providers = Class.forName("appeng.integration.modules.igtooltip.TooltipProviders");
            var loader = (java.util.ServiceLoader<?>) providers.getField("LOADER").get(null);
            if (loader.stream().noneMatch(p -> p.type() == providers))
                throw new IllegalStateException("Missing AE2 tooltip provider");
            System.out.println("SIU_PACK KubeJS Tweaks active JEI runtime and AE2 tooltip provider");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect ATM10 script integrations", failure);
        }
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
