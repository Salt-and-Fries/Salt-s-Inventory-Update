package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Inspect both types of Gate Pearl without bypassing the mod's wheel handlers. */
public final class GatePearls {
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;

    public GatePearls(String version) { this.version = version; }

    public List<CatalogProbe> items() {
        return List.of(new CatalogProbe("nights", "gateways", null, "gateways:gate_pearl", "overworldian nights", false),
                new CatalogProbe("blaze", "gateways", null, "gateways:gate_pearl", "endless blaze", false));
    }

    public void schedule(HostedSteps steps, Runnable open, BooleanSupplier ready, IntConsumer hover, Runnable close,
                         BooleanSupplier idle, Consumer<String> capture) {
        steps.add("pearl-open", open, ready, () -> {}, 8);
        inspect(steps, 0, "nights", "Overworldian Nights", ready, hover, capture);
        detail(steps, "penalties", InputConstants.KEY_LCONTROL, "Failure Penalties", ready, capture);
        detail(steps, "rules", InputConstants.KEY_LALT, "Rule Changes", ready, capture);
        inspect(steps, 1, "blaze", "Endless Blaze", ready, hover, capture);
        steps.add("pearl-closed", close, () -> idle.getAsBoolean() && mc.player.inventoryMenu.getCarried().isEmpty()
                && lines(0).contains("Overworldian Nights") && lines(1).contains("Endless Blaze"), () -> {}, 7);
    }

    private void inspect(HostedSteps steps, int slot, String name, String title, BooleanSupplier ready,
                         IntConsumer hover, Consumer<String> capture) {
        String base = "pearl-" + name;
        String step = slot == 0 ? "pearl-wave" : "pearl-modifier";
        String heading = slot == 0 ? "Wave " : "Endless Modifier ";
        String[] compact = new String[1];
        String[] first = new String[1];
        int[] selected = new int[1];
        steps.add(base, () -> hover.accept(slot), ready, () -> {
            compact[0] = lines(slot);
            if (!compact[0].contains(title)) throw new IllegalStateException("Wrong pearl " + compact[0]);
            capture.accept(base);
        }, 10);
        steps.add(step, () -> HostedInput.shift(true), ready, () -> {
            selected[0] = selectedSlot();
            first[0] = lines(slot);
            if (!first[0].contains(heading) || !first[0].contains("[scroll]"))
                throw new IllegalStateException("No expanded details " + first[0]);
            capture.accept(step);
        }, 10);
        steps.add(step + "-next", () -> HostedInput.wheel(mc, version), ready, () -> {
            var next = lines(slot);
            if (selectedSlot() != selected[0] || !next.contains(heading) || next.equals(first[0]))
                throw new IllegalStateException("Wheel did not advance " + next);
            capture.accept(step + "-next");
        }, 9);
        steps.add(step + "-restored", () -> HostedInput.shift(false),
                () -> ready.getAsBoolean() && compact[0].equals(lines(slot)), () -> {}, 6);
    }

    private void detail(HostedSteps steps, String name, int key, String caption,
                        BooleanSupplier ready, Consumer<String> capture) {
        String label = "pearl-" + name;
        steps.add(label, () -> hold(key, true), ready, () -> {
            if (!lines(0).contains(caption)) throw new IllegalStateException("Missing " + caption + " in " + lines(0));
            capture.accept(label);
        }, 8);
        steps.add(label + "-released", () -> hold(key, false),
                () -> ready.getAsBoolean() && !lines(0).contains(caption), () -> {}, 6);
    }

    private static void hold(int key, boolean down) {
        try { HostedInput.hold(key, down); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot change Gate Pearl modifier", e); }
    }

    private int selectedSlot() {
        try {
            var inv = mc.player.getInventory();
            return CreativeInput.classic(version) ? inv.getClass().getField("selected").getInt(inv)
                    : (int) inv.getClass().getMethod("getSelectedSlot").invoke(inv);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot inspect hotbar", e); }
    }

    private String lines(int slot) {
        var stack = mc.player.inventoryMenu.getSlot(36 + slot).getItem();
        return String.join(" ", Screen.getTooltipFromItem(mc, stack).stream().map(Component::getString).toList());
    }
}
