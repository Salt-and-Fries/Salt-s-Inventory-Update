package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Utilitarian adds the TPS meter to vanilla categories. Only 26.1.2 ships the overflow layers. */
public final class UtilitarianHud {
    private final Minecraft mc = Minecraft.getInstance();
    private final boolean overflow;

    public UtilitarianHud(String version) { overflow = version.equals("26.1.2"); }

    public List<CatalogProbe> items() {
        return List.of(new CatalogProbe("utilitarian", "utilitarian", "minecraft:redstone_blocks",
                "utilitarian:tps_meter", "tps meter", false));
    }

    public void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Runnable inventory, BooleanSupplier opened, Runnable hover, Runnable close,
                         BooleanSupplier returned, Consumer<String> capture) {
        steps.add("utilitarian-ready", () -> {
            // Omit the fixture's Creative and Survival command echoes from the armor row.
            try {
                var chat = WorkshopFixture.read(mc.gui, "getChat");
                chat.getClass().getMethod("clearMessages", boolean.class).invoke(chat, false);
            } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot clear fixture messages", e); }
        }, returned, () -> {}, 5);
        if (overflow) {
            steps.add("utilitarian-boosted", () -> server.accept(p -> change(p, true)),
                    () -> done.getAsBoolean() && returned.getAsBoolean() && matches(mc.player, true),
                    () -> capture.accept("utilitarian-boosted"), 25);
            steps.add("utilitarian-list", () -> mc.options.keyPlayerList.setDown(true),
                    () -> listVisible() && matches(mc.player, true), () -> capture.accept("utilitarian-list"), 15);
            steps.add("utilitarian-release", () -> mc.options.keyPlayerList.setDown(false), () -> !listVisible(), () -> {}, 6);
        }
        steps.add("utilitarian-inventory-open", inventory, opened, () -> {}, 8);
        steps.add("utilitarian-inventory", hover, () -> opened.getAsBoolean() && matches(mc.player, overflow), () -> {
            var stack = mc.player.inventoryMenu.getSlot(36).getItem();
            String description = Component.translatable("item.utilitarian.tps_meter_description").getString();
            if (description.startsWith("item.utilitarian.") || Screen.getTooltipFromItem(mc, stack).stream()
                    .filter(c -> c.getString().contains(description)).count() != 1)
                throw new IllegalStateException("Missing TPS meter description on " + stack);
            capture.accept("utilitarian-inventory");
        }, 10);
        steps.add("utilitarian-return", close, returned, () -> {}, 7);
        if (overflow) steps.add("utilitarian-recovered", () -> server.accept(p -> change(p, false)),
                () -> done.getAsBoolean() && matches(mc.player, false) && !listVisible(),
                () -> capture.accept("utilitarian-recovered"), 25);
    }

    private boolean listVisible() {
        return (boolean) WorkshopFixture.member(WorkshopFixture.member(mc.gui, "tabList"), "visible");
    }

    private void change(ServerPlayer player, boolean active) {
        var server = mc.getSingleplayerServer();
        Consumer<String> run = command -> server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withSuppressedOutput(), command);
        if (active) {
            // A real list objective enables vanilla's player-list renderer with one local participant.
            run.accept("scoreboard objectives add siu_hp health");
            run.accept("scoreboard objectives setdisplay list siu_hp");
        } else run.accept("scoreboard objectives remove siu_hp");
        run.accept("attribute @p minecraft:armor base set " + (active ? 28 : 0));
        run.accept(active ? "effect give @a minecraft:health_boost 120 5 true" : "effect clear @a minecraft:health_boost");
        run.accept(active ? "effect give @a minecraft:absorption 120 2 true" : "effect clear @a minecraft:absorption");
        player.setHealth(player.getMaxHealth());
        if (!matches(player, active)) throw new IllegalStateException("Utilitarian server vitals did not change");
    }

    private static boolean matches(Player player, boolean active) {
        return !player.isCreative() && player.getHealth() == (active ? 44 : 20)
                && player.getAbsorptionAmount() == (active ? 12 : 0) && player.getArmorValue() == (active ? 28 : 0)
                && player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty();
    }
}
