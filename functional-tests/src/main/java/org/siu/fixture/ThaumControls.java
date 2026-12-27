package org.siu.fixture;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Shared player actions against Thaumaturge's own controls on both launches. */
public record ThaumControls(String version, Steps steps,
        Consumer<BiConsumer<ServerPlayer, AbstractContainerMenu>> server, BooleanSupplier done,
        Supplier<AbstractContainerMenu> menu, Supplier<Screen> input, Supplier<Screen> view,
        BiConsumer<Integer, Integer> click, Consumer<String> capture) {
    private static final String ALUMENTUM = "thaumaturge:crucible/alumentum";

    public interface Steps {
        void add(String label, Runnable start, BooleanSupplier ready, Runnable verify, int ticks);
    }

    public void schedule(String label) {
        switch (label) {
            case "thaum-thaumatorium" -> recipes();
            case "thaum-research_table" -> research();
            case "thaum-golem_builder" -> golem();
        }
    }

    private static Object read(Object owner, String name) {
        try {
            return owner.getClass().getMethod(name).invoke(owner);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(name, error); }
    }

    private static Object field(Object owner, String name) {
        try {
            var field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(name, error); }
    }

    private static boolean catalyst(AbstractContainerMenu menu) {
        var input = menu.getSlot(0).getItem();
        return input.is(Items.COAL) && input.getCount() == 1 && menu.getCarried().isEmpty();
    }

    private boolean candidate(boolean queued) {
        var owner = menu.get();
        var rows = (List<?>) field(owner, "clientRecipes");
        if (rows.size() != 1 || !catalyst(owner)) return false;
        var entry = rows.get(0);
        return ALUMENTUM.equals(read(entry, "id").toString()) && (boolean) read(entry, "queued") == queued
                && !((ItemStack) read(entry, "output")).isEmpty();
    }

    private void recipes() {
        steps.add("thaum-catalyst", () -> server.accept((p, m) -> {
            if (m.getSlot(0).hasItem() || !((List<?>) read(read(m, "blockEntity"), "queue")).isEmpty())
                throw new IllegalStateException("Expected an empty Thaumatorium");
            m.getSlot(0).set(new ItemStack(Items.COAL));
            m.broadcastChanges();
        }), () -> done.getAsBoolean() && candidate(false), () -> capture.accept("thaum-catalyst"), 9);
        for (boolean queued : List.of(true, false)) {
            var label = queued ? "thaum-queued" : "thaum-unqueued";
            steps.add(label, () -> click.accept(56, 64), () -> candidate(queued), () -> capture.accept(label), 9);
            steps.add(label + "-server", () -> server.accept((p, m) -> {
                var recipes = ((List<?>) read(read(m, "blockEntity"), "queue")).stream().map(Object::toString).toList();
                if (!recipes.equals(queued ? List.of(ALUMENTUM) : List.of())
                        || !catalyst(m) || !p.inventoryMenu.getCarried().isEmpty())
                    throw new IllegalStateException("Unexpected Thaumatorium queue or lost catalyst " + recipes);
            }), done, () -> {}, 4);
        }
    }

    private record Pool(int aer, int ignis, int lux) {
        Pool combined() { return new Pool(aer - 1, ignis - 1, lux + 1); }

        static Pool of(Player player) {
            try {
                var pools = Class.forName("com.leclowndu93150.thaumaturge.content.research.pool.AspectPools");
                var data = pools.getMethod("data", Player.class).invoke(null, player);
                var values = (Map<?, ?>) read(data, "pool");
                return new Pool(amount(values, "aer"), amount(values, "ignis"), amount(values, "lux"));
            } catch (ReflectiveOperationException error) { throw new IllegalStateException("Aspect pool", error); }
        }

        private static int amount(Map<?, ?> map, String aspect) {
            for (var entry : map.entrySet())
                if (entry.getKey().toString().equals("thaumaturge:" + aspect)) return (int) entry.getValue();
            throw new IllegalStateException("Unknown aspect " + aspect);
        }
    }

    private EditBox search() { return (EditBox) field(view.get(), "aspectSearch"); }

    private boolean filtered(String aspect) {
        if (!search().getValue().equals(aspect)) return false;
        try {
            var palette = view.get().getClass().getDeclaredMethod("discoveredAspects");
            palette.setAccessible(true);
            var visible = (List<?>) palette.invoke(view.get());
            return visible.size() == 1 && read(read(visible.get(0), "value"), "tag").equals(aspect);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException("Aspect palette", error); }
    }

    private void research() {
        var mc = Minecraft.getInstance();
        Pool[] initial = new Pool[1];
        steps.add("thaum-pool", () -> server.accept((p, m) -> initial[0] = Pool.of(p)),
                () -> done.getAsBoolean() && initial[0].equals(Pool.of(mc.player)), () -> {}, 6);
        for (String aspect : List.of("aer", "ignis")) {
            String label = "thaum-" + aspect;
            steps.add(label + "-focus", () -> click.accept(28, 34), () -> search().isFocused(), () -> {}, 4);
            steps.add(label + "-search", () -> {
                try {
                    CreativeInput.replace(input.get(), search(), aspect, CreativeInput.classic(version));
                } catch (ReflectiveOperationException error) { throw new IllegalStateException("Aspect search", error); }
            }, () -> filtered(aspect), () -> capture.accept(label + "-search"), 6);
            steps.add(label + "-select", () -> click.accept(18, 48),
                    () -> field(view.get(), aspect.equals("aer") ? "select1" : "select2") != null, () -> {}, 7);
        }
        steps.add("thaum-combine", () -> click.accept(51, 147),
                () -> initial[0].combined().equals(Pool.of(mc.player)), () -> capture.accept("thaum-combine"), 11);
        steps.add("thaum-combine-server", () -> server.accept((p, m) -> {
            if (!initial[0].combined().equals(Pool.of(p)) || !m.getCarried().isEmpty())
                throw new IllegalStateException("Expected one Aer and one Ignis converted to one Lux");
        }), done, () -> {}, 4);
    }

    private boolean[] availability() {
        return (boolean[]) field(read(menu.get(), "blockEntity"), "hasStuff");
    }

    private boolean received(boolean[] previous) {
        var next = availability();
        return next != null && next != previous && next.length > 0 && next == field(view.get(), "lastStuff");
    }

    private Object material() {
        return read(field(view.get(), version.equals("1.21.1") ? "props" : "properties"), "material");
    }

    private void golem() {
        boolean[][] prior = new boolean[1][];
        Object[] initial = new Object[1];
        steps.add("thaum-materials", () -> {}, () -> received(null), () -> initial[0] = material(), 6);
        for (boolean next : List.of(true, false)) {
            var label = next ? "thaum-material-next" : "thaum-material-back";
            steps.add(label, () -> {
                prior[0] = availability();
                click.accept(next ? 38 : 10, 24);
            }, () -> initial[0].equals(material()) == !next && received(prior[0]),
                () -> capture.accept(label), 10);
        }
    }
}
