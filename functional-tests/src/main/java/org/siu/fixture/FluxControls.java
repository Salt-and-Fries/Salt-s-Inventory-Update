package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Name and network edits on the publisher's one live FluxMenu, with and without SIU. */
public abstract class FluxControls {
    private static final String DEVICE = "SIU Vault";
    private static final String NETWORK = "SIU Grid";
    private AbstractContainerMenu owner;
    private int network;

    protected abstract AbstractContainerScreen<?> screen();
    protected abstract void step(String name, Runnable input, BooleanSupplier ready, Runnable finish);
    protected abstract void click(int x, int y);
    protected abstract void takeFrame(String frame);
    protected abstract void verify(String name, Predicate<AbstractContainerMenu> valid);

    public final void visit(String label, String version) {
        if (label.equals("fn-gargantuan_flux_storage")) {
            frame("fn-edited", () -> {
                owner = screen().getMenu();
                edit("mCustomName", DEVICE, version);
                edit("mPriority", "7", version);
                edit("mLimit", "640", version);
            }, () -> device(owner));
            verify("fn-edited-server", FluxControls::device);
            step("fn-edit-leave", () -> click(38, -8), () -> on("GuiTabSelection"), () -> {});
            frame("fn-edited-reopen", () -> click(20, -8), () -> on("GuiFluxDeviceHome")
                    && DEVICE.equals(box("mCustomName").getValue()) && "7".equals(box("mPriority").getValue())
                    && "640".equals(box("mLimit").getValue()));
        } else if (label.equals("fn-flux_controller")) {
            step("fn-create-open", () -> {
                owner = screen().getMenu();
                click(156, -8);
            }, () -> on("GuiTabCreate"), () -> {});
            frame("fn-network-private", () -> edit("mNetworkName", NETWORK, version),
                    () -> NETWORK.equals(box("mNetworkName").getValue()));
            frame("fn-network-select", () -> click(88, 156), () -> {
                if (!on("GuiTabSelection")) return false;
                var networks = (List<?>) field(screen(), "mElements");
                if (networks.size() != 1 || !NETWORK.equals(read(networks.get(0), "getNetworkName"))) return false;
                network = (int) read(networks.get(0), "getNetworkID");
                return true;
            });
            frame("fn-network-home", () -> click(45, 42), () -> on("GuiFluxDeviceHome") && joined(owner));
            verify("fn-network-server", this::active);
            var tabs = List.of("Wireless", "Connections", "Statistics", "Members", "Settings", "Home");
            for (int i = 0; i < tabs.size(); i++) {
                String tab = tabs.get(i);
                int x = tab.equals("Home") ? 20 : 56 + 18 * i;
                frame("fn-joined-" + tab.toLowerCase(java.util.Locale.ROOT), () -> click(x, -8),
                        () -> on(tab.equals("Home") ? "GuiFluxDeviceHome" : "GuiTab" + tab) && joined(owner));
            }
            verify("fn-joined-server", this::active);
        }
    }

    private boolean on(String type) {
        var current = screen();
        return current != null && current.getClass().getSimpleName().equals(type) && current.getMenu() == owner;
    }

    private void frame(String name, Runnable input, BooleanSupplier ready) {
        step(name, input, ready, () -> {
            if (screen().getMenu() != owner) throw new IllegalStateException("Replaced Flux menu at " + name);
            takeFrame(name);
        });
    }

    private EditBox box(String name) {
        return (EditBox) field(screen(), name);
    }

    private void edit(String name, String value, String version) {
        var input = box(name);
        HostedInput.click(screen(), version, input.getX() + 5, input.getY() + 5);
        try {
            CreativeInput.replace(screen(), input, value, CreativeInput.classic(version));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot edit Flux field " + name, e);
        }
    }

    private static boolean device(AbstractContainerMenu menu) {
        var provider = field(menu, "mProvider");
        return DEVICE.equals(read(provider, "getCustomName"))
                && (int) read(provider, "getRawPriority") == 7 && (long) read(provider, "getRawLimit") == 640;
    }

    private boolean joined(AbstractContainerMenu menu) {
        return (int) read(field(menu, "mProvider"), "getNetworkID") == network;
    }

    private boolean active(AbstractContainerMenu menu) {
        return joined(menu) && NETWORK.equals(read(read(field(menu, "mProvider"), "getNetwork"), "getNetworkName"));
    }

    private static Object field(Object target, String name) {
        try {
            return target.getClass().getField(name).get(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Flux field " + name, e);
        }
    }

    private static Object read(Object target, String name) {
        try {
            return target.getClass().getMethod(name).invoke(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Flux property " + name, e);
        }
    }
}
