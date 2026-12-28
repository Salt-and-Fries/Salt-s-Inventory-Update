package org.siu.fixture;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The test data pack opts gold into Tiny Multiblock Lib's public preview tag. */
final class TinyPreview {
    private final Minecraft mc = Minecraft.getInstance();
    private BlockPos pos;
    private CompletableFuture<Void> task;

    void schedule(HostedSteps steps, Consumer<String> capture) {
        frame(steps, capture, "tiny-plain", Items.IRON_BLOCK, false);
        frame(steps, capture, "tiny-ghost", Items.GOLD_BLOCK, true);
        frame(steps, capture, "tiny-away", Items.IRON_BLOCK, false);
        frame(steps, capture, "tiny-return", Items.GOLD_BLOCK, true);
        steps.add("tiny-place", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                (net.minecraft.world.phys.BlockHitResult) mc.hitResult),
                () -> mc.level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK)
                        && mc.player.getMainHandItem().isEmpty(), () -> capture.accept("tiny-place"), 16);
        steps.add("tiny-confirm", () -> {
            var server = mc.getSingleplayerServer();
            task = CompletableFuture.runAsync(() -> {
                var p = server.getPlayerList().getPlayers().get(0);
                if (!p.level().getBlockState(pos).is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK)
                        || !p.getMainHandItem().isEmpty())
                    throw new IllegalStateException("Unexpected final server placement at " + pos);
            }, server);
        }, this::ready, () -> {}, 5);
    }

    private void frame(HostedSteps steps, Consumer<String> capture, String name, Item item, boolean tagged) {
        steps.add(name, () -> {
            var server = mc.getSingleplayerServer();
            if (pos == null) pos = mc.player.blockPosition().east(3);
            task = CompletableFuture.runAsync(() -> {
                var p = server.getPlayerList().getPlayers().get(0);
                if (!p.level().getBlockState(pos).isAir() || (name.equals("tiny-away")
                        && (!p.getMainHandItem().is(Items.GOLD_BLOCK) || p.getMainHandItem().getCount() != 1)))
                    throw new IllegalStateException("Preview modified the server at " + pos);
                HostedInput.holdForPlacement(p, pos, item);
            }, server);
        }, () -> ready() && HostedInput.aimedForPlacement(pos, item), () -> {
            var hand = mc.player.getMainHandItem();
            if (hand.getCount() != 1 || !mc.level.getBlockState(pos).isAir()
                    || optedIn(hand) != tagged)
                throw new IllegalStateException("Incorrect preview state at " + pos + " for " + hand);
            capture.accept(name);
        }, 16);
    }

    private static boolean optedIn(ItemStack stack) {
        try {
            var type = Class.forName("net.nikdo53.tinymultiblocklib.data.TMBLTags$ItemTags");
            // The publisher declares SHOW_PREVIEW as TagKey<Item> on both library branches.
            @SuppressWarnings("unchecked")
            var preview = (TagKey<Item>) type.getField("SHOW_PREVIEW").get(null);
            return stack.is(preview);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Tiny preview item tag", e);
        }
    }

    private boolean ready() {
        if (!task.isDone()) return false;
        task.join();
        return true;
    }
}
