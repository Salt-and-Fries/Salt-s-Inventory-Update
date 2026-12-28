package org.siu.fixture;

import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The cover has a reversible recipe, while GMUT lives inside the existing module editor. */
public final class MekGear {
    private final Minecraft mc = Minecraft.getInstance();

    public void covers(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                       Item cover, IntConsumer click, IntConsumer hover, Consumer<String> capture) {
        steps.add("cover-seed", () -> server.accept(player -> {
            player.getInventory().setItem(9, new ItemStack(cover));
            player.getInventory().setItem(10, new ItemStack(Items.STONE));
            player.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.inventoryMenu.getSlot(9).getItem().is(cover)
                && mc.player.inventoryMenu.getSlot(10).getItem().is(Items.STONE), () -> {}, 5);
        steps.add("cover-empty", () -> hover.accept(9), () -> true, () -> capture.accept("cover-empty"), 12);
        for (int from : List.of(9, 10)) {
            steps.add("cover-pick-" + from, () -> click.accept(from), () -> !mc.player.inventoryMenu.getCarried().isEmpty(), () -> {}, 5);
            steps.add("cover-place-" + from, () -> click.accept(from - 8),
                    () -> mc.player.inventoryMenu.getCarried().isEmpty() && mc.player.inventoryMenu.getSlot(from - 8).hasItem(), () -> {}, 6);
        }
        steps.add("cover-stone", () -> hover.accept(0), () -> mc.player.inventoryMenu.getSlot(0).getItem().is(cover)
                && !ItemStack.matches(mc.player.inventoryMenu.getSlot(0).getItem(), new ItemStack(cover)), () -> capture.accept("cover-stone"), 12);
        steps.add("cover-take", () -> click.accept(0), () -> mc.player.inventoryMenu.getCarried().is(cover)
                && !mc.player.inventoryMenu.getSlot(1).hasItem() && !mc.player.inventoryMenu.getSlot(2).hasItem(), () -> {}, 7);
        steps.add("cover-store", () -> click.accept(9), () -> mc.player.inventoryMenu.getCarried().isEmpty()
                && mc.player.inventoryMenu.getSlot(9).getItem().is(cover), () -> {}, 6);
        steps.add("cover-crafted", () -> hover.accept(9), () -> true, () -> capture.accept("cover-crafted"), 12);
        steps.add("cover-server", () -> {
            var copy = mc.player.inventoryMenu.getSlot(9).getItem().copy();
            server.accept(player -> {
                var grid = player.inventoryMenu;
                if (!ItemStack.matches(copy, grid.getSlot(9).getItem()) || ItemStack.matches(copy, new ItemStack(cover))
                        || grid.getSlot(10).hasItem() || grid.getSlot(1).hasItem() || grid.getSlot(2).hasItem()
                        || !grid.getCarried().isEmpty() || player.getInventory().countItem(cover) != 1)
                    throw new IllegalStateException("Mimicked cover did not reach the server intact");
            });
        }, done, () -> {}, 5);
    }

    public void binding() {
        var action = Arrays.stream(mc.options.keyMappings).filter(k -> k.getName().endsWith(".vertical_speed"))
                .findFirst().orElseThrow();
        if (!"Vertical Speed Modifier Switch".equals(Component.translatable(action.getName()).getString()))
            throw new IllegalStateException("Missing vertical speed action label " + action.getName());
    }

    public void equip(ServerPlayer player, Item tool, Item chest, boolean classic) {
        MekanismDevices.equip(player, tool, chest);
        var stack = player.getInventory().getItem(1);
        try {
            var base = Class.forName("mekanism.common.registries.MekanismModules")
                    .getField("GRAVITATIONAL_MODULATING_UNIT").get(null);
            var extra = Class.forName("giselle.gmut.common.registries.GMUTModules")
                    .getField("GRAVITATIONAL_MODULATING_ADDITIONAL_UNIT").get(null);
            for (var type : List.of(base, extra)) {
                if (classic) {
                    var data = WorkshopFixture.read(type, "getModuleData");
                    stack.getItem().getClass().getMethod("addModule", ItemStack.class, data.getClass())
                            .invoke(stack.getItem(), stack, data);
                } else {
                    var api = Class.forName("mekanism.api.gear.IModuleHelper");
                    var container = api.getMethod("getModuleContainer", ItemStack.class).invoke(api.getField("INSTANCE").get(null), stack);
                    var install = Arrays.stream(container.getClass().getMethods())
                            .filter(m -> m.getName().equals("addModule") && m.getParameterCount() == 4).findFirst().orElseThrow();
                    if (!Integer.valueOf(1).equals(install.invoke(container, player.level().registryAccess(), stack, type, 1)))
                        throw new IllegalStateException("Could not install " + type);
                }
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not prepare Mekasuit modules", error);
        }
        player.inventoryMenu.broadcastFullState();
    }

    public void toggle(HostedSteps steps, boolean classic, java.util.function.BiConsumer<Integer, Integer> click,
                       Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done, Consumer<String> capture) {
        int x = classic ? 148 : 160;
        for (boolean enabled : List.of(true, false)) {
            String label = enabled ? "gravity-fixed" : "gravity-restored";
            steps.add(label, () -> {
                if (fixed(mc.player.getInventory().getItem(1), classic) == enabled)
                    throw new IllegalStateException("Expected the opposite Fix FOV value before " + label);
                click.accept(enabled ? x : x + 46, 112);
            }, () -> fixed(mc.player.getInventory().getItem(1), classic) == enabled, () -> capture.accept(label), 10);
            steps.add(label + "-server", () -> server.accept(player -> {
                if (fixed(player.getInventory().getItem(1), classic) != enabled || !player.inventoryMenu.getCarried().isEmpty())
                    throw new IllegalStateException("Wrong server module option after " + label);
            }), done, () -> {}, 5);
        }
    }

    private static boolean fixed(ItemStack stack, boolean classic) {
        try {
            var api = Class.forName("mekanism.api.gear.IModuleHelper");
            var modules = (java.util.Collection<?>) api.getMethod(classic ? "loadAll" : "getAllModules", ItemStack.class)
                    .invoke(api.getField("INSTANCE").get(null), stack);
            for (var installed : modules) {
                var custom = WorkshopFixture.read(installed, "getCustomInstance");
                if (custom.getClass().getSimpleName().equals("ModuleGravitationalModulatingAdditionalUnit")) {
                    var value = WorkshopFixture.read(custom, "getFixFOV");
                    return (boolean) (classic ? WorkshopFixture.read(value, "get") : value);
                }
            }
            throw new IllegalStateException("Missing additional gravitational module");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read installed module state", failure);
        }
    }

    public int additionalRowY(Object view, boolean classic) {
        // Forge populates the list from a map. Both orders occur in the same release.
        if (!classic) return 40;
        var list = WorkshopFixture.member(view, "scrollList");
        var rows = (List<?>) WorkshopFixture.member(list, "currentList");
        try {
            var extra = Class.forName("giselle.gmut.common.registries.GMUTModules")
                    .getField("GRAVITATIONAL_MODULATING_ADDITIONAL_UNIT").get(null);
            int index = rows.indexOf(WorkshopFixture.read(extra, "getModuleData"));
            if (rows.size() != 2 || index < 0) throw new IllegalStateException("Unexpected module rows " + rows);
            return 28 + 12 * index;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing additional gravitational unit", error);
        }
    }

    public boolean selected(Object view) {
        var module = WorkshopFixture.read(WorkshopFixture.member(view, "moduleScreen"), "getCurrentModule");
        return module != null && WorkshopFixture.read(module, "getCustomInstance").getClass().getSimpleName()
                .equals("ModuleGravitationalModulatingAdditionalUnit");
    }
}
