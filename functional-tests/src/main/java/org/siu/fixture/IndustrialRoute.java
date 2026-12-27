package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Real machine inputs and pipe endpoints shared by original and desktop clients. */
public abstract class IndustrialRoute {
    private static final String MI = "modern_industrialization:";
    private static final String PIPE = "aztech.modern_industrialization.pipes.impl.PipeBlock";
    private final Minecraft game = Minecraft.getInstance();

    protected abstract void step(String key, Runnable start, BooleanSupplier ready, Runnable finish);
    protected abstract void server(Consumer<ServerPlayer> action);
    protected abstract boolean done();
    protected abstract AbstractContainerMenu active();
    protected abstract AbstractContainerMenu authoritative(ServerPlayer user);
    // Native menus include the player slots. Desktop clients open them separately.
    protected void playerInventory(String label) {}
    protected abstract void sample();
    protected abstract void click(int x, int y, boolean shift);
    protected abstract Object machineScreen();
    protected abstract void hover(int x, int y);
    // Native MI centers the reactor control at y=14, Overdrive its priority at y=5.
    protected void header(int y, boolean shift) { control(162, y, shift); }
    protected void control(int x, int y, boolean shift) { click(x, y, shift); }
    protected abstract void wheel(Slot slot, double delta);
    protected abstract void close();
    protected abstract void capture(String key);

    public void craft(String name, Supplier<BlockPos> position, Function<String, Item> items, String version) {
        boolean hammer = name.equals("mi-hammer");
        var input = items.apply(hammer ? MI + "iron_double_ingot" : "minecraft:iron_ore");
        var result = items.apply(hammer ? MI + "iron_plate" : "minecraft:iron_ingot");
        playerInventory(name);
        step(name + "-seed", () -> server(player -> {
            player.getInventory().setItem(9, new ItemStack(input));
            authoritative(player).broadcastFullState();
            player.inventoryMenu.broadcastFullState();
        }), () -> done() && game.player.getInventory().getItem(9).is(input), () -> {});
        step(name + "-pick", this::sample,
                () -> active().getCarried().is(input) && active().getCarried().getCount() == 1, () -> {});
        step(name + "-insert", () -> press(cell(active(), hammer, false), false),
                () -> active().getCarried().isEmpty() && cell(active(), hammer, false).getItem().is(input)
                        && (!hammer || plateIndex(active()) >= 0), () -> capture(name + "-loaded"));
        if (hammer) {
            step(name + "-select", () -> {
                int index = plateIndex(active());
                click(69 + 16 * (index % 4), 25 + 18 * (index / 4), false);
            }, () -> visible(active(), true, result), () -> capture(name + "-selected"));
        } else {
            // Supply only part of the cost. The server stops mid-recipe until a second delivery.
            step(name + "-part", () -> server(player -> {
                if (!cell(authoritative(player), false, false).getItem().is(input)
                        || cell(authoritative(player), false, true).hasItem())
                    throw new IllegalStateException("Wrong unpowered furnace state");
                charge(player.level(), position.get(), true);
            }), () -> done() && progress(active(), version), () -> capture(name + "-stalled"));
            step(name + "-finish", () -> server(player -> charge(player.level(), position.get(), false)),
                    () -> done() && visible(active(), false, result) && charged(active(), version),
                    () -> capture(name + "-smelted"));
        }
        step(name + "-output", () -> server(player -> {
            var menu = authoritative(player);
            if (!visible(menu, hammer, result) || cell(menu, hammer, false).hasItem() != hammer)
                throw new IllegalStateException("Incorrect result or input count before withdrawal");
        }), this::done, () -> {});
        step(name + "-withdraw", () -> press(cell(active(), hammer, true), true),
                () -> empty(active(), hammer) && game.player.getInventory().countItem(result) == 1, () -> {});
        step(name + "-paid", () -> server(player -> {
            if (!empty(authoritative(player), hammer) || player.getInventory().countItem(input) != 0
                    || player.getInventory().countItem(result) != 1)
                throw new IllegalStateException("Machine did not consume exactly one input for one result");
        }), this::done, () -> {});
        if (!hammer) FurnaceControls.visit(this, version.equals("1.20.1"));
    }

    void press(Slot slot, boolean shift) { click(slot.x + 8, slot.y + 8, shift); }

    public static Slot input(AbstractContainerMenu menu) { return cell(menu, false, false); }

    /** JEI changes the lock template. It must not put a real stack into either slot. */
    public static boolean locks(AbstractContainerMenu menu, Item input, Item output) {
        for (boolean result : new boolean[] {false, true}) {
            var conf = IndustrialStructure.read(cell(menu, false, result), "getConfStack");
            Item expected = result ? output : input;
            if ((long) IndustrialStructure.read(conf, "getAmount") != 0
                    || (boolean) IndustrialStructure.read(conf, "isPlayerLocked") != (expected != null)
                    || IndustrialStructure.read(conf, "getLockedInstance") != expected) return false;
        }
        return menu.getCarried().isEmpty();
    }

    static Slot cell(AbstractContainerMenu menu, boolean hammer, boolean output) {
        if (hammer) return menu.getSlot(output ? 38 : 36);
        var cells = menu.slots.stream().filter(s -> s.getClass().getName().endsWith("$ConfigurableItemSlot")).toList();
        if (cells.size() != 2) throw new IllegalStateException("Expected two MI machine item cells, got " + cells);
        return cells.get(output ? 1 : 0);
    }

    private static boolean visible(AbstractContainerMenu menu, boolean hammer, Item result) {
        var stack = cell(menu, hammer, true).getItem();
        return stack.is(result) && stack.getCount() == 1 && menu.getCarried().isEmpty();
    }

    private static boolean empty(AbstractContainerMenu menu, boolean hammer) {
        return !cell(menu, hammer, false).hasItem() && !cell(menu, hammer, true).hasItem() && menu.getCarried().isEmpty();
    }

    private static int plateIndex(AbstractContainerMenu menu) {
        try {
            var recipes = (List<?>) menu.getClass().getMethod("getAvailableRecipes").invoke(menu);
            for (int i = 0; i < recipes.size(); i++) {
                // Fabric 1.8.6 keeps the ID on MachineRecipe. NeoForge exposes a RecipeHolder.
                if (field(recipes.get(i), "id").toString().equals(MI + "materials/iron/forge_hammer/double_ingot_to_plate"))
                    return i;
            }
            if (!recipes.isEmpty()) throw new IllegalStateException("Missing hammer plate choice in " + recipes);
            return -1;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing hammer menu recipe list", error);
        }
    }

    private static void charge(Level level, BlockPos pos, boolean start) {
        charge(level, pos, pos, start);
    }

    static void charge(Level level, BlockPos pos, BlockPos processor, boolean start) {
        try {
            var machine = level.getBlockEntity(pos);
            var energy = machine.getClass().getMethod("getEnergyComponent").invoke(machine);
            long eu = (long) energy.getClass().getMethod("getEu").invoke(energy);
            if ((start || pos.equals(processor)) && eu != 0)
                throw new IllegalStateException("Expected depleted furnace, got " + eu + " EU");
            if (!start) {
                var controller = level.getBlockEntity(processor);
                var crafter = controller.getClass().getMethod("getCrafterComponent").invoke(controller);
                var progress = (float) crafter.getClass().getMethod("getProgress").invoke(crafter);
                if (!(progress > 0 && progress < 1)) throw new IllegalStateException("Unexpected progress " + progress);
            }
            supply(energy, start ? 128L : (long) energy.getClass().getMethod("getCapacity").invoke(energy) - eu);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing furnace components", e);
        }
    }

    static void supply(Object energy, long eu) throws ReflectiveOperationException {
        var action = Class.forName("aztech.modern_industrialization.util.Simulation");
        long inserted = (long) energy.getClass().getMethod("insertEu", long.class, action)
                .invoke(energy, eu, action.getField("ACT").get(null));
        if (inserted != eu) throw new IllegalStateException("Wrong MI energy delivery " + inserted);
    }

    private static boolean progress(AbstractContainerMenu menu, String version) {
        var gauge = component(menu, "ProgressBarClient");
        float progress = (float) field(gauge, version.equals("1.20.1") ? "progress" : "data");
        return progress > 0 && progress < 1 && !charged(menu, version) && empty(menu, false);
    }

    private static boolean charged(AbstractContainerMenu menu, String version) {
        var gauge = component(menu, "EnergyBarClient");
        return (long) field(version.equals("1.20.1") ? gauge : field(gauge, "data"), "eu") > 0;
    }

    static Object component(AbstractContainerMenu menu, String type) {
        for (var part : (Iterable<?>) field(menu, "components"))
            if (part.getClass().getSimpleName().equals(type)) return part;
        throw new IllegalStateException("Missing " + type);
    }

    static Object field(Object owner, String name) {
        for (Class<?> c = owner.getClass(); c != null; c = c.getSuperclass()) {
            try {
                var field = c.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(owner);
            } catch (NoSuchFieldException inherited) {
                // Progress and energy on 2.x share GuiComponentClient.data.
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Unreadable " + name, e);
            }
        }
        throw new IllegalStateException("Missing " + name + " in " + owner.getClass());
    }

    public void pipes(Supplier<BlockPos> position, Function<String, Item> items, Function<String, Block> blocks) {
        for (boolean fluid : new boolean[]{false, true}) {
            var name = fluid ? "mi-pipe-fluid" : "mi-pipe-item";
            var type = fluid ? "fluid_pipe" : "item_pipe";
            var token = fluid ? Items.WATER_BUCKET : Items.DIAMOND;
            int count = fluid ? 1 : 5;
            step(name + "-place", () -> server(player -> {
                var pos = position.get();
                var level = player.level();
                player.getInventory().clearContent();
                player.getInventory().setItem(9, new ItemStack(token, count));
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(pos.north(), (fluid ? blocks.apply(MI + "bronze_tank") : Blocks.CHEST)
                        .defaultBlockState());
                var pipe = new ItemStack(items.apply(MI + "blue_" + type), 2);
                player.setItemInHand(InteractionHand.MAIN_HAND, pipe);
                var hit = new BlockHitResult(Vec3.atCenterOf(pos.north()).add(0, 0, 0.5), Direction.SOUTH, pos.north(), false);
                if (!pipe.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)).consumesAction()
                        || !level.getBlockState(pos).getBlock().getClass().getName().equals(PIPE))
                    throw new IllegalStateException("Failed to place " + type);
                // MI places the central pipe on first use. Using the same pipe on the
                // adjacent inventory again adds its connector without consuming another.
                if (!pipe.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)).consumesAction()
                        || pipe.getCount() != 1)
                    throw new IllegalStateException("Failed to attach " + type + " to " + level.getBlockState(pos.north()));
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                player.inventoryMenu.broadcastFullState();
            }), () -> done() && game.player.getMainHandItem().isEmpty()
                    && game.player.getInventory().getItem(9).is(token)
                    && game.level.getBlockState(position.get()).getBlock().getClass().getName().equals(PIPE)
                    && connector(position.get()) != null, () -> {});
            for (boolean reopen : new boolean[]{false, true}) {
                String label = reopen ? name + "-reopen" : name;
                step(label, () -> game.gameMode.useItemOn(game.player, InteractionHand.MAIN_HAND, connector(position.get())),
                        () -> active() != null && (MI + type).equals(BuiltInRegistries.MENU.getKey(active().getType()).toString()),
                        () -> verify(active(), fluid, reopen, reopen));
                playerInventory(label);
                step(label + "-visible", () -> {}, () -> active() != null, () -> {
                    verify(active(), fluid, reopen, reopen);
                    capture(label);
                });
                if (!reopen) {
                    step(name + "-bidirectional", () -> click(158, 32, false),
                            () -> state(active(), fluid).connection == 1, () -> {});
                    if (!fluid) step(name + "-deny", () -> click(158, 54, false),
                            () -> !state(active(), false).whitelist, () -> {});
                    step(name + "-take", this::sample, () -> active().getCarried().is(token)
                            && active().getCarried().getCount() == count, () -> {});
                    step(name + "-copy", () -> click(fluid ? 80 : 24, fluid ? 28 : 26, false),
                            () -> state(active(), fluid).configured && active().getCarried().is(token)
                                    && active().getCarried().getCount() == count, () -> {});
                    step(name + "-return", this::sample,
                            () -> active().getCarried().isEmpty() && game.player.getInventory().getItem(9).getCount() == count,
                            () -> {});
                    // The fluid sample paints its white highlight on hover OR focus.
                    // Finish on another real control, then park over the neutral panel.
                    step(name + "-priority", () -> click(fluid ? 119 : 121, fluid ? 48 : 78, false),
                            () -> state(active(), fluid).priority == 10, () -> {});
                    step(name + "-settled", () -> hover(144, 23),
                            () -> state(active(), fluid).configured && active().getCarried().isEmpty(),
                            () -> capture(name + "-configured"));
                } else {
                    step(name + "-clear", () -> click(fluid ? 80 : 24, fluid ? 28 : 26, true),
                            () -> !state(active(), fluid).configured, () -> capture(name + "-cleared"));
                }
                step(label + "-server", () -> server(player -> {
                    verify(authoritative(player), fluid, true, !reopen);
                    if (player.getInventory().countItem(token) != count || !player.getInventory().getItem(9).is(token))
                        throw new IllegalStateException("Lost or duplicated pipe sample");
                }), this::done, () -> {});
                step(label + "-close", this::close, () -> active() == null && game.player.containerMenu
                        == game.player.inventoryMenu && game.player.inventoryMenu.getCarried().isEmpty(), () -> {});
            }
        }
    }

    private BlockHitResult connector(BlockPos pos) {
        try {
            var block = game.level.getBlockState(pos).getBlock().getClass();
            var hitPart = block.getMethod("getHitPart", Level.class, BlockPos.class, BlockHitResult.class);
            for (double z : new double[]{0.08, 0.14, 0.21, 0.27}) {
                var target = Vec3.atCenterOf(pos).add(0, 0, z - 0.5);
                var hit = game.level.clip(new ClipContext(game.player.getEyePosition(), target,
                        ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, game.player));
                if (hit.getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals(pos)) continue;
                var part = hitPart.invoke(null, game.level, pos, hit);
                if (part != null && part.getClass().getField("direction").get(part) == Direction.NORTH
                        && Boolean.TRUE.equals(field(part, "opensGui"))) return hit;
            }
            return null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing pipe outline", e);
        }
    }

    private record State(int connection, int priority, boolean whitelist, boolean configured) {}

    private static void verify(AbstractContainerMenu menu, boolean fluid, boolean edited, boolean configured) {
        var actual = state(menu, fluid);
        if (actual.connection != (edited ? 1 : 0) || actual.priority != (edited ? 10 : 0)
                || !fluid && actual.whitelist == edited || actual.configured != configured || !menu.getCarried().isEmpty())
            throw new IllegalStateException("Unexpected pipe settings " + actual);
    }

    private static State state(AbstractContainerMenu menu, boolean fluid) {
        try {
            var field = menu.getClass().getField(fluid ? "iface" : "pipeInterface");
            var api = field.getType();
            var side = field.get(menu);
            int connection = (int) api.getMethod("getConnectionType").invoke(side);
            int priority = (int) api.getMethod("getPriority", int.class).invoke(side, 0);
            if (fluid) {
                var getter = api.getMethod("getNetworkFluid");
                var type = getter.getReturnType();
                var ghost = getter.invoke(side);
                boolean water = type.getMethod("of", Fluid.class).invoke(null, Fluids.WATER).equals(ghost);
                if (!water && !(boolean) type.getMethod("isBlank").invoke(ghost))
                    throw new IllegalStateException("Unexpected network fluid " + ghost);
                return new State(connection, priority, false, water);
            }
            var stack = (ItemStack) api.getMethod("getStack", int.class).invoke(side, 0);
            if (!stack.isEmpty() && (!stack.is(Items.DIAMOND) || stack.getCount() != 1))
                throw new IllegalStateException("Unexpected filter item " + stack);
            return new State(connection, priority, (boolean) api.getMethod("isWhitelist").invoke(side), !stack.isEmpty());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing MI pipe state", e);
        }
    }
}
