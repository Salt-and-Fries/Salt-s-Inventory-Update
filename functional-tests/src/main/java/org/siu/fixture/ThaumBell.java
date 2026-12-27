package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** A real provider seal and a world order without a delivery golem. */
public record ThaumBell(String version, HostedSteps steps, Supplier<BlockPos> location,
        Consumer<Consumer<ServerPlayer>> submit, BooleanSupplier done, Function<ServerPlayer, ServerLevel> world,
        Function<ServerPlayer, AbstractContainerMenu> owner, Function<String, Item> item, BooleanSupplier open,
        Supplier<AbstractContainerMenu> menu, Supplier<Screen> input, Supplier<Screen> view,
        BiConsumer<Integer, Integer> hover, BiConsumer<Integer, Integer> click, BiConsumer<Integer, Integer> slot,
        Runnable sample, IntSupplier carried, Consumer<String> close, Consumer<String> capture) {
    private static final String SEAL = "thaumaturge:seal_provider";
    private static final String BELL = "thaumaturge:golem_bell";
    private static final String ROOT = "com.leclowndu93150.thaumaturge.api.golems.";

    public void schedule(Runnable inventory) {
        var mc = Minecraft.getInstance();
        steps.add("bell-setup", () -> submit.accept(this::setup), () -> done.getAsBoolean()
                && mc.player.getMainHandItem().is(item.apply(SEAL))
                && mc.level.getBlockState(location.get()).is(Blocks.BARREL), () -> {}, 10);
        steps.add("bell-place", () -> ThaumFixture.use(mc, location.get()),
                () -> mc.player.getMainHandItem().isEmpty(), () -> {}, 10);
        steps.add("bell-equip", () -> submit.accept(player -> {
            if (!player.getMainHandItem().isEmpty()) throw new IllegalStateException("Unspent seal");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item.apply(BELL)));
            player.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(item.apply(BELL)), () -> {}, 8);
        steps.add("bell-open", () -> ThaumFixture.use(mc, location.get()), open, () -> {}, 13);
        steps.add("bell-seal", () -> hover.accept(88, 21), () -> !overFilter(), () -> capture.accept("bell-seal"), 6);
        steps.add("bell-hover", () -> hover.accept(88, 116), this::overFilter, () -> capture.accept("bell-hover"), 8);
        steps.add("bell-leave", () -> hover.accept(88, 21), () -> !overFilter(), () -> {}, 5);
        tab("bell-priority", "PRIORITY");
        steps.add("bell-up", () -> click.accept(102, 60), () -> priority(menu.get()) == 1,
                () -> capture.accept("bell-up"), 9);
        tab("bell-filter", "FILTER");
        inventory.run();
        steps.add("bell-pick", sample, () -> carried.getAsInt() == 3, () -> {}, 7);
        steps.add("bell-copy", () -> slot.accept(0, 0), () -> carried.getAsInt() == 3
                && menu.get().getSlot(0).getItem().is(Items.GOLD_INGOT), () -> {}, 8);
        steps.add("bell-ghost", sample, () -> carried.getAsInt() == 0 && mc.player.getInventory().countItem(Items.GOLD_INGOT) == 3,
                () -> capture.accept("bell-ghost"), 9);
        witness("bell-ghost-server", true);
        steps.add("bell-clear", () -> slot.accept(0, 1), () -> carried.getAsInt() == 0
                && !menu.get().getSlot(0).hasItem(), () -> capture.accept("bell-clear"), 9);
        witness("bell-clear-server", false);
        close.accept("bell-seal");
        steps.add("bell-crouch", () -> {
            HostedInput.aim(mc, mc.player.getEyePosition().add(0, 8, 1));
            shift(true);
        }, () -> mc.player.isShiftKeyDown(), () -> {}, 6);
        steps.add("bell-stock", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND), open, () -> {
            shift(false);
            capture.accept("bell-stock");
            if (!stock(menu.get(), Items.DIAMOND, 6) || !stock(menu.get(), Items.STONE, 3))
                throw new IllegalStateException("Missing provider stock");
        }, 15);
        steps.add("bell-focus", () -> click.accept(149, 200), () -> search().isFocused(), () -> {}, 6);
        steps.add("bell-find", this::query, () -> search().getValue().equals("diam")
                && !menu.get().getSlot(1).hasItem() && menu.get().getSlot(0).getItem().is(Items.DIAMOND),
                () -> capture.accept("bell-find"), 10);
        steps.add("bell-select", () -> slot.accept(0, 0), () -> (int) read("selectedSlot") == 0
                        && ((ItemStack) read("selectedStack")).is(Items.DIAMOND)
                        && (int) read("requestCount") == 1 && carried.getAsInt() == 0,
                () -> capture.accept("bell-select"), 8);
        steps.add("bell-send", () -> click.accept(116, 200), () -> carried.getAsInt() == 0, () -> {}, 7);
        steps.add("bell-queued", () -> submit.accept(this::order), done, () -> {}, 6);
        close.accept("bell-stock");
    }

    private boolean overFilter() {
        return view.get().children().stream().anyMatch(entry -> entry instanceof AbstractWidget control
                && control.isHovered() && control.getClass().getName().endsWith("SealScreen$StateButton")
                && control.getMessage().getString().equals(net.minecraft.network.chat.Component
                    .translatable("gui.thaumaturge.seal.setting.blacklist").getString()));
    }

    private void setup(ServerPlayer player) {
        var level = world.apply(player);
        var pos = location.get();
        ThaumFixture.unlock(player);
        ThaumFixture.prepare(player, level, pos, Blocks.BARREL);
        var storage = (Container) level.getBlockEntity(pos);
        storage.setItem(0, new ItemStack(Items.DIAMOND, 6));
        storage.setItem(1, new ItemStack(Items.STONE, 3));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item.apply(SEAL)));
        player.getInventory().setItem(9, new ItemStack(Items.GOLD_INGOT, 3));
        player.inventoryMenu.broadcastFullState();
    }

    private void tab(String name, String panel) {
        steps.add(name, () -> {
            var panels = (List<?>) property(menu.get(), "panels");
            int index = -1;
            for (int i = 0; i < panels.size(); i++) if (((Enum<?>) panels.get(i)).name().equals(panel)) index = i;
            if (index < 0) throw new IllegalStateException("Missing " + panel + " among " + panels);
            double step = Math.max(12, Math.min(24, 60.0 / panels.size()));
            double angle = Math.toRadians(-180 + step * ((panels.size() - 1) * .5 - index));
            click.accept(88 + (int) (86 * Math.cos(angle)), 72 + (int) (86 * Math.sin(angle)));
        }, () -> ((Enum<?>) property(menu.get(), "panel")).name().equals(panel), () -> capture.accept(name), 9);
    }

    private void witness(String label, boolean copied) {
        steps.add(label, () -> submit.accept(player -> {
            var active = owner.apply(player);
            var sample = active.getSlot(0).getItem();
            if (priority(active) != 1 || (copied ? !sample.is(Items.GOLD_INGOT) : !sample.isEmpty())
                    || !active.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()
                    || player.getInventory().countItem(Items.GOLD_INGOT) != 3)
                throw new IllegalStateException("Seal state or sample changed: " + sample + ", priority " + priority(active));
        }), done, () -> {}, 6);
    }

    private static boolean stock(AbstractContainerMenu owner, Item item, int count) {
        return owner.slots.stream().anyMatch(s -> s.getItem().is(item) && s.getItem().getCount() == count);
    }

    private void order(ServerPlayer player) {
        var level = world.apply(player);
        boolean classic = CreativeInput.classic(version);
        try {
            var queue = Class.forName(ROOT + (classic ? "GolemDispatch" : "GolemHelper"))
                    .getMethod(classic ? "supplyQueue" : "getProvisionRequests", Level.class);
            var entries = (List<?>) queue.invoke(null, level);
            if (entries.size() != 1) throw new IllegalStateException("Expected one order, got " + entries);
            var order = entries.get(0);
            var stack = (ItemStack) property(order, classic ? "wanted" : "getStack");
            var storage = (Container) level.getBlockEntity(location.get());
            if (!stack.is(Items.DIAMOND) || stack.getCount() != 1
                    || property(order, classic ? "recipient" : "getEntity") != player
                    || storage.countItem(Items.DIAMOND) != 6 || storage.countItem(Items.STONE) != 3
                    || player.getInventory().countItem(Items.DIAMOND) != 0
                    || player.getInventory().countItem(Items.GOLD_INGOT) != 3
                    || !owner.apply(player).getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty())
                throw new IllegalStateException("Wrong order or items moved before delivery: " + stack);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing golem supply queue", e); }
    }

    private static int priority(AbstractContainerMenu menu) {
        return (int) property(menu, "priority");
    }

    private static Object property(Object target, String method) {
        try {
            return target.getClass().getMethod(method).invoke(target);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(method, e); }
    }

    private Object read(String key) {
        try {
            var screen = view.get();
            var field = screen.getClass().getDeclaredField(key);
            field.setAccessible(true);
            return field.get(screen);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(key, e); }
    }

    private EditBox search() { return (EditBox) read("searchField"); }

    private void query() {
        try {
            CreativeInput.replace(input.get(), search(), "diam", CreativeInput.classic(version));
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot search golem stock", e); }
    }

    private static void shift(boolean held) {
        try {
            HostedInput.hold(Minecraft.getInstance().options.keyShift, held);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot crouch", e); }
    }
}
