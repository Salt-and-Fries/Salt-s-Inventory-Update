package org.siu.fixture;

import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Standalone editors. Interact with their actual block and wait for the publisher's edit packet. */
public enum SupplementaryEditor {
    SPEAKER("speaker_block", "SpeakerBlockScreen"),
    DOORMAT("doormat", "DoormatScreen"),
    BLACKBOARD("blackboard", "BlackBoardScreen"),
    WAY_SIGN("way_sign", "SignPostScreen");

    private static final String TEXT = "Rice";
    public final String label;
    private final String id, screen;

    SupplementaryEditor(String key, String screen) {
        this.label = "edit-" + key;
        this.id = "supplementaries:" + key;
        this.screen = "net.mehvahdjukaar.supplementaries.client.screens." + screen;
    }

    public String block(String version) {
        return this == WAY_SIGN && version.equals("1.20.1") ? "supplementaries:sign_post" : id;
    }

    public void place(ServerPlayer player, ServerLevel level, BlockPos pos, Block block) {
        player.setGameMode(GameType.SURVIVAL);
        player.getInventory().clearContent();
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        var state = block.defaultBlockState();
        if (this == WAY_SIGN) {
            state = Blocks.OAK_FENCE.defaultBlockState();
            String itemId = BuiltInRegistries.BLOCK.getKey(block) + "_oak";
            var item = BuiltInRegistries.ITEM.stream()
                    .filter(i -> itemId.equals(BuiltInRegistries.ITEM.getKey(i).toString())).findFirst().orElseThrow();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        } else if (this == BLACKBOARD) {
            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, towards(player, pos));
        }
        level.setBlockAndUpdate(pos, state);
        player.inventoryMenu.broadcastFullState();
    }

    public boolean ready(Minecraft mc, BlockPos pos, Block block) {
        if (this == WAY_SIGN) return mc.level.getBlockState(pos).is(Blocks.OAK_FENCE)
                && !mc.player.getMainHandItem().isEmpty();
        return mc.level.getBlockState(pos).is(block) && mc.player.getMainHandItem().isEmpty();
    }

    private static Direction towards(Player player, BlockPos pos) {
        double x = player.getX() - pos.getX() - 0.5;
        double z = player.getZ() - pos.getZ() - 0.5;
        if (Math.abs(x) > Math.abs(z)) return x > 0 ? Direction.EAST : Direction.WEST;
        return z > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    public void use(Minecraft mc, BlockPos pos) {
        // Hit the upper sign panel and the thin floor mat, not the center of their block space.
        var side = towards(mc.player, pos);
        var center = Vec3.atCenterOf(pos);
        var hit = switch (this) {
            case WAY_SIGN -> new BlockHitResult(center.add(side.getStepX() * .125, .25, side.getStepZ() * .125),
                    side, pos, false);
            case DOORMAT -> new BlockHitResult(center.add(0, -.4375, 0), Direction.UP, pos, false);
            default -> HostedInput.hit(mc, pos);
        };
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
    }

    public boolean open(Object current) {
        return current != null && current.getClass().getName().equals(screen);
    }

    public void edit(Screen current, String version, BiConsumer<Integer, Integer> click) {
        if (this != BLACKBOARD) {
            CreativeInput.type(current, TEXT, CreativeInput.classic(version));
            return;
        }
        var button = current.children().stream().filter(b ->
                b.getClass().getSimpleName().equals("DrawableBlackBoardButton")).findFirst().orElseThrow();
        try {
            var type = button.getClass();
            int half = type.getField("size").getInt(button) / 2;
            click.accept(type.getField("x").getInt(button) + half, type.getField("y").getInt(button) + half);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate a blackboard pixel", failure);
        }
    }

    public boolean saved(Level level, BlockPos pos) {
        var tile = level.getBlockEntity(pos);
        if (tile == null) return false;
        try {
            if (this == BLACKBOARD) return !(boolean) tile.getClass().getMethod("isEmpty").invoke(tile);
            Component message;
            if (this == SPEAKER) {
                message = (Component) tile.getClass().getMethod("getMessage", boolean.class).invoke(tile, false);
            } else {
                var holder = tile.getClass().getMethod("getTextHolder", int.class).invoke(tile, 0);
                message = (Component) holder.getClass().getMethod("getMessage", int.class, boolean.class).invoke(holder, 0, false);
            }
            return TEXT.equals(message.getString());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect " + label, failure);
        }
    }
}
