package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;

/** Exercise server snapshots with stock added after the empty Flow Grid has already opened. */
public enum RefinedAnalytics {
    STORED("rs-flow-stored"), DETAILS("rs-flow-details"), BACK("rs-flow-back"),
    FORWARD("rs-flow-forward"), ESCAPE("rs-flow-escape");

    public final String label;

    RefinedAnalytics(String label) { this.label = label; }

    public static void stock(ServerPlayer player, ServerLevel level, BlockPos origin, boolean insert) {
        var grid = origin.south().west();
        if (!RefinedFixture.stored(level, grid, insert ? 0 : 32))
            throw new IllegalStateException("Flow Grid changed the monitored stock");
        RefinedBurst.transfer(player, level, grid, List.of(Items.STONE), 32L, insert);
        if (!RefinedFixture.stored(level, grid, insert ? 32 : 0))
            throw new IllegalStateException("Flow Grid storage did not update");
    }

    public int[] target(AbstractContainerScreen<?> screen) {
        if (this == DETAILS) {
            var button = ((List<?>) field(screen, "itemButtons")).get(0);
            return new int[]{(int) field(button, "x") + 12, (int) field(button, "y") + 12};
        }
        if (this == STORED) {
            var control = control(screen, "ResourceViewSideButtonWidget");
            return new int[]{control.getX() + control.getWidth() / 2, control.getY() + control.getHeight() / 2};
        }
        // Done belongs to the list only. Aim inside the graph for mouse Back/Forward.
        var done = (AbstractWidget) field(screen, "doneButton");
        return new int[]{done.getX() - 90, done.getY() - 100};
    }

    public void input(net.minecraft.client.gui.screens.Screen owner, String version, double x, double y) {
        if (this == ESCAPE)
            CreativeInput.tap(owner, com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
        else HostedInput.click(owner, version, x, y, this == BACK ? 3 : this == FORWARD ? 4 : 0);
    }

    public static AbstractWidget control(AbstractContainerScreen<?> screen, String type) {
        return screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(widget -> widget.getClass().getSimpleName().equals(type)).findFirst().orElseThrow();
    }

    public boolean ready(AbstractContainerScreen<?> screen) {
        boolean details = this == DETAILS || this == FORWARD;
        if ((boolean) field(screen, "showingDetails") != details
                || ((AbstractWidget) field(screen, "doneButton")).visible == details) return false;
        if (!details) {
            return ((Enum<?>) read(screen.getMenu(), "getResourceView")).name().equals("ALL_STORED")
                    && ((List<?>) field(screen, "itemButtons")).size() == 1;
        }
        var graph = field(screen, "graph");
        return !(boolean) read(graph, "isLoading") && Long.valueOf(32).equals(read(graph, "getTotalStored"))
                && read(read(graph, "getItemKey"), "item") == Items.STONE;
    }

    public static boolean energy(AbstractContainerScreen<?> screen, String mode, String version) {
        var button = control(screen, "RedstoneModeSideButtonWidget");
        return ((Enum<?>) read(field(button, "property"), "getValue")).name().equals(mode)
                && energyInfo(screen.getMenu(), mode, version);
    }

    public static boolean serverEnergy(ServerLevel level, BlockPos pos, AbstractContainerMenu menu,
                                       String mode, String version) {
        return ((Enum<?>) read(level.getBlockEntity(pos), "getRedstoneMode")).name().equals(mode)
                && energyInfo(menu, mode, version);
    }

    private static boolean energyInfo(AbstractContainerMenu menu, String mode, String version) {
        var info = read(menu, "getEnergyInfo");
        // Both releases bind the menu's capacity supplier to getStored() too.
        // Only 1.21.1 starts with a 1,000-unit buffer. This fixture has no energy disks.
        long expected = !mode.equals("HIGH") && version.equals("1.21.1") ? 1000L : 0L;
        return (long) field(info, "capacity") == expected && (long) field(info, "stored") == expected;
    }

    private static Object read(Object owner, String name) {
        try {
            return owner.getClass().getMethod(name).invoke(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing analytics state " + name, failure);
        }
    }

    private static Object field(Object owner, String name) {
        try {
            var field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing analytics field " + name, failure);
        }
    }
}
