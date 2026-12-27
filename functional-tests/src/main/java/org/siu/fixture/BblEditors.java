package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** In Routers 2.14.4 Shift-use opens a local selector. Selecting a suggestion
 * commits directly through the mod, without creating a menu. */
public record BblEditors(String version, Supplier<Object> active, Consumer<Consumer<ServerPlayer>> server,
                         BooleanSupplier done, BiConsumer<String, String> capture, Steps steps) {
    public interface Steps {
        void add(String label, Runnable start, BooleanSupplier ready, Runnable verify, int ticks);
    }

    public void schedule() {
        var mc = Minecraft.getInstance();
        for (String kind : List.of("mod", "tag", "stock")) {
            String label = "bbl-" + kind;
            String id = "routers:" + kind + "_filter";
            String query = FieldNetworkFixture.query(label);
            var items = BuiltInRegistries.ITEM;
            var filter = items.stream().filter(i -> id.equals(String.valueOf(items.getKey(i)))).findFirst().orElseThrow();
            steps.add(label + "-place", () -> server.accept(player -> {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(filter));
                player.inventoryMenu.broadcastFullState();
            }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(filter) && closed(), () -> {}, 5);
            steps.add(label + "-plain", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                    this::closed, () -> {}, 4);
            open(label, () -> capture.accept(label, id));
            // Suggestions update while typing. Wait beyond a catch-up frame for the dropdown to be painted.
            steps.add(label + "-query", () -> {
                var count = box("countBox");
                if (count.visible != kind.equals("stock")) throw new IllegalStateException("Wrong amount field for " + kind);
                if (count.visible) replace(count, "37");
                replace(box("searchBox"), query.substring(0, query.length() - 1));
            }, () -> suggestions().contains(query), () -> capture.accept(label + "-query", id), 12);
            steps.add(label + "-select", () -> {
                var search = box("searchBox");
                HostedInput.click(screen(), version, search.getX() + 7, search.getY() + 23 + 12 * suggestions().indexOf(query));
            }, () -> query.equals(box("searchBox").getValue()) && configured(mc.player.getMainHandItem(), label),
                    () -> {}, 6);
            steps.add(label + "-close", this::escape, this::closed, () -> {}, 5);
            steps.add(label + "-server", () -> server.accept(player -> {
                var hand = player.getMainHandItem();
                if (!hand.is(filter) || hand.getCount() != 1 || !configured(hand, label)
                        || player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty())
                    throw new IllegalStateException("Missing saved standalone filter " + label);
            }), done, () -> {}, 3);
            open(label + "-reopen", () -> {
                if (!query.equals(box("searchBox").getValue()) || !FieldNetworkFixture.preview(screen())
                        || kind.equals("stock") && !"37".equals(box("countBox").getValue()))
                    throw new IllegalStateException("Stale filter on reopening " + label);
                capture.accept(label + "-reopen", id);
            });
            steps.add(label + "-exit", this::escape, this::closed, () -> {}, 5);
        }
    }

    private void open(String name, Runnable verify) {
        var mc = Minecraft.getInstance();
        steps.add(name + "-sneak", () -> mc.options.keyShift.setDown(true), () -> mc.player.isShiftKeyDown(), () -> {}, 3);
        steps.add(name + "-open", () -> {
            try {
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            } finally {
                mc.options.keyShift.setDown(false);
            }
        }, () -> active.get() instanceof Screen current
                && current.getClass().getName().equals("com.benbenlaw.routers.screen.ConfigScreen")
                && mc.player.containerMenu == mc.player.inventoryMenu, verify, 6);
    }

    private boolean closed() {
        var mc = Minecraft.getInstance();
        return active.get() == null && mc.player.containerMenu == mc.player.inventoryMenu && !mc.player.isShiftKeyDown();
    }

    private Screen screen() { return (Screen) active.get(); }
    private void escape() { CreativeInput.tap(screen(), InputConstants.KEY_ESCAPE, false); }
    private List<?> suggestions() { return (List<?>) FieldNetworkFixture.member(screen(), "suggestionValues"); }
    private EditBox box(String name) { return (EditBox) FieldNetworkFixture.member(screen(), name); }

    private void replace(EditBox field, String value) {
        HostedInput.click(screen(), version, field.getX() + 4, field.getY() + 4);
        try {
            CreativeInput.replace(screen(), field, value, false);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot type in router editor", failure);
        }
    }

    private static boolean configured(ItemStack stack, String label) {
        if (!label.equals("bbl-stock")) return FieldNetworkFixture.serverValue(stack, label, false);
        Object stock = FieldNetworkFixture.component(stack, label);
        if (stock == null) return false;
        try {
            var sample = (ItemStack) stock.getClass().getMethod("stack").invoke(stock);
            return FieldNetworkFixture.query(label).equals(String.valueOf(BuiltInRegistries.ITEM.getKey(sample.getItem())))
                    && (int) stock.getClass().getMethod("amount").invoke(stock) == 37;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing stock filter data", failure);
        }
    }
}
