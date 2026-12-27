package org.siu.fixture;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Compare native tooltip events on the actual hovered stack and its neighbors. */
public record EnchantedItems(String version, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                             Consumer<String> capture, Steps steps) {
    public interface Steps {
        void add(String label, Runnable start, BooleanSupplier ready, Runnable verify, int ticks);
    }

    public void schedule(Map<String, ?> mods, Supplier<?> active, Runnable open, BooleanSupplier inventory,
                         IntConsumer hover, Runnable close, BooleanSupplier closed) {
        var events = mods.containsKey("framework") ? new FrameworkScreens() : null;
        boolean debug = mods.containsKey("libtooltips");
        boolean booksOnly = version.equals("1.21.1") && mods.containsKey("neoforge");
        var mc = Minecraft.getInstance();
        steps.add("ench-seed", () -> {
            observe(mods.containsKey("forge"));
            var name = prismName();
            server.accept(p -> {
                sharpness(p, 0, "enchanted_book", name, version);
                sharpness(p, 1, "diamond_sword", null, version);
                p.getInventory().setItem(11, new ItemStack(Items.BOOK));
                if (debug) command(p, "item replace entity @p inventory.3 with libtooltips:debug");
                p.inventoryMenu.broadcastFullState();
            });
        }, () -> done.getAsBoolean() && mc.player.getInventory().getItem(9).is(Items.ENCHANTED_BOOK)
                && mc.player.getInventory().getItem(10).is(Items.DIAMOND_SWORD)
                && mc.player.getInventory().getItem(11).is(Items.BOOK)
                && (!debug || key(mc.player.getInventory().getItem(12)).equals("libtooltips:debug")), () -> {}, 6);
        steps.add("ench-open", () -> {
            if (events != null) events.observe();
            open.run();
        }, inventory, () -> {}, 8);
        point("ench-book", 9, true, false, inventory, hover);
        point("ench-sword", 10, !booksOnly, false, inventory, hover);
        point("ench-plain", 11, false, false, inventory, hover);
        if (debug) {
            point("ench-hint", 12, false, false, inventory, hover);
            point("ench-expanded", 12, false, true, inventory, hover);
            point("ench-collapsed", 12, false, false, inventory, hover);
        }
        point("ench-return", 9, true, false, inventory, hover);
        if (events != null) steps.add("ench-framework-render", () -> {},
                () -> events.drew(active.get()), () -> {}, 3);
        steps.add("ench-close", close, closed, this::checkClosed, 5);
        if (events != null) steps.add("ench-framework-close", () -> {},
                () -> events.closed && active.get() == null, () -> {}, 3);
    }

    /** Observe the publisher's real callbacks from Gui (Fabric) or ScreenEvent (NeoForge). */
    private static final class FrameworkScreens {
        // Framework has no unregister method. Never let a listener keep a closed world alive.
        private WeakReference<Screen> owner = new WeakReference<>(null);
        private int opens;
        private int frames;
        private boolean closed;

        void observe() {
            listen("OPENED", "Opened", view -> {
                if (view != null && !closed) {
                    owner = new WeakReference<>(view);
                    opens++;
                }
            });
            listen("AFTER_EXTRACT", "AfterExtract", view -> {
                if (view != null && owner.refersTo(view)) frames++;
            });
            listen("CLOSED", "Closed", view -> {
                if (view != null && owner.refersTo(view)) {
                    owner.clear();
                    closed = true;
                }
            });
        }

        boolean drew(Object screen) { return owner.get() == screen && screen != null && opens == 1 && frames > 1 && !closed; }

        private static void listen(String field, String type, Consumer<Screen> listener) {
            try {
                var events = Class.forName("com.mrcrayfish.framework.api.event.client.FrameworkScreenEvents");
                var callback = Class.forName(events.getName() + "$" + type);
                var registration = events.getField(field).get(null);
                var proxy = Proxy.newProxyInstance(callback.getClassLoader(), new Class<?>[]{callback},
                        (self, method, args) -> {
                            if (method.getName().equals("handle")) listener.accept((Screen) args[0]);
                            return null;
                        });
                registration.getClass().getMethod("register", Object.class).invoke(registration, proxy);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing Framework callback " + field, failure);
            }
        }
    }

    public boolean needsChest(Map<String, ?> mods) {
        return version.equals("1.21.11") || mods.containsKey("neoforge")
                && (version.equals("1.21.1") || version.equals("26.1.2"));
    }

    public PackChat handCommand() {
        steps.add("ench-equip", () -> server.accept(p -> {
            var inventory = p.getInventory();
            var sword = inventory.removeItem(10, 1);
            if (!sword.is(Items.DIAMOND_SWORD)) throw new IllegalStateException("Missing enchanted sword");
            inventory.setItem(10, p.getMainHandItem());
            p.setItemInHand(InteractionHand.MAIN_HAND, sword);
            p.inventoryMenu.broadcastChanges();
        }), () -> done.getAsBoolean() && Minecraft.getInstance().player.getMainHandItem().is(Items.DIAMOND_SWORD),
                () -> {}, 6);
        // Legacy EnumArgument keeps the enum name verbatim. HandCommand uses lower case.
        String format = version.equals("1.20.1") ? "ID" : "id";
        return new PackChat(version, "ench-hand", "bookshelf", "/bookshelf hand " + format,
                Component.literal("minecraft:diamond_sword"));
    }

    public void chest(Supplier<BlockPos> at, Supplier<AbstractContainerMenu> menu, Runnable hover,
                      Runnable quickMove, Runnable close, BooleanSupplier closed) {
        var mc = Minecraft.getInstance();
        steps.add("ench-store", () -> server.accept(p -> {
            var level = p.level();
            level.setBlockAndUpdate(at.get(), Blocks.CHEST.defaultBlockState());
            var chest = (Container) level.getBlockEntity(at.get());
            var book = p.getInventory().removeItem(9, 1);
            if (!book.is(Items.ENCHANTED_BOOK)) throw new IllegalStateException("Missing Arcana");
            chest.setItem(0, book);
            p.inventoryMenu.broadcastChanges();
        }), () -> done.getAsBoolean() && mc.level.getBlockState(at.get()).is(Blocks.CHEST)
                && mc.player.getInventory().getItem(9).isEmpty(), () -> {}, 7);
        steps.add("ench-open-chest", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(at.get()), Direction.UP, at.get(), false)),
                () -> menu.get() instanceof ChestMenu view && view.getSlot(0).getItem().is(Items.ENCHANTED_BOOK),
                () -> {}, 7);
        steps.add("ench-chest", () -> { drawn = null; hover.run(); },
                () -> menu.get() instanceof ChestMenu, () -> capture.accept("ench-chest"), 9);
        steps.add("ench-move", () -> {
            var book = menu.get().getSlot(0).getItem();
            verify("ench-chest", book, true);
            quickMove.run();
        }, () -> !menu.get().getSlot(0).hasItem() && mc.player.getInventory().countItem(Items.ENCHANTED_BOOK) == 1,
                () -> {}, 7);
        steps.add("ench-close-chest", close, closed, this::checkClosed, 6);
        steps.add("ench-authority", () -> server.accept(p -> {
            var chest = (Container) p.level().getBlockEntity(at.get());
            if (!chest.isEmpty() || p.getInventory().countItem(Items.ENCHANTED_BOOK) != 1
                    || !p.inventoryMenu.getCarried().isEmpty())
                throw new IllegalStateException("Quick transfer did not conserve Arcana");
        }), done, () -> {}, 5);
    }

    private void checkClosed() {
        if (!version.equals("1.21.11")) return;
        try {
            var type = Class.forName("net.darkhax.enchdesc.common.impl.EnchantmentDescriptionsMod");
            var stack = (ItemStack) type.getMethod("getHoveredStack").invoke(null);
            if (!stack.isEmpty()) throw new IllegalStateException("Stale hovered item after closing " + stack);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing hover reader", e); }
    }

    public void verifyRendered(Path output) {
        if (!version.equals("1.21.11")) return;
        // Iceberg can rebuild and replace an otherwise correct tooltip during rendering.
        // Both original clients draw exactly 1,380 dark gray glyph pixels for this English
        // line at scale two. Include the desktop and vanilla positions, excluding item sprites.
        steps.add("ench-rendered", () -> {}, () -> true, () -> {
            for (String name : List.of("book", "sword", "plain", "return", "chest")) {
                var file = output.resolve("screenshots/ench-" + name + ".png");
                int top = name.equals("chest") ? 255 : 440;
                int bottom = name.equals("chest") ? 375 : 520;
                int count = 0;
                try {
                    var image = javax.imageio.ImageIO.read(file.toFile());
                    for (int y = top; y < bottom; y++) for (int x = 508; x < 925; x++)
                        if ((image.getRGB(x, y) & 0xffffff) == 0x545454) count++;
                } catch (IOException e) { throw new IllegalStateException("Missing " + file, e); }
                if (count != (name.equals("plain") ? 0 : 1380))
                    throw new IllegalStateException(name + " displayed Sharpness pixels " + count);
            }
        }, 2);
    }

    static void sharpness(ServerPlayer p, int index, String item, String name, String version) {
        boolean stored = item.equals("enchanted_book");
        String enchantment = stored ? "stored_enchantments" : "enchantments";
        String data;
        if (version.equals("1.20.1")) {
            var tag = stored ? "StoredEnchantments" : "Enchantments";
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
            // Prism 1.0.5 calls this getValue (method_27716 on intermediary Fabric).
            // Later versions use getIntValue. All expose one no-argument int getter.
            var type = Class.forName("com.anthonyhilyard.prism.util.IColor");
            var getters = java.util.Arrays.stream(type.getMethods())
                    .filter(m -> m.getReturnType() == int.class && m.getParameterCount() == 0).toList();
            if (getters.size() != 1) throw new IllegalStateException("Unexpected Prism getters " + getters);
            int rgb = (int) getters.get(0).invoke(color);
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
                var lines = verify(label, stack, description);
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

    private static List<Component> verify(String label, ItemStack stack, boolean description) {
        if (!key(stack).equals(drawn)) throw new IllegalStateException(label + " Iceberg saw " + drawn);
        var lines = Screen.getTooltipFromItem(Minecraft.getInstance(), stack);
        var sharp = Component.translatable("enchantment.minecraft.sharpness.desc").getString();
        long descriptions = lines.stream().filter(line -> line.getString().contains(sharp)).count();
        if (descriptions != (description ? 1 : 0))
            throw new IllegalStateException(label + " Sharpness descriptions " + descriptions + " " + lines);
        if (stack.is(Items.ENCHANTED_BOOK)) {
            var title = stack.getHoverName();
            var color = title.getStyle().getColor();
            if (!title.getString().equals("Arcana") || color == null || (color.getValue() & 0xffffff) != 0x36cbcf)
                throw new IllegalStateException("Item lost custom name or Prism color " + title);
        }
        return lines;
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
