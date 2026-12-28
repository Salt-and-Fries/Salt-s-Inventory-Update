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

    /** TRansition listens to vanilla recipe book queries. Register a local observation only. */
    public void book(HostedSteps steps, Supplier<Screen> current, Supplier<Object> book, Runnable toggle,
                     Consumer<String> capture) {
        String query = "siucheck";
        int[] hits = new int[1];
        steps.add("layers-book", () -> {
            try {
                var type = Class.forName("dev.tr7zw.transition.manager.CodeManager");
                var manager = type.getMethod("getInstance").invoke(null);
                type.getMethod("registerCode", String.class, Runnable.class).invoke(manager, query,
                        (Runnable) () -> hits[0]++);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("No TRansition search handler", failure);
            }
            toggle.run();
        }, () -> book.get() != null && HostRecipeBook.open(book.get()), () -> {}, 6);
        steps.add("layers-focus", () -> CreativeInput.clickSearch(current.get(), version,
                        HostRecipeBook.search(book.get()), false),
                () -> HostRecipeBook.search(book.get()).isFocused(), () -> {}, 4);
        steps.add("layers-search", () -> CreativeInput.type(current.get(), query, CreativeInput.classic(version)),
                () -> HostRecipeBook.search(book.get()).getValue().equals(query) && hits[0] == 1,
                () -> capture.accept("layers-search"), 7);
        steps.add("layers-hide", toggle, () -> book.get() == null || !HostRecipeBook.open(book.get()), () -> {
            if (hits[0] != 1) throw new IllegalStateException("Repeated recipe search callback");
        }, 6);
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
        if (!Long.valueOf(sourceId).equals(id(sample))) throw new IllegalStateException("Animation ID was not assigned");
        ((Container) level.getBlockEntity(origin)).setItem(0, sample);
    }

    public static void open(Minecraft mc, BlockPos origin) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, origin));
    }

    // GeoItem.getId can return the stack's identity hash when the component is absent.
    private Long id(ItemStack item) {
        try {
            if (version.equals("1.20.1")) {
                long legacy = (long) geoItem.getMethod("getId", ItemStack.class).invoke(null, item);
                return legacy == Long.MAX_VALUE ? null : legacy;
            }
            String constants = geoItem.getPackageName().replace(".animatable", ".GeckoLibConstants");
            var component = (Supplier<?>) Class.forName(constants).getField("STACK_ANIMATABLE_ID_COMPONENT").get(null);
            var type = Class.forName("net.minecraft.core.component.DataComponentType");
            return (Long) ItemStack.class.getMethod("get", type).invoke(item, component.get());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read animation ID", failure);
        }
    }

    public boolean original(ItemStack item) {
        return item.is(Items.DIAMOND) && item.getCount() == 7 && Long.valueOf(sourceId).equals(id(item));
    }

    public void check(ItemStack source, ItemStack copy) {
        if (!original(source)) throw new IllegalStateException("Lost source count or animation ID");
        // GeckoLib 4.8.6 on Forge ships an empty menu mixin. Fabric and later releases strip the ID.
        Long expected = !fabric && version.equals("1.20.1") ? sourceId : null;
        if (!copy.is(Items.DIAMOND) || copy.getCount() != 64 || !java.util.Objects.equals(id(copy), expected))
            throw new IllegalStateException("Creative copy " + copy + " ID " + id(copy) + " expected " + expected);
    }

    public void finish(ServerPlayer player, ServerLevel level, BlockPos origin) {
        var barrel = (Container) level.getBlockEntity(origin);
        check(barrel.getItem(0), barrel.getItem(1));
        player.setGameMode(GameType.SURVIVAL);
    }
}
