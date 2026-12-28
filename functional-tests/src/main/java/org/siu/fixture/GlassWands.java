package org.siu.fixture;

import static org.siu.fixture.ConfiguredMenu.field;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Use the registered keys, including the two ATM11 wands sharing V. No direct writes to wand data. */
public record GlassWands(String version, Supplier<?> active, HostedSteps steps,
                         Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done, Consumer<String> capture) {
    private static final String CRYSTAL = "crystalix:crystalix_wand", GLOW = "luminax:luminax_wand";

    public void schedule() {
        var mc = Minecraft.getInstance();
        if (version.equals("1.20.1")) {
            for (String property : List.of("shadeless", "reinforced", "light", "ghost"))
                toggle("wand-" + property, "key.crystalix.cycle_" + property);
            steps.add("wand-creative", () -> server.accept(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE)),
                    () -> done.getAsBoolean() && mc.player.isCreative(), () -> {}, 8);
            toggle("wand-creative-light", "key.crystalix.cycle_light");
            steps.add("wand-survival", () -> server.accept(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)),
                    () -> done.getAsBoolean() && !mc.player.isCreative(), () -> {}, 8);
        } else {
            color(false);
            if (modern()) {
                steps.add("glow-select", () -> KeyBindings.press(mc.options.keyHotbarSlots[1]),
                        () -> held(GLOW) && active.get() == null, () -> {}, 8);
                toggle("glow-switch", "key.luminax.toggle_glowing");
                color(true);
            }
        }
        steps.add("wand-clean", () -> {
            var crystal = mc.player.inventoryMenu.getSlot(36).getItem().copy();
            var glow = mc.player.inventoryMenu.getSlot(37).getItem().copy();
            server.accept(p -> {
                var inv = p.inventoryMenu;
                if (p.containerMenu != inv || !inv.getCarried().isEmpty()
                        || !CRYSTAL.equals(id(crystal)) || !ItemStack.matches(crystal, inv.getSlot(36).getItem())
                        || modern() && (!GLOW.equals(id(glow)) || !ItemStack.matches(glow, inv.getSlot(37).getItem())))
                    throw new IllegalStateException("Server did not retain the edited wands");
            });
        }, () -> done.getAsBoolean() && active.get() == null, () -> {}, 6);
    }

    private void toggle(String name, String key) {
        var before = new ItemStack[1];
        steps.add(name, () -> {
            before[0] = wand().copy();
            KeyBindings.press(mapping(key));
        }, () -> active.get() == null && !ItemStack.matches(before[0], wand())
                && id(wand()).equals(id(before[0])), () -> capture.accept(name), 12);
        verify(name);
    }

    private void verify(String name) {
        steps.add(name + "-server", () -> {
            var edited = wand().copy();
            server.accept(p -> {
                if (p.containerMenu != p.inventoryMenu || !ItemStack.matches(edited, p.getMainHandItem()))
                    throw new IllegalStateException("Server wand mismatch after " + name);
            });
        }, done, () -> {}, 5);
    }

    private void color(boolean glow) {
        String prefix = glow ? "glow" : "wand";
        int[] value = new int[1];
        var before = new ItemStack[1];
        for (boolean reopen : new boolean[]{false, true}) {
            String stage = reopen ? prefix + "-reopen" : prefix + "-color";
            if (glow) {
                steps.add(stage + "-key", () -> KeyBindings.press(mapping("key.luminax.open_color_picker")),
                        () -> screen("LXColorScreen"), () -> {}, 8);
            } else {
                String key = modern() ? "key.crystalix.open_wand_editor" : "key.crystalix.wand_config";
                String radial = modern() ? "CXRadialScreen" : "RadialMenuScreen";
                String label = reopen ? "return" : "wand";
                steps.add(label + "-radial", () -> KeyBindings.hold(mapping(key), true), () -> screen(radial),
                        () -> { if (!reopen) capture.accept("wand-radial"); }, 12);
                int[] point = new int[3];
                steps.add(label + "-focus", () -> aim(point), () -> hovered(point[2]),
                        () -> { if (!reopen) capture.accept("wand-focus"); }, 10);
                steps.add(label + "-middle", () -> HostedInput.windowButton(Minecraft.getInstance(), version, point[0], point[1], 2),
                        () -> screen(modern() ? "CXColorScreen" : "ColorPickerScreen"),
                        () -> KeyBindings.hold(mapping(key), false), 8);
            }
            steps.add(stage, () -> {}, () -> held(glow ? GLOW : CRYSTAL) && (!reopen || rgb() == value[0]),
                    () -> capture.accept(stage), 9);
            if (!reopen) {
                steps.add(prefix + "-tint", () -> {
                    value[0] = rgb();
                    before[0] = wand().copy();
                    HostedInput.windowButton(Minecraft.getInstance(), version,
                            view().width / 2 - (glow ? 86 : 54), view().height / 2 - 32, 0);
                }, () -> rgb() != value[0] && !ItemStack.matches(before[0], wand()), () -> {
                    value[0] = rgb();
                    capture.accept(prefix + "-tint");
                }, 12);
                verify(prefix + "-tint");
            }
            steps.add(stage + "-close", () -> escape(), () -> !glow && modern()
                    ? screen("CXRadialScreen") : active.get() == null, () -> {}, 7);
            if (!glow && modern())
                steps.add(stage + "-dismiss", () -> escape(), () -> active.get() == null, () -> {}, 7);
        }
    }

    private void aim(int[] point) {
        var entries = (List<?>) field(view(), modern() ? "slices" : "menuItems");
        for (int i = 0; i < entries.size(); i++) {
            var prop = field(entries.get(i), "property");
            if (!isColor(prop)) continue;
            double angle = 2 * Math.PI * (i + 0.5) / entries.size() - Math.PI / 2;
            point[0] = view().width / 2 + (int) (90 * Math.cos(angle));
            point[1] = view().height / 2 + (int) (90 * Math.sin(angle));
            point[2] = i;
            HostedInput.moveWindow(Minecraft.getInstance(), version, point[0], point[1]);
            return;
        }
        throw new IllegalStateException("No color property on the Crystalix wheel");
    }

    private boolean isColor(Object prop) {
        if (!modern()) return "crystalix:color".equals(field(prop, "location").toString());
        try {
            return prop == Class.forName("dev.satherov.crystalix.core.registry.CXProperties").getField("COLOR").get(null);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    private boolean hovered(int index) {
        if (!modern()) return (int) field(view(), "hoveredIndex") == index;
        return field(view(), "hovered") == ((List<?>) field(view(), "slices")).get(index);
    }

    private int rgb() {
        try {
            var picker = view();
            var method = modern() ? picker.getClass().getMethod("getRgb") : picker.getClass().getDeclaredMethod("rgb");
            method.setAccessible(true);
            return (int) method.invoke(picker) & 0xffffff;
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    private boolean modern() { return version.equals("26.1.2"); }
    private Screen view() { return (Screen) active.get(); }
    private boolean screen(String name) {
        return active.get() instanceof Screen current && current.getClass().getSimpleName().equals(name);
    }
    private void escape() { CreativeInput.tap(view(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version)); }
    private static String id(ItemStack stack) { return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(); }
    private static boolean held(String id) { return id(wand()).equals(id); }
    private static ItemStack wand() { return Minecraft.getInstance().player.getMainHandItem(); }
    private static KeyMapping mapping(String name) {
        return Arrays.stream(Minecraft.getInstance().options.keyMappings)
                .filter(key -> key.getName().equals(name)).findFirst().orElseThrow(() -> new IllegalStateException(name));
    }
}
