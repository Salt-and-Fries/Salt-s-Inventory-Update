package org.siu.fixture;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Compare the publisher's creative-copy hook in the original menu and the SIU session. */
public final class DrawLayers {
    private final String version;
    private final boolean fabric;
    private final Class<?> geoItem;
    private Screen parent;
    private Screen editor;
    private long sourceId;

    public DrawLayers(String version, boolean fabric) {
        this.version = version;
        this.fabric = fabric;
        try {
            geoItem = Class.forName((version.startsWith("26.") ? "com" : "software.bernie")
                    + ".geckolib.animatable.GeoItem");
        } catch (ClassNotFoundException failure) {
            throw new IllegalStateException("No GeckoLib animation API", failure);
        }
    }

    public void options(HostedSteps steps, Supplier<?> current, Consumer<Screen> show, Consumer<String> capture) {
        steps.add("layers-parent", () -> {
            parent = new PauseScreen(true);
            show.accept(parent);
        }, () -> current.get() == parent, () -> {}, 6);
        steps.add("layers-animations", () -> {
            editor = BuildingSettings.factory(version, fabric, "notenoughanimations", parent);
            show.accept(editor);
        }, () -> current.get() == editor && editor != parent && !editor.children().isEmpty(),
                () -> capture.accept("layers-animations"), 12);
        steps.add("layers-return", () -> editor.onClose(), () -> current.get() == parent, () -> {}, 6);
        steps.add("layers-resume", () -> parent.onClose(), () -> current.get() == null, () -> {}, 6);
    }

    public void seed(ServerPlayer player, ServerLevel level, BlockPos origin) {
        player.setGameMode(GameType.CREATIVE);
        level.setBlock(origin, Blocks.BARREL.defaultBlockState(), 3);
        var sample = new ItemStack(Items.DIAMOND, 7);
        try {
            sourceId = (long) geoItem.getMethod("getOrAssignId", ItemStack.class, ServerLevel.class)
                    .invoke(null, sample, level);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot assign animation ID", failure);
        }
        if (sourceId == id(new ItemStack(Items.DIAMOND))) throw new IllegalStateException("Animation ID was not assigned");
        ((Container) level.getBlockEntity(origin)).setItem(0, sample);
    }

    public static void open(Minecraft mc, BlockPos origin) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, origin));
    }

    private long id(ItemStack item) {
        try {
            return (long) geoItem.getMethod("getId", ItemStack.class).invoke(null, item);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read animation ID", failure);
        }
    }

    public boolean original(ItemStack item) {
        return item.is(Items.DIAMOND) && item.getCount() == 7 && id(item) == sourceId;
    }

    public void check(ItemStack source, ItemStack copy) {
        if (!original(source)) throw new IllegalStateException("Lost source count or animation ID");
        // GeckoLib 4.8.6 on Forge ships an empty menu mixin. Fabric and later releases strip the ID.
        long expected = !fabric && version.equals("1.20.1") ? sourceId : id(new ItemStack(Items.DIAMOND));
        if (!copy.is(Items.DIAMOND) || copy.getCount() != 64 || id(copy) != expected)
            throw new IllegalStateException("Creative copy " + copy + " ID " + id(copy) + " expected " + expected);
    }

    public void finish(ServerPlayer player, ServerLevel level, BlockPos origin) {
        var barrel = (Container) level.getBlockEntity(origin);
        check(barrel.getItem(0), barrel.getItem(1));
        player.setGameMode(GameType.SURVIVAL);
    }
}
