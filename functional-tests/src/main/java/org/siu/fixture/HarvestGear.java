package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Generator speed is an item detail. The tap publishes its modifier through a block provider. */
public final class HarvestGear implements BlockCatalog {
    private final Minecraft mc = Minecraft.getInstance();
    private final List<CatalogProbe> samples = new ArrayList<>();
    private final List<ItemStack> stacks = new ArrayList<>();
    private final boolean tap;
    private BlockPos support, target;
    private String speed;

    public HarvestGear(String version) {
        tap = !version.equals("26.1.2");
        if (tap) samples.add(new CatalogProbe("harvest-tap", "treetap", "minecraft:tools_and_utilities",
                "treetap:tap", "tap", false));
        if (!version.equals("1.20.1")) {
            for (String tier : List.of("stone", "diamond")) {
                samples.add(new CatalogProbe("harvest-" + tier, "cobblegengalore", "minecraft:functional_blocks",
                        "cobblegengalore:block_gen_" + tier, tier + " block generator", false));
            }
        }
    }

    public List<CatalogProbe> items() { return samples; }

    public void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Runnable open, BooleanSupplier ready, IntConsumer hover, Runnable close, BooleanSupplier idle,
                         Consumer<String> capture) {
        steps.add("harvest-open", open, ready, () -> {}, 8);
        for (int i = 0; i < samples.size(); i++) {
            int index = i;
            String label = samples.get(i).label + "-inspect";
            steps.add(label, () -> hover.accept(index), ready, () -> {
                var stack = mc.player.inventoryMenu.getSlot(36 + index).getItem();
                if (!samples.get(index).matches(stack) || stack.getCount() != 1)
                    throw new IllegalStateException("Unexpected item at " + label);
                stacks.add(stack.copy());
                if (samples.get(index).mod.equals("cobblegengalore")) {
                    var lines = Screen.getTooltipFromItem(mc, stack).stream().map(Component::getString).toList();
                    String line = lines.stream().filter(text -> text.startsWith("Speed modifier: ")).findFirst()
                            .orElseThrow(() -> new IllegalStateException("Missing generator speed " + lines));
                    if (line.equals(speed)) throw new IllegalStateException("Both tiers show " + speed);
                    speed = line;
                }
                capture.accept(label);
            }, 10);
        }
        steps.add("harvest-stowed", close, idle, () -> {}, 8);
        if (tap) {
            steps.add("harvest-support", () -> server.accept(p -> {
                support = p.blockPosition().above().south(3);
                target = support.north();
                if (!p.level().getBlockState(support).isAir() || !p.level().getBlockState(target).isAir()
                        || !ItemStack.matches(p.getMainHandItem(), stacks.get(0)))
                    throw new IllegalStateException("Unexpected tap site or held stack");
                p.level().setBlockAndUpdate(support, Blocks.CRYING_OBSIDIAN.defaultBlockState());
            }), () -> done.getAsBoolean() && mc.level.getBlockState(support).is(Blocks.CRYING_OBSIDIAN), () -> {}, 9);
            steps.add("harvest-aim", () -> HostedInput.aim(mc, Vec3.atCenterOf(support)),
                    () -> aimed(support), () -> {}, 8);
            steps.add("harvest-place", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    (BlockHitResult) mc.hitResult), () -> mc.player.getMainHandItem().isEmpty()
                    && "treetap:tap".equals(BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(target).getBlock()).toString()),
                    () -> {}, 10);
            steps.add("harvest-overlay", () -> HostedInput.aim(mc, HostedInput.outlineHit(mc, target).getLocation()),
                    () -> aimed(target) && JadeOverlay.shown(), () -> capture.accept("harvest-overlay"), 24);
        }
        steps.add("harvest-server", () -> server.accept(player -> {
            var menu = player.inventoryMenu;
            if (menu != player.containerMenu || !menu.getCarried().isEmpty())
                throw new IllegalStateException("Harvest menu still active");
            for (int i = 0; i < stacks.size(); i++) {
                var expected = i == 0 && tap ? ItemStack.EMPTY : stacks.get(i);
                if (!ItemStack.matches(expected, menu.getSlot(36 + i).getItem()))
                    throw new IllegalStateException("Server mismatch at harvest slot " + i);
            }
            if (tap) {
                if (!"treetap:tap".equals(BuiltInRegistries.BLOCK.getKey(player.level().getBlockState(target).getBlock()).toString())
                        || player.level().getBlockEntity(target) == null) throw new IllegalStateException("Missing tap");
                player.level().setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());
                player.level().setBlockAndUpdate(support, Blocks.AIR.defaultBlockState());
            }
        }), () -> done.getAsBoolean() && (!tap || mc.level.getBlockState(target).isAir()), () -> {}, 6);
    }

    private boolean aimed(BlockPos pos) {
        return mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos);
    }
}
