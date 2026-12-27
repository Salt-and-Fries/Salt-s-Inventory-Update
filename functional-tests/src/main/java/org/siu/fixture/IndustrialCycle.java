package org.siu.fixture;

import static org.siu.fixture.TitaniumAction.fluid;
import static org.siu.fixture.TitaniumAction.inventory;
import static org.siu.fixture.TitaniumAction.is;
import static org.siu.fixture.TitaniumAction.provider;
import static org.siu.fixture.TitaniumAction.take;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import org.siu.fixture.TitaniumAction.Target;

/** Provide power and a target. The machines perform all processing on their normal server ticks. */
public final class IndustrialCycle {
    private static final String SOUL = "industrial-soul_laser_base";
    private static final String PROCESSOR = "industrial-latex_processing_unit";
    private static final String RUBBER = "industrialforegoing:dryrubber";
    private static final String LATEX = "industrialforegoing:latex_bucket";
    private static final String WATER = "minecraft:water_bucket";
    private static final String BUCKET = "minecraft:bucket";
    private static final String PROCESSING = "mifa:processing_addon_3";
    private static final List<Direction> SIDES = List.of(Direction.WEST, Direction.EAST, Direction.SOUTH, Direction.NORTH);

    private IndustrialCycle() {}

    public static boolean matches(String label) {
        return label.equals(SOUL) || label.equals(PROCESSOR);
    }

    public static void seed(String label, ServerPlayer player, Function<String, Item> items, String version) {
        var inventory = player.getInventory();
        if (label.equals(SOUL)) {
            inventory.setItem(9, new ItemStack(lens()));
        } else {
            for (int i = 0; i < 5; i++) inventory.setItem(9 + i, new ItemStack(items.apply(i < 3 ? LATEX : WATER)));
            if (!version.equals("26.1.2")) {
                var upgrade = new ItemStack(items.apply(PROCESSING));
                IndustrialFixture.processing(upgrade);
                inventory.setItem(14, upgrade);
            }
        }
        player.inventoryMenu.broadcastFullState();
    }

    public static List<TitaniumAction> actions(String label, String version) {
        return label.equals(SOUL) ? new Lasers().actions() : processor(!version.equals("26.1.2"));
    }

    private static List<TitaniumAction> processor(boolean mifa) {
        var actions = new ArrayList<TitaniumAction>();
        if (mifa) {
            actions.add(take("addon", 14, PROCESSING, 1));
            actions.add(new TitaniumAction("processing", Target.AUGMENT, 0, 0, false, true, (m,p,c) ->
                    c.isEmpty() && inventory(p, PROCESSING) == 0 && is(IndustrialFixture.augment(m, 0).getItem(), PROCESSING, 1)));
        }
        for (int i = 0; i < 5; i++) {
            int slot = i + 9;
            boolean latex = i < 3;
            int amount = 1000 * (latex ? 1 + i : i - 2);
            actions.add(take("pickup-" + i, slot, latex ? LATEX : WATER, 1));
            actions.add(new TitaniumAction("tank-" + i, Target.BUTTON, latex ? 37 : 56, 50, false, false,
                    new TitaniumAction.Fill(latex ? "latex" : "water", latex ? LATEX : WATER, slot, amount)));
            actions.add(new TitaniumAction("bucket-" + i, Target.PLAYER, slot, 0, false, false,
                    (m,p,c) -> c.isEmpty() && is(p.getInventory().getItem(slot), BUCKET, 1)));
        }
        actions.add(new TitaniumAction("filled", Target.WAIT, 0, 0, false, true, (m,p,c) -> c.isEmpty()
                && fluid(m, "latex") == 3000 && fluid(m, "water") == 2000 && inventory(p, BUCKET) == 5
                && output(m).isEmpty() && power(provider(m)) == 0));
        // One operation lasts 100 ticks at 20 FE per tick on all three releases.
        actions.add(TitaniumAction.server("charge", (p,m) -> charge(tile(m), 2000)));
        actions.add(new TitaniumAction("running", Target.WAIT, 0, 0, false, true, (m,p,c) ->
                progress(provider(m), "getProgressBar") >= 10 && power(provider(m)) > 0 && output(m).isEmpty()));
        int batch = mifa ? 4 : 1;
        actions.add(new TitaniumAction("processed", Target.WAIT, 0, 0, false, true, (m,p,c) ->
                is(output(m), RUBBER, batch) && inventory(p, RUBBER) == 0 && power(provider(m)) == 0
                        && fluid(m, "latex") == 3000 - batch * 750 && fluid(m, "water") == 2000 - batch * 500));
        actions.add(new TitaniumAction("withdraw", Target.BUTTON, 112, 30, false, false,
                (m,p,c) -> is(c, RUBBER, batch) && output(m).isEmpty()));
        actions.add(new TitaniumAction("collected", Target.PLAYER, 15, 0, false, true, (m,p,c) ->
                c.isEmpty() && output(m).isEmpty() && inventory(p, RUBBER) == batch && inventory(p, BUCKET) == 5
                        && (!mifa || is(IndustrialFixture.augment(m, 0).getItem(), PROCESSING, 1))));
        return actions;
    }

    private static ItemStack output(AbstractContainerMenu menu) {
        return cell(menu, 112, 30);
    }

    private static ItemStack cell(AbstractContainerMenu menu, int x, int y) {
        return menu.slots.stream().filter(s -> x >= s.x && x < s.x + 16 && y >= s.y && y < s.y + 16)
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing Titanium cell at " + x + "," + y)).getItem();
    }

    private static Item lens() {
        try {
            var lenses = Class.forName("com.buuz135.industrial.module.ModuleCore").getField("LASER_LENS");
            return (Item) ((Supplier<?>[]) lenses.get(null))[11].get();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot resolve blue laser lens", e);
        }
    }

    private static BlockEntity tile(AbstractContainerMenu menu) {
        try {
            return (BlockEntity) provider(menu);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Expected a Titanium tile", e);
        }
    }

    private static int progress(Object tile, String bar) {
        return (int) IndustrialFixture.read(IndustrialFixture.read(tile, bar), "getProgress");
    }

    private static int power(Object tile) {
        return (int) IndustrialFixture.read(IndustrialFixture.read(tile, "getEnergyStorage"), "getEnergyStored");
    }

    private static void charge(Object tile, int amount) {
        var energy = IndustrialFixture.read(tile, "getEnergyStorage");
        try {
            energy.getClass().getMethod("setEnergyStored", int.class).invoke(energy, amount);
            if (power(tile) != amount) throw new IllegalStateException("Could not supply " + amount + " FE");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot charge Industrial Foregoing machine", e);
        }
    }

    private static final class Lasers {
        private Mob target;
        private Difficulty difficulty;

        List<TitaniumAction> actions() {
            var lens = lens();
            String key = BuiltInRegistries.ITEM.getKey(lens).toString();
            return List.of(
                    take("blue", 9, key, 1),
                    new TitaniumAction("installed", Target.BUTTON, 58, 50, false, true, (m,p,c) ->
                            c.isEmpty() && is(cell(m, 58, 50), key, 1) && inventory(p, key) == 0 && souls(m) == 0),
                    TitaniumAction.server("power", this::start),
                    new TitaniumAction("drilling", Target.WAIT, 0, 0, false, true, (m,p,c) ->
                            souls(m) == 0 && progress(provider(m), "getBar") > 0 && is(cell(m, 58, 50), key, 1)),
                    new TitaniumAction("stored", Target.WAIT, 0, 0, false, true, (m,p,c) ->
                            souls(m) == 2 && is(cell(m, 58, 50), key, 1) && inventory(p, key) == 0),
                    TitaniumAction.server("stop", this::stop),
                    new TitaniumAction("remove", Target.BUTTON, 58, 50, false, false,
                            (m,p,c) -> is(c, key, 1) && cell(m, 58, 50).isEmpty()),
                    new TitaniumAction("returned", Target.PLAYER, 9, 0, false, true, (m,p,c) ->
                            c.isEmpty() && inventory(p, key) == 1 && cell(m, 58, 50).isEmpty() && souls(m) == 2));
        }

        private int souls(AbstractContainerMenu menu) throws ReflectiveOperationException {
            return (int) IndustrialFixture.read(provider(menu), "getSoulAmount");
        }

        private void start(ServerPlayer player, AbstractContainerMenu menu) {
            var level = player.level();
            var pos = tile(menu).getBlockPos();
            var server = level.getServer();
            difficulty = level.getDifficulty();
            if (difficulty == Difficulty.PEACEFUL) server.setDifficulty(Difficulty.EASY, true);
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                    "summon minecraft:warden " + (pos.getX() + 0.5) + " " + (pos.getY() + 1) + " " + (pos.getZ() + 0.5)
                            + " {NoAI:1b,Silent:1b}");
            var wardens = level.getEntitiesOfClass(Mob.class, new AABB(pos.above()),
                    mob -> "minecraft:warden".equals(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()))));
            if (wardens.size() != 1) throw new IllegalStateException("Expected a single Warden above the soul base");
            target = wardens.get(0);
            var blocks = BuiltInRegistries.BLOCK;
            var drill = blocks.stream().filter(block -> "industrialforegoing:laser_drill".equals(String.valueOf(blocks.getKey(block))))
                    .findFirst().orElseThrow();
            // Titanium owns the facing property, even where its allowed directions match vanilla.
            @SuppressWarnings("unchecked")
            var facing = (Property<Direction>) drill.getStateDefinition().getProperty("facing");
            // Four drills with five ordinary 1,000 FE operations each complete the 20-point bar once.
            for (var side : SIDES) {
                var at = pos.relative(side, 2);
                level.setBlock(at, drill.defaultBlockState().setValue(facing, side), 3);
                var source = level.getBlockEntity(at);
                if (IndustrialFixture.read(source, "getFacingDirection") != side)
                    throw new IllegalStateException("Drill facing away from target");
                charge(source, 5000);
            }
        }

        private void stop(ServerPlayer player, AbstractContainerMenu menu) {
            var level = player.level();
            var pos = tile(menu).getBlockPos();
            boolean paid = target.isAlive() && target.getHealth() == target.getMaxHealth() - 4;
            target.discard();
            if (difficulty == Difficulty.PEACEFUL) level.getServer().setDifficulty(difficulty, true);
            for (var side : SIDES) {
                var at = pos.relative(side, 2);
                var source = level.getBlockEntity(at);
                paid &= power(source) == 0 && pos.equals(IndustrialFixture.read(source, "getTarget"));
                level.removeBlock(at, false);
            }
            if (!paid) throw new IllegalStateException("Expected four paid drills and one four-health soul operation");
        }
    }
}
