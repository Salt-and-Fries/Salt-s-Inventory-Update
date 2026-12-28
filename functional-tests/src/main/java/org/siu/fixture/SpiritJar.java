package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The Spirit Jar's working surface is Jade over the block. No container or fake recipe screen is involved. */
public final class SpiritJar implements BlockCatalog {
    private static final String BLOCK = "occultedjars:spirit_jar";
    private static final String GEM = "occultism:soul_gem";
    private static final String JOB = "occultism:smelt_tier1";
    private final Minecraft mc = Minecraft.getInstance();
    private BlockPos support, target;
    private ItemStack filled, empty;
    private long readyAt;

    public List<CatalogProbe> items() {
        return List.of(new CatalogProbe("jar-block", "occultedjars", "minecraft:functional_blocks",
                BLOCK, "spirit jar", false));
    }

    public void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Runnable open, BooleanSupplier ready, IntConsumer hover, Runnable close, BooleanSupplier idle,
                         Consumer<String> capture) {
        inspect(steps, "item", open, ready, hover, close, idle, capture);
        steps.add("jar-site", () -> server.accept(player -> {
            support = player.blockPosition().above().south(3);
            target = support.north();
            if (!player.level().getBlockState(support).isAir() || !player.level().getBlockState(target).isAir()
                    || !held(player, BLOCK) || player.inventoryMenu.getSlot(37).hasItem())
                throw new IllegalStateException("Unexpected Spirit Jar setup");
            player.level().setBlockAndUpdate(support, Blocks.STONE.defaultBlockState());
        }), () -> done.getAsBoolean() && mc.level.getBlockState(support).is(Blocks.STONE), () -> {}, 8);
        steps.add("jar-aim", () -> HostedInput.aim(mc, Vec3.atCenterOf(support)), () -> aimed(support), () -> {}, 8);
        steps.add("jar-place", () -> use(support), () -> mc.player.getMainHandItem().isEmpty()
                && mc.level.getBlockEntity(target) != null, () -> {}, 8);
        steps.add("jar-empty", this::aim, () -> overlay(false), () -> capture.accept("jar-empty"), 20);
        steps.add("jar-provision", () -> server.accept(player -> {
            if (!player.getMainHandItem().isEmpty() || spirit(player))
                throw new IllegalStateException("Expected a placed empty jar");
            // A filled reusable gem is the fixture input. The job and entity match the Foliot Smelter ritual.
            var host = player.level().getServer();
            host.getCommands().performPrefixedCommand(host.createCommandSourceStack().withSuppressedOutput(),
                    "item replace entity @p weapon.mainhand with " + GEM
                    + "[minecraft:entity_data={id:'occultism:foliot',spiritJob:{factoryId:'" + JOB + "'}}]");
            if (!held(player, GEM)) throw new IllegalStateException("Could not supply a Foliot Soul Gem");
            filled = player.getMainHandItem().copy();
        }), () -> done.getAsBoolean() && ItemStack.matches(filled, mc.player.getMainHandItem()), () -> {}, 8);
        inspect(steps, "gem", open, ready, hover, close, idle, capture);
        steps.add("jar-reaim", this::aim, () -> overlay(false), () -> {}, 8);
        steps.add("jar-loaded", () -> use(target), () -> overlay(true) && held(mc.player, GEM)
                && !ItemStack.matches(filled, mc.player.getMainHandItem()), () -> {
            empty = mc.player.getMainHandItem().copy();
            capture.accept("jar-loaded");
        }, 25);
        steps.add("jar-sand", () -> server.accept(player -> {
            if (!spirit(player) || !ItemStack.matches(empty, player.getMainHandItem())
                    || player.inventoryMenu.getSlot(37).hasItem())
                throw new IllegalStateException("Spirit and empty gem disagree");
            player.inventoryMenu.getSlot(37).set(player.getMainHandItem());
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SAND));
            player.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(Items.SAND), () -> {}, 7);
        steps.add("jar-start", () -> use(target), () -> overlay(true) && mc.player.getMainHandItem().isEmpty(), () -> {}, 8);
        steps.add("jar-running", () -> server.accept(player -> {
            readyAt = (long) WorkshopFixture.read(player.level().getBlockEntity(target), "readyAt");
            if (readyAt <= player.level().getGameTime() || !player.getMainHandItem().isEmpty())
                throw new IllegalStateException("No active smelting operation");
        }), () -> done.getAsBoolean() && overlay(true), () -> capture.accept("jar-running"), 14);
        steps.add("jar-smelt", () -> {}, () -> mc.level.getGameTime() > readyAt, () -> {}, 10);
        steps.add("jar-output", () -> use(target), () -> held(mc.player, "minecraft:glass") && overlay(true), () -> {}, 9);
        inspect(steps, "collected", open, ready, hover, close, idle, capture);
        steps.add("jar-recover", () -> server.accept(player -> {
            var menu = player.inventoryMenu;
            if (!held(player, "minecraft:glass") || !ItemStack.matches(menu.getSlot(37).getItem(), empty))
                throw new IllegalStateException("Expected one glass and the same reusable gem");
            menu.getSlot(37).set(player.getMainHandItem());
            player.setItemInHand(InteractionHand.MAIN_HAND, empty.copy());
            menu.broadcastFullState();
        }), () -> done.getAsBoolean() && ItemStack.matches(empty, mc.player.getMainHandItem()), () -> {}, 7);
        steps.add("jar-final-aim", this::aim, () -> overlay(true), () -> {}, 7);
        steps.add("jar-restored", () -> use(target), () -> overlay(false)
                && ItemStack.matches(filled, mc.player.getMainHandItem()), () -> capture.accept("jar-restored"), 23);
        steps.add("jar-server", () -> server.accept(player -> {
            var glass = player.inventoryMenu.getSlot(37).getItem();
            if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()
                    || !ItemStack.matches(player.getMainHandItem(), filled) || spirit(player)
                    || !glass.is(Items.GLASS) || glass.getCount() != 1)
                throw new IllegalStateException("Jar retrieval did not conserve the output and filled gem");
            player.level().setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());
            player.level().setBlockAndUpdate(support, Blocks.AIR.defaultBlockState());
        }), () -> done.getAsBoolean() && mc.level.getBlockState(target).isAir() && idle.getAsBoolean(), () -> {}, 6);
    }

    private void inspect(HostedSteps steps, String phase, Runnable open, BooleanSupplier ready, IntConsumer hover,
                         Runnable close, BooleanSupplier idle, Consumer<String> capture) {
        String label = "jar-" + phase;
        steps.add(label + "-open", open, ready, () -> {}, 8);
        steps.add(label, () -> hover.accept(0), ready, () -> capture.accept(label), 10);
        steps.add(label + "-close", close, idle, () -> {}, 6);
    }

    private static boolean held(Player player, String id) {
        var stack = player.getMainHandItem();
        return stack.getCount() == 1 && id.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    private boolean spirit(Player player) {
        var entity = player.level().getBlockEntity(target);
        if (entity == null || !(boolean) WorkshopFixture.read(entity, "hasSpirit")) return false;
        if (!JOB.equals(WorkshopFixture.read(entity, "jobId"))) throw new IllegalStateException("Unexpected jar job");
        return true;
    }

    private boolean overlay(boolean loaded) {
        return aimed(target) && JadeOverlay.shown() && mc.level.getBlockEntity(target) != null
                && spirit(mc.player) == loaded;
    }

    private void aim() { HostedInput.aim(mc, HostedInput.outlineHit(mc, target).getLocation()); }

    private boolean aimed(BlockPos pos) {
        return mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos);
    }

    private void use(BlockPos pos) {
        if (!aimed(pos)) throw new IllegalStateException("Lost Spirit Jar target");
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, (BlockHitResult) mc.hitResult);
    }
}
