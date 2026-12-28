package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Both addons contribute similarly named books. Keep their identities through the ordinary equipment path. */
public final class SpellGear {
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;
    private final List<CatalogProbe> samples;

    public SpellGear(String version) {
        this.version = version;
        var hat = sample("mage-hat", "allthewizardgear", "allthemodium_mage_helmet", "allthemodium mage hat");
        var boots = sample("arcanist-boots", "allthearcanistgear", "allthemodium_boots", "allthemodium arcanist boots");
        var tome = sample("mage-volume", "allthewizardgear", "allthemodium_spell_book", "allthemodium spell book");
        var book = sample("arcanist-volume", "allthearcanistgear", "allthemodium_spell_book", "allthemodium spell book");
        samples = version.equals("1.20.1") ? List.of(tome, hat, boots) : List.of(book, hat, boots, tome);
    }

    private static CatalogProbe sample(String label, String mod, String item, String query) {
        return new CatalogProbe(label, mod, null, mod + ":" + item, query, false);
    }

    public List<CatalogProbe> items() { return samples; }

    public void schedule(HostedSteps steps, Runnable open, BooleanSupplier ready, IntConsumer hover, IntConsumer click,
                         Runnable close, Supplier<Screen> current, Consumer<Consumer<ServerPlayer>> server,
                         BooleanSupplier done, Consumer<String> capture) {
        steps.add("wardrobe-open", open, ready, () -> {}, 8);
        inspect(steps, ready, hover, capture, "hat", 1);
        inspect(steps, ready, hover, capture, "boots", 2);
        inspect(steps, ready, hover, capture, "wizard", samples.size() == 4 ? 3 : 0);
        if (samples.size() == 4) inspect(steps, ready, hover, capture, "arcanist", 0);
        for (boolean worn : new boolean[] {true, false}) {
            var label = worn ? "wardrobe-worn" : "wardrobe-returned";
            for (int i = 1; i <= 2; i++) {
                int index = i;
                int armor = i == 1 ? 5 : 8;
                int from = worn ? 36 + i : armor;
                int to = worn ? armor : 36 + i;
                steps.add(label + "-pick-" + i, () -> click.accept(from),
                        () -> samples.get(index).matches(mc.player.inventoryMenu.getCarried()), () -> {}, 5);
                steps.add(label + "-place-" + i, () -> click.accept(to),
                        () -> owns(mc.player, index, to) && mc.player.inventoryMenu.getCarried().isEmpty(), () -> {}, 6);
            }
            steps.add(label, () -> hover.accept(worn ? 5 : 37), () -> ready.getAsBoolean() && intact(mc.player, worn),
                    () -> capture.accept(label), 9);
            steps.add(label + "-server", () -> server.accept(player -> {
                if (!intact(player, worn)) throw new IllegalStateException("Equipment mismatch " + label);
            }), done, () -> {}, 5);
        }
        steps.add("wardrobe-closed", close, () -> current.get() == null && intact(mc.player, false), () -> {}, 8);
        if (samples.size() == 4) {
            for (var page : List.of(ArsFixture.Page.BOOK, ArsFixture.Page.RADIAL)) {
                String label = "wardrobe-" + (page == ArsFixture.Page.BOOK ? "book" : "radial");
                steps.add(label, () -> page.open(mc, BlockPos.ZERO),
                        () -> OccultGuide.displayed(mc, current.get(), page.type(version)),
                        () -> capture.accept(label), 12);
                steps.add(label + "-return", () -> page.close(current.get()),
                        () -> current.get() == null && intact(mc.player, false), () -> {}, 8);
            }
        }
    }

    private void inspect(HostedSteps steps, BooleanSupplier ready, IntConsumer hover, Consumer<String> capture,
                         String label, int index) {
        steps.add("wardrobe-" + label, () -> hover.accept(36 + index),
                () -> ready.getAsBoolean() && owns(mc.player, index, 36 + index),
                () -> {
                    String owner = switch (label) {
                        case "wizard" -> "allthewizardgear:allthemodium_spell_book";
                        case "arcanist" -> "allthearcanistgear:allthemodium_spell_book";
                        default -> null;
                    };
                    var item = mc.player.inventoryMenu.getSlot(36 + index).getItem().getItem();
                    if (owner != null && !owner.equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString()))
                        throw new IllegalStateException("Wrong book in " + label);
                    capture.accept("wardrobe-" + label);
                }, 10);
    }

    private boolean owns(Player player, int index, int slot) {
        return samples.get(index).matches(player.inventoryMenu.getSlot(slot).getItem());
    }

    private boolean intact(Player player, boolean worn) {
        if (!player.inventoryMenu.getCarried().isEmpty()) return false;
        for (int i = 0; i < samples.size(); i++) {
            int armor = i == 1 ? 5 : i == 2 ? 8 : -1;
            if (!owns(player, i, worn && armor > 0 ? armor : 36 + i)) return false;
            if (armor > 0 && player.inventoryMenu.getSlot(worn ? 36 + i : armor).hasItem()) return false;
        }
        return true;
    }
}
