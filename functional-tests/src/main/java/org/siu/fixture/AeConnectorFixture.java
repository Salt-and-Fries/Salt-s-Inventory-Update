package org.siu.fixture;

import java.util.Collection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Pair two real ExtendedAE connectors and drive the preview from the acting screen. */
public final class AeConnectorFixture {
    public static final String OWNER = "ae2-wireless_connect";
    public enum View {
        LIVE("ae2-link-live"), ZOOM("ae2-link-zoom"), ROTATE("ae2-link-rotate"), MARK("ae2-link-mark");
        public final String label;
        View(String label) { this.label = label; }
    }

    private final String version;
    private final boolean fabric;
    private BlockPos source, peer;
    private long frequency;
    private float zoom, rotation;

    public AeConnectorFixture(String version, boolean fabric) {
        this.version = version;
        this.fabric = fabric;
    }

    public void connect(ServerLevel level, BlockPos origin) {
        source = origin.immutable();
        peer = source.east(4);
        if (!level.isEmptyBlock(peer) || !level.isEmptyBlock(peer.above()) || !level.isEmptyBlock(source.east()))
            throw new IllegalStateException("Wireless preview fixture is obstructed");
        level.setBlock(peer, level.getBlockState(source).getBlock().defaultBlockState(), 3);
        var server = level.getServer();
        for (var pos : new BlockPos[]{source.east(), peer.above()})
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(level).withSuppressedOutput(),
                    "setblock " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " ae2:creative_energy_cell");
        // The link tool generates one frequency and assigns it to both tiles.
        var first = level.getBlockEntity(source);
        frequency = (long) read(first, "getNewFreq");
        tune(first, frequency);
        tune(level.getBlockEntity(peer), frequency);
    }

    private void tune(Object tile, long value) {
        try {
            tile.getClass().getMethod(fabric ? "setFreq" : "setFrequency", long.class).invoke(tile, value);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot tune wireless connector", error);
        }
    }

    public boolean serverLinked(ServerLevel level, AbstractContainerMenu menu) {
        var first = level.getBlockEntity(source);
        var second = level.getBlockEntity(peer);
        return menu.getCarried().isEmpty() && frequency != 0
                && frequency == (long) read(first, "getFrequency") && frequency == (long) read(second, "getFrequency")
                && peer.equals(read(first, "getOtherSide")) && source.equals(read(second, "getOtherSide"))
                && working(menu);
    }

    public void removePeer(ServerLevel level) {
        level.removeBlock(peer, false);
        level.removeBlock(peer.above(), false);
        level.removeBlock(source.east(), false);
    }

    private boolean working(AbstractContainerMenu menu) {
        return ((Enum<?>) field(menu, "status")).name().equals("WORKING")
                && (long) field(menu, "otherSide") == peer.asLong();
    }

    public void act(View view, Screen surface, Screen content) {
        if (view == View.LIVE) return;
        var target = (AbstractWidget) field(content, view == View.MARK ? "highlight" : "remote");
        if (!target.visible || !target.active) throw new IllegalStateException("Disabled " + view.label);
        int x = target.getX() + target.getWidth() / 2, y = target.getY() + target.getHeight() / 2;
        switch (view) {
            case ZOOM -> {
                zoom = (float) field(target, "zoom");
                HostedInput.scroll(surface, version, x, y, 1.0);
            }
            case ROTATE -> {
                rotation = angle(target);
                drag(surface, x, y);
            }
            case MARK -> {
                if (marked()) throw new IllegalStateException("Stale remote connector highlight");
                HostedInput.click(surface, version, x, y);
            }
        }
    }

    private void drag(Screen surface, int x, int y) {
        try {
            HostedInput.transition(surface, version, x, y, 0, 0, true);
            try {
                if (version.equals("26.1.2")) {
                    var info = Class.forName("net.minecraft.client.input.MouseButtonInfo");
                    var button = info.getConstructor(int.class, int.class).newInstance(0, 0);
                    var event = Class.forName("net.minecraft.client.input.MouseButtonEvent");
                    var end = event.getConstructor(double.class, double.class, info).newInstance(x + 12D, (double) y, button);
                    Screen.class.getMethod("mouseDragged", event, double.class, double.class).invoke(surface, end, 12D, 0D);
                } else Screen.class.getMethod("mouseDragged", double.class, double.class, int.class, double.class, double.class)
                        .invoke(surface, x + 12D, (double) y, 0, 12D, 0D);
            } finally {
                HostedInput.transition(surface, version, x + 12D, y, 0, 0, false);
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot turn the wireless connector preview", error);
        }
    }

    public boolean shown(View view, Screen content, AbstractContainerMenu menu) {
        if (!working(menu) || !menu.getCarried().isEmpty()) return false;
        Object display = field(content, "remote");
        if (!(boolean) field(display, "ready") || !peer.equals(field(content, "lastPos"))) return false;
        return switch (view) {
            case LIVE -> ((AbstractWidget) field(content, "highlight")).visible;
            case ZOOM -> (float) field(display, "zoom") > zoom;
            case ROTATE -> angle(display) != rotation;
            case MARK -> marked();
        };
    }

    public boolean offline(Screen content, AbstractContainerMenu menu) {
        return !((Enum<?>) field(menu, "status")).name().equals("WORKING")
                && !(boolean) field(field(content, "remote"), "ready")
                && !((AbstractWidget) field(content, "highlight")).visible;
    }

    private boolean marked() {
        try {
            String owner = fabric ? "com.github.glodblock.extendedae.client.render"
                    : "com.glodblock.github.glodium.client.render.highlight";
            var handler = Class.forName(owner + ".HighlightHandler");
            var data = (Collection<?>) handler.getMethod("getBlockData").invoke(null);
            return data.stream().anyMatch(entry -> peer.equals(read(entry, "pos"))
                    && Minecraft.getInstance().level.dimension().equals(read(entry, "dim")));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect ExtendedAE highlights", error);
        }
    }

    private static float angle(Object display) {
        return (float) read(read(field(display, "scene"), "getCameraSettings"), "getRotationY");
    }

    private static Object read(Object host, String method) {
        try {
            return host.getClass().getMethod(method).invoke(host);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read " + method, error);
        }
    }

    private static Object field(Object host, String name) {
        try {
            var field = host.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(host);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing connector field " + name, error);
        }
    }
}
