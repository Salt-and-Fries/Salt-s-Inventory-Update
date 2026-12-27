package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Use the publisher's standalone screens. Every action goes through a widget
 * and is compared with the stored server value before the same source reopens. */
public record RailEditors(String version, Supplier<BlockPos> origin, Supplier<Object> active,
                          Consumer<BiConsumer<ServerPlayer, Level>> server, BooleanSupplier done,
                          BiConsumer<String, String> capture, Steps steps) {
    public interface Steps {
        void add(String name, Runnable start, BooleanSupplier ready, Runnable verify, int ticks);
    }

    private enum Editor {
        TRAIN("train_detector", "TrainDetector", "getTrainSize"),
        CAPACITOR("signal_capacitor_box", "SignalCapacitorBox", "getTicksToPower"),
        LAUNCH("iron_launcher_track", "LauncherTrack", "getLaunchForce"),
        EMBARK("iron_embarking_track", "EmbarkingTrack", null),
        DELAY("iron_delayed_locking_track", "DelayedLockingTrack", "getDelay"),
        CONTROLLER("signal_controller_box", "SignalControllerBox", "getDefaultAspect"),
        ANALOG("analog_signal_controller_box", "AnalogSignalControllerBox", "getSignalAspectTriggerSignals"),
        RECEIVER("signal_receiver_box", "ActionSignalBox", "getActionSignalAspects"),
        MOTOR("switch_track_motor", "SwitchTrackMotor", "isRedstoneTriggered"),
        MESSAGE("iron_messenger_track", "MessengerTrack", "getTitle"),
        TICKET("golden_ticket", "GoldenTicket", null),
        BOOK("routing_table_book", "RoutingTableBook", null);

        final String id, label, screen, getter;

        Editor(String path, String screen, String getter) {
            this.id = "railcraft:" + path;
            this.label = "edit-" + path;
            this.screen = screen + "Screen";
            this.getter = getter;
        }

        boolean held() {
            return this == TICKET || this == BOOK;
        }
    }

    public void schedule() {
        for (var editor : Editor.values()) {
            if (version.equals("1.20.1") && (editor == Editor.DELAY || editor == Editor.MESSAGE)) continue;
            new Trial(editor).schedule();
        }
    }

    private static final String ROUTE = "Dest=Quarry";
    private static final String BOOK_NAME = "Mining";

    private final class Trial {
        private final Editor editor;
        private Object key;
        private Object expected;

        Trial(Editor editor) {
            this.editor = editor;
        }

        void schedule() {
            String name = editor.label;
            steps.add(name + "-place", () -> server.accept(this::place), () -> done.getAsBoolean() && ready(), () -> {}, 8);
            steps.add(name + "-open", this::use, this::opened, () -> capture.accept(name, editor.id), 6);
            if (editor.held()) page("help");
            if (editor == Editor.BOOK) page("title");
            steps.add(name + "-edit", this::edit, this::opened, () -> capture.accept(name + "-edit", editor.id), 6);
            steps.add(name + "-save", this::save, this::closed, () -> {}, 10);
            steps.add(name + "-server", () -> server.accept(this::verify), done, () -> {}, 4);
            steps.add(name + "-reopen", this::use, this::opened, () -> {
                var mc = Minecraft.getInstance();
                verify(mc.player, mc.level);
                Object screen = active.get();
                if (editor == Editor.TICKET) text(screen, "editBoxDest", ROUTE);
                if (editor == Editor.BOOK && !List.of(ROUTE).equals(field(screen, "pages")))
                    throw new IllegalStateException("Lost book page " + field(screen, "pages"));
                if (editor == Editor.MESSAGE) text(screen, "titleBox", "Quarry");
                if (editor == Editor.ANALOG) {
                    var box = (EditBox) ((Map<?, ?>) field(screen, "textFields")).get(key);
                    if (!box.getValue().equals("2-4")) throw new IllegalStateException("Wrong signal range " + box.getValue());
                }
                capture.accept(name + "-reopen", editor.id);
            }, 6);
            steps.add(name + "-closed", RailEditors.this::escape, this::closed, () -> {}, 7);
            steps.add(name + "-persist", () -> server.accept(this::verify), done, () -> {}, 2);
            if (editor == Editor.TICKET) cancelTicket();
            if (editor == Editor.BOOK) renameBook();
        }

        private void cancelTicket() {
            String name = editor.label;
            steps.add(name + "-again", this::use, this::opened, () -> {}, 5);
            steps.add(name + "-discard", () -> replace((EditBox) field(active.get(), "editBoxDest"), "Dest=Depot"),
                    this::opened, () -> {
                        text(active.get(), "editBoxDest", "Dest=Depot");
                        capture.accept(name + "-discard", editor.id);
                    }, 5);
            steps.add(name + "-cancel", () -> click(button(CommonComponents.GUI_CANCEL.getString())), this::closed, () -> {}, 7);
            steps.add(name + "-unchanged", () -> server.accept(this::verify), done, () -> {}, 4);
            steps.add(name + "-restored", this::use, this::opened, () -> {
                text(active.get(), "editBoxDest", ROUTE);
                capture.accept(name + "-restored", editor.id);
            }, 6);
            steps.add(name + "-exit", RailEditors.this::escape, this::closed, () -> {}, 5);
        }

        private void renameBook() {
            String name = editor.label;
            boolean separate = version.equals("26.1.2");
            BooleanSupplier naming = () -> separate ? shown("RoutingTableBookTitleScreen")
                    : opened() && (boolean) field(active.get(), "editingTitle");
            steps.add(name + "-again", this::use, this::opened, () -> {}, 5);
            steps.add(name + "-name", () -> click(field(active.get(), "titleButton")), naming, () -> {}, 5);
            steps.add(name + "-named", () -> {
                if (separate) replace((EditBox) field(active.get(), "titleBox"), BOOK_NAME);
                else CreativeInput.type((Screen) active.get(), BOOK_NAME, CreativeInput.classic(version));
            }, naming, () -> capture.accept(name + "-named", editor.id), 5);
            steps.add(name + "-name-save", this::save, this::closed, () -> {}, 8);
            steps.add(name + "-name-server", () -> server.accept(this::verifyNamed), done, () -> {}, 4);
            steps.add(name + "-read", this::use, this::opened, () -> {
                var mc = Minecraft.getInstance();
                verifyNamed(mc.player, mc.level);
            }, 5);
            steps.add(name + "-revision", () -> {
                var screen = (Screen) active.get();
                CreativeInput.tap(screen, InputConstants.KEY_END, CreativeInput.classic(version));
                CreativeInput.type(screen, "2", CreativeInput.classic(version));
                expected = List.of(ROUTE + "2");
            }, () -> opened() && expected.equals(field(active.get(), "pages")),
                    () -> capture.accept(name + "-revision", editor.id), 5);
            steps.add(name + "-revise", this::save, this::closed, () -> {}, 8);
            steps.add(name + "-revision-server", () -> server.accept(this::verifyNamed), done, () -> {}, 4);
            steps.add(name + "-revised", this::use, this::opened, () -> {
                var mc = Minecraft.getInstance();
                verifyNamed(mc.player, mc.level);
                if (!expected.equals(field(active.get(), "pages"))) throw new IllegalStateException("Wrong revised page");
                capture.accept(name + "-revised", editor.id);
            }, 6);
            steps.add(name + "-retitle", () -> click(field(active.get(), "titleButton")), naming, () -> {
                if (separate) text(active.get(), "titleBox", BOOK_NAME);
                else if (!BOOK_NAME.equals(field(active.get(), "title")))
                    throw new IllegalStateException("Missing name in title editor");
                capture.accept(name + "-retitle", editor.id);
            }, 5);
            steps.add(name + "-back", () -> click(field(active.get(), separate ? "backButton" : "titleButton")),
                    () -> opened() && (separate || !(boolean) field(active.get(), "editingTitle")), () -> {}, 5);
            steps.add(name + "-exit", RailEditors.this::escape, this::closed, () -> {}, 5);
            steps.add(name + "-final", () -> server.accept(this::verifyNamed), done, () -> {}, 4);
        }

        private void verifyNamed(Player player, Level level) {
            verify(player, level);
            var title = player.getMainHandItem().getHoverName().getString();
            if (!title.contains(BOOK_NAME)) throw new IllegalStateException("Lost book name after " + expected + ": " + title);
        }

        private void page(String kind) {
            boolean separate = editor == Editor.BOOK && version.equals("26.1.2");
            String flag = kind.equals("help") ? "readingManual" : "editingTitle";
            String button = kind + "Button";
            String label = editor.label + "-" + kind;
            String child = "RoutingTableBook" + (kind.equals("help") ? "Help" : "Title") + "Screen";
            String back = kind.equals("help") ? "helpBackButton" : "backButton";
            steps.add(label, () -> click(field(active.get(), button)),
                    () -> separate ? shown(child) : opened() && (boolean) field(active.get(), flag),
                    () -> capture.accept(label, editor.id), 6);
            steps.add(label + "-back", () -> click(field(active.get(), separate ? back : button)),
                    // Golden Ticket restores its field during the next render, after readingManual changes.
                    () -> opened() && (separate || !(boolean) field(active.get(), flag))
                            && (editor != Editor.TICKET || ((EditBox) field(active.get(), "editBoxDest")).visible), () -> {}, 5);
        }

        private void place(ServerPlayer player, Level level) {
            if (editor.held()) {
                level.setBlockAndUpdate(origin.get(), Blocks.AIR.defaultBlockState());
                var items = BuiltInRegistries.ITEM;
                var item = items.stream().filter(i -> editor.id.equals(String.valueOf(items.getKey(i)))).findFirst().orElseThrow();
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                player.inventoryMenu.broadcastFullState();
            } else {
                var blocks = BuiltInRegistries.BLOCK;
                var block = blocks.stream().filter(b -> editor.id.equals(String.valueOf(blocks.getKey(b)))).findFirst().orElseThrow();
                var items = BuiltInRegistries.ITEM;
                var bar = items.stream().filter(i -> RailFixture.CROWBAR.equals(String.valueOf(items.getKey(i)))).findFirst().orElseThrow();
                RailFixture.place(player, level, origin.get(), block, editor.id, bar);
            }
        }

        private boolean ready() {
            var mc = Minecraft.getInstance();
            var hand = mc.player.getMainHandItem();
            String id = String.valueOf(BuiltInRegistries.ITEM.getKey(hand.getItem()));
            if (editor.held()) return editor.id.equals(id);
            var block = mc.level.getBlockState(origin.get()).getBlock();
            return editor.id.equals(String.valueOf(BuiltInRegistries.BLOCK.getKey(block)))
                    && (editor == Editor.EMBARK || mc.level.getBlockEntity(origin.get()) != null)
                    && (editor.id.endsWith("_track") ? RailFixture.CROWBAR.equals(id) : hand.isEmpty());
        }

        private void use() {
            var mc = Minecraft.getInstance();
            if (editor.held()) mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            else mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, editor.id.endsWith("_track")
                    ? RailFixture.hit(mc, origin.get(), editor.id) : HostedInput.outlineHit(mc, origin.get()));
        }

        private boolean opened() {
            return shown(editor.screen);
        }

        private boolean closed() {
            var mc = Minecraft.getInstance();
            return active.get() == null && mc.player.containerMenu == mc.player.inventoryMenu;
        }

        private void save() {
            if (editor.held()) click(button(CommonComponents.GUI_DONE.getString()));
            else escape();
        }

        private void edit() {
            var mc = Minecraft.getInstance();
            Screen screen = (Screen) active.get();
            try {
                switch (editor) {
                    case TRAIN, CAPACITOR, LAUNCH, EMBARK, DELAY -> {
                        int initial = (int) value(mc.player, mc.level);
                        int increment = editor == Editor.CAPACITOR || editor == Editor.DELAY ? 20 : 1;
                        boolean down = editor == Editor.EMBARK && initial == 5;
                        expected = initial + (down ? -increment : increment);
                        click(button(down ? "-1" : "+1"));
                    }
                    case CONTROLLER -> {
                        Object aspect = value(mc.player, mc.level);
                        expected = invoke(aspect, "next");
                        click(screen.children().stream().filter(Button.class::isInstance).skip(1).findFirst().orElseThrow());
                    }
                    case ANALOG -> {
                        var controls = (Map<?, ?>) field(screen, "textFields");
                        key = controls.keySet().stream().filter(k -> controls.get(k) instanceof EditBox box
                                && box.visible && box.active && !box.getValue().equals("2-4")).findFirst().orElseThrow();
                        var bits = new BitSet();
                        bits.set(2, 5);
                        expected = bits;
                        replace((EditBox) controls.get(key), "2-4");
                    }
                    case RECEIVER -> {
                        var controls = (Map<?, ?>) field(screen, "signalAspectButtons");
                        key = controls.keySet().stream().filter(k -> controls.get(k) instanceof AbstractWidget w
                                && w.visible && w.active).findFirst().orElseThrow();
                        expected = !(boolean) value(mc.player, mc.level);
                        click(controls.get(key));
                    }
                    case MOTOR -> {
                        expected = !(boolean) value(mc.player, mc.level);
                        click(field(screen, "redstoneTriggeredButton"));
                    }
                    case MESSAGE, TICKET -> {
                        expected = "Quarry";
                        boolean ticket = editor == Editor.TICKET;
                        replace((EditBox) field(screen, ticket ? "editBoxDest" : "titleBox"), ticket ? ROUTE : "Quarry");
                    }
                    case BOOK -> {
                        expected = List.of(ROUTE);
                        CreativeInput.type(screen, ROUTE, CreativeInput.classic(version));
                        if (!expected.equals(field(screen, "pages")))
                            throw new IllegalStateException("Book did not accept text " + field(screen, "pages"));
                    }
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unable to edit " + editor, failure);
            }
        }

        private Object value(Player player, Level level) throws ReflectiveOperationException {
            if (editor.held()) {
                var stack = player.getMainHandItem();
                if (!editor.id.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem()))) || stack.getCount() != 1)
                    throw new IllegalStateException("Expected one " + editor.id);
                if (editor == Editor.BOOK) return pages(stack);
                return stack.getItem().getClass().getMethod("getDestination", ItemStack.class).invoke(null, stack);
            }
            var state = level.getBlockState(origin.get());
            if (!editor.id.equals(String.valueOf(BuiltInRegistries.BLOCK.getKey(state.getBlock()))))
                throw new IllegalStateException("Lost " + editor.id + " at " + origin.get());
            if (editor == Editor.EMBARK)
                return state.getBlock().getClass().getMethod("getRadius", BlockState.class).invoke(null, state);
            Object stored = invoke(level.getBlockEntity(origin.get()), editor.getter);
            return switch (editor) {
                case TRAIN, CAPACITOR, LAUNCH, DELAY -> ((Number) stored).intValue();
                case ANALOG -> ((Map<?, ?>) stored).get(key);
                case RECEIVER -> ((Set<?>) stored).contains(key);
                default -> stored;
            };
        }

        private void verify(Player player, Level level) {
            if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty())
                throw new IllegalStateException("Unexpected inventory owner or cursor in " + editor);
            try {
                Object actual = value(player, level);
                if (!expected.equals(actual))
                    throw new IllegalStateException(editor + " expected " + expected + ", found " + actual);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot verify " + editor, failure);
            }
        }
    }

    private Object pages(ItemStack stack) throws ReflectiveOperationException {
        if (version.equals("1.20.1")) {
            Object tag = invoke(stack, "getTag");
            var pages = tag.getClass().getMethod("getList", String.class, int.class).invoke(tag, "pages", 8);
            if (((List<?>) pages).size() != 1) throw new IllegalStateException("Wrong book pages " + pages);
            return List.of(pages.getClass().getMethod("getString", int.class).invoke(pages, 0));
        }
        var type = Class.forName("mods.railcraft.world.item.component.RailcraftDataComponents");
        var key = ((Supplier<?>) type.getField("ROUTING_TABLE_BOOK").get(null)).get();
        Object value = ItemStack.class.getMethod("get", Class.forName("net.minecraft.core.component.DataComponentType"))
                .invoke(stack, key);
        return invoke(value, "pages");
    }

    private boolean shown(String name) {
        var mc = Minecraft.getInstance();
        Object screen = active.get();
        return screen != null && screen.getClass().getName().equals("mods.railcraft.client.gui.screen." + name)
                && mc.player.containerMenu == mc.player.inventoryMenu;
    }

    private AbstractWidget button(String caption) {
        return ((Screen) active.get()).children().stream().filter(AbstractWidget.class::isInstance)
                .map(AbstractWidget.class::cast).filter(w -> w.active && w.visible && w.getMessage().getString().equals(caption))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing " + caption));
    }

    private void escape() {
        CreativeInput.tap((Screen) active.get(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    private void click(Object target) {
        var button = (AbstractWidget) target;
        if (!button.active || !button.visible) throw new IllegalStateException("Unavailable " + button.getMessage());
        HostedInput.click((Screen) active.get(), version,
                button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }

    private void replace(EditBox box, String text) {
        click(box);
        try {
            CreativeInput.replace((Screen) active.get(), box, text, CreativeInput.classic(version));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot type in Railcraft editor", failure);
        }
    }

    private static void text(Object screen, String name, String expected) {
        var value = ((EditBox) field(screen, name)).getValue();
        if (!value.equals(expected)) throw new IllegalStateException("Wrong " + name + " after reopening " + value);
    }

    private static Object field(Object owner, String name) {
        try {
            var field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Railcraft control " + name, failure);
        }
    }

    private static Object invoke(Object owner, String name) throws ReflectiveOperationException {
        return owner.getClass().getMethod(name).invoke(owner);
    }
}
