package org.siu.fixture;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The non-editor FTB XMod provider must expose the skin, including after a server update. */
public final class JadeBarrier {
    public static final String ID = "ftbquests:barrier";
    private static final String QUEST = "dev.ftb.mods.ftbquests.quest.";
    private final boolean modern;
    private BlockPos target;

    public JadeBarrier(String version) {
        modern = version.equals("26.1.2");
    }

    public void place(ServerPlayer player, Item item) {
        target = player.blockPosition().above().south(2);
        if (!player.level().getBlockState(target).isAir()) throw new IllegalStateException("Occupied barrier target");
        player.level().setBlockAndUpdate(target, ((BlockItem) item).getBlock().defaultBlockState());
        try {
            var tile = player.level().getBlockEntity(target);
            var file = Class.forName(QUEST + "ServerQuestFile").getMethod("getInstance").invoke(null);
            if (file instanceof Optional<?> value) file = value.orElseThrow();
            var quest = file.getClass().getMethod("getQuest", long.class).invoke(file, FtbRecipe.EXPEDITION);
            if (quest == null) throw new IllegalStateException("Missing Expedition quest");
            tile.getClass().getMethod("setQuest", Class.forName(QUEST + "Quest")).invoke(tile, quest);
            skin(player, Blocks.GOLD_BLOCK);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot configure the test quest barrier", failure);
        }
    }

    public void update(ServerPlayer player) {
        skin(player, Blocks.EMERALD_BLOCK);
        // setSkin dirties the tile. The publisher's BlockConfigResponseMessage
        // separately sends the changed block entity to observers of this chunk.
        var state = player.level().getBlockState(target);
        player.level().sendBlockUpdated(target, state, state, 3);
    }

    private void skin(ServerPlayer player, Block skin) {
        try {
            var tile = player.level().getBlockEntity(target);
            tile.getClass().getMethod("setSkin", ItemStack.class).invoke(tile, new ItemStack(skin));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot change the quest barrier skin", failure);
        }
    }

    public void aim(Minecraft mc) {
        HostedInput.aim(mc, Vec3.atCenterOf(target));
    }

    public boolean visible(Minecraft mc, boolean updated) {
        var tile = mc.level.getBlockEntity(target);
        if (tile == null || !(mc.hitResult instanceof BlockHitResult hit) || !target.equals(hit.getBlockPos())
                || !JadeOverlay.shown()) return false;
        var expected = (updated ? Blocks.EMERALD_BLOCK : Blocks.GOLD_BLOCK).asItem();
        try {
            var skin = (ItemStack) tile.getClass().getMethod("getSkin").invoke(tile);
            if (!skin.is(expected)) return false;
            var type = Class.forName(QUEST + "TeamData");
            var team = type.getMethod("get", Player.class).invoke(null, mc.player);
            if ((boolean) type.getMethod(modern ? "isPlayerInEditMode" : "getCanEdit", Player.class).invoke(team, mc.player))
                throw new IllegalStateException("Editor cannot validate a disguised barrier");
            return JadeOverlay.icon(modern).is(expected);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the barrier's non-editor view", failure);
        }
    }

    public void remove(ServerPlayer player) {
        if (!player.level().setBlockAndUpdate(target, Blocks.AIR.defaultBlockState()))
            throw new IllegalStateException("Missing quest barrier");
    }

    public boolean gone(Minecraft mc) {
        return mc.level.getBlockState(target).isAir() && !JadeOverlay.shown();
    }
}
