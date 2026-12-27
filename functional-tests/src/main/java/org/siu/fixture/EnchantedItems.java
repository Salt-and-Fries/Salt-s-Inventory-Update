package org.siu.fixture;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Compare native tooltip events on the actual hovered stack and its neighbors. */
public record EnchantedItems(String version, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                             Consumer<String> capture, Steps steps) {
    public interface Steps {
        void add(String label, Runnable start, BooleanSupplier ready, Runnable verify, int ticks);
    }

    public void schedule(Map<String, ?> mods, Runnable open, BooleanSupplier inventory,
                         IntConsumer hover, Runnable close, BooleanSupplier closed) {
        boolean debug = mods.containsKey("libtooltips");
        boolean booksOnly = version.equals("1.21.1") && mods.containsKey("neoforge");
        var mc = Minecraft.getInstance();
        steps.add("ench-seed", () -> {
            observe(mods.containsKey("forge"));
            var name = prismName();
            server.accept(p -> {
                item(p, 0, "enchanted_book", name);
                item(p, 1, "diamond_sword", null);
                p.getInventory().setItem(11, new ItemStack(Items.BOOK));
                if (debug) command(p, "item replace entity @p inventory.3 with libtooltips:debug");
                p.inventoryMenu.broadcastFullState();
            });
        }, () -> done.getAsBoolean() && mc.player.getInventory().getItem(9).is(Items.ENCHANTED_BOOK)
                && mc.player.getInventory().getItem(10).is(Items.DIAMOND_SWORD)
                && mc.player.getInventory().getItem(11).is(Items.BOOK)
                && (!debug || key(mc.player.getInventory().getItem(12)).equals("libtooltips:debug")), () -> {}, 6);
        steps.add("ench-open", open, inventory, () -> {}, 8);
        point("ench-book", 9, true, false, inventory, hover);
        point("ench-sword", 10, !booksOnly, false, inventory, hover);
        point("ench-plain", 11, false, false, inventory, hover);
        if (debug) {
            point("ench-hint", 12, false, false, inventory, hover);
            point("ench-expanded", 12, false, true, inventory, hover);
            point("ench-collapsed", 12, false, false, inventory, hover);
        }
        point("ench-return", 9, true, false, inventory, hover);
        steps.add("ench-close", close, closed, () -> {}, 5);
    }

    private void item(ServerPlayer p, int index, String item, String name) {
        String enchantment = index == 0 ? "stored_enchantments" : "enchantments";
        String data;
        if (version.equals("1.20.1")) {
            var tag = index == 0 ? "StoredEnchantments" : "Enchantments";
            data = "{" + tag + ":[{id:'minecraft:sharpness',lvl:2s}]"
                    + (name == null ? "" : ",display:{Name:'" + name + "'}") + "}";
        } else {
            var legacy = version.equals("1.21.1");
            String levels = "{'minecraft:sharpness':2}";
            data = "[" + enchantment + "=" + (legacy ? "{levels:" + levels + "}" : levels)
                    + (name == null ? "" : ",custom_name=" + (legacy ? "'" + name + "'" : name)) + "]";
        }
        command(p, "item replace entity @p inventory." + index + " with minecraft:" + item + data);
    }

    private static void command(ServerPlayer p, String value) {
        var server = p.level().getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), value);
    }

    private static String prismName() {
        try {
            var parser = Class.forName("com.anthonyhilyard.prism.util.ConfigHelper");
            var color = parser.getMethod("parseColor", Object.class).invoke(null, "#36cbcf");
            int rgb = (int) Class.forName("com.anthonyhilyard.prism.util.IColor").getMethod("getIntValue").invoke(color);
            if ((rgb & 0xffffff) != 0x36cbcf) throw new IllegalStateException("Wrong Prism color " + color);
            return "{\"text\":\"Arcana\",\"color\":\"#%06x\"}".formatted(rgb & 0xffffff);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing Prism color API", e); }
    }

    private void point(String label, int index, boolean description, boolean expand,
                       BooleanSupplier inventory, IntConsumer hover) {
        steps.add(label, () -> {
            if (index == 12) HostedInput.shift(expand);
            drawn = null;
            hover.accept(index);
        }, inventory, () -> capture.accept(label), 10);
        steps.add(label + "-content", () -> {}, inventory, () -> {
            try {
                var mc = Minecraft.getInstance();
                var stack = mc.player.getInventory().getItem(index);
                if (!key(stack).equals(drawn)) throw new IllegalStateException(label + " Iceberg saw " + drawn);
                var lines = Screen.getTooltipFromItem(mc, stack);
                var sharp = Component.translatable("enchantment.minecraft.sharpness.desc").getString();
                long descriptions = lines.stream().filter(line -> line.getString().contains(sharp)).count();
                if (descriptions != (description ? 1 : 0))
                    throw new IllegalStateException(label + " Sharpness descriptions " + descriptions + " " + lines);
                if (index == 9) {
                    var title = stack.getHoverName();
                    var color = title.getStyle().getColor();
                    if (!title.getString().equals("Arcana") || color == null || (color.getValue() & 0xffffff) != 0x36cbcf)
                        throw new IllegalStateException("Item lost custom name or Prism color " + title);
                }
                if (index == 12) {
                    var text = lines.stream().map(Component::getString).toList().toString();
                    if (!text.contains("This tooltip will always show!") || text.contains("rgb rainbow text") != expand
                            || text.contains("This line should NOT show"))
                        throw new IllegalStateException(label + " LibTooltips " + text);
                }
            } finally {
                if (expand) HostedInput.shift(false);
            }
        }, 2);
    }

    private static String key(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    // Iceberg's publisher event is process-wide and has no unsubscribe on modern releases.
    // The listener keeps only the last identifier, never a screen, player, stack or GUI context.
    private static String drawn;

    private void observe(boolean forge) {
        try {
            var prefix = "com.anthonyhilyard.iceberg.events.";
            if (forge) {
                var bus = Class.forName("net.minecraftforge.common.MinecraftForge").getField("EVENT_BUS").get(null);
                var priority = Class.forName("net.minecraftforge.eventbus.api.EventPriority");
                var post = Class.forName(prefix + "RenderTooltipExtEvent$Post");
                var stack = post.getMethod("getItemStack");
                Consumer<Object> listener = event -> {
                    try { drawn = key((ItemStack) stack.invoke(event)); }
                    catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing Iceberg stack", e); }
                };
                Class.forName("net.minecraftforge.eventbus.api.IEventBus")
                        .getMethod("addListener", priority, boolean.class, Class.class, Consumer.class)
                        .invoke(bus, priority.getField("NORMAL").get(null), false, post, listener);
                return;
            }
            var type = Class.forName(prefix + (version.equals("1.20.1") ? "" : "client.") + "RenderTooltipEvents");
            var event = type.getField("POSTEXT");
            var callback = Class.forName(type.getName() + "$PostExt");
            var listener = Proxy.newProxyInstance(callback.getClassLoader(), new Class<?>[]{callback},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "onPost" -> { drawn = key((ItemStack) args[0]); yield null; }
                        case "toString" -> "Observed Iceberg hover";
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        default -> throw new UnsupportedOperationException(method.getName());
                    });
            event.getType().getMethod("register", Object.class).invoke(event.get(null), listener);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing Iceberg event API", e); }
    }
}
