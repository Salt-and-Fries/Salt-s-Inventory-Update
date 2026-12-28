package org.siu.fixture;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** Create a point from the held map, select it on a fresh open, then enter the actual source portal. */
public record TempadTravel(String version, Supplier<Object> active, Consumer<Consumer<ServerPlayer>> server,
                           BooleanSupplier done, Consumer<String> capture, Steps steps) {
    public interface Steps {
        void add(String label, Runnable start, BooleanSupplier ready, Runnable verify, int ticks);
    }

    private static final String NAME = "base";
    private static final String MOD = "earth.terrarium.tempad.";

    private boolean legacy() { return version.equals("1.20.1"); }

    public void schedule() {
        Minecraft mc = Minecraft.getInstance();
        Trip trip = new Trip();
        Runnable open = () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        steps.add("tp-charge", () -> server.accept(trip::prepare),
                () -> done.getAsBoolean() && trip.funded(mc.player), () -> {}, 5);
        steps.add("tp-reopen", open, this::map, () -> {}, 9);
        steps.add("tp-create", () -> click(214, 20, -10, 16), this::editor, () -> capture.accept("tp-create"), 9);
        if (!legacy()) trip.colorPicker();
        steps.add("tp-name", () -> {
            click(115, 64, 44, 78);
            CreativeInput.type(screen(), NAME, true);
        }, () -> editor() && (legacy() || NAME.equals(read(read(screen(), "getTextState"), "getValue"))),
                () -> capture.accept("tp-name"), 5);
        steps.add("tp-submit", () -> click(155, 77, 74, 106), this::closed, () -> {}, 10);
        steps.add("tp-verify-save", () -> server.accept(trip::depart),
                () -> done.getAsBoolean() && trip.away(mc.player), () -> {}, 6);
        steps.add("tp-saved", open, this::map, () -> capture.accept("tp-saved"), 10);
        steps.add("tp-selected", () -> click(159, 36, 48, 56), trip::selected,
                () -> capture.accept("tp-selected"), 6);
        steps.add("tp-summon", () -> click(101, 117, 154, 105), this::closed, () -> {}, 12);
        steps.add("tp-enter", () -> server.accept(trip::enter),
                () -> done.getAsBoolean() && trip.arrived(mc.player), () -> {}, 8);
        steps.add("tp-returned", () -> server.accept(trip::verify),
                () -> done.getAsBoolean() && trip.arrived(mc.player) && closed(), () -> {}, 5);
        if (!legacy()) devices(mc, trip, open);
    }

    private void devices(Minecraft mc, Trip trip, Runnable open) {
        steps.add("tp-place-station", () -> server.accept(trip::placeStation),
                () -> done.getAsBoolean() && trip.placed(mc.level), () -> {}, 8);
        steps.add("tp-insert-device", () -> use(mc, trip.station),
                () -> closed() && mc.player.getMainHandItem().isEmpty(), () -> {}, 8);
        for (boolean reopen : List.of(false, true)) {
            String label = reopen ? "tp-station-reopened" : "tp-station";
            steps.add(label, () -> use(mc, trip.station.east()),
                    () -> screen() != null && screen().getClass().getSimpleName().equals("PortalSetupScreen")
                            && (!reopen || trip.chosen()), () -> capture.accept(label), 9);
            if (!reopen) steps.add("tp-station-select", () -> click(0, 0, 122, 54), trip::chosen,
                    () -> capture.accept("tp-station-select"), 6);
            steps.add(label + "-close", () -> screen().onClose(), this::closed, () -> {}, 8);
            steps.add(label + "-persist", () -> server.accept(trip::stationSaved), done, () -> {}, 4);
        }
        steps.add("tp-eject-device", () -> use(mc, trip.station), () -> trip.held(mc.player, trip.charged - trip.cost),
                () -> {}, 8);
        steps.add("tp-wallet-stock", () -> server.accept(trip::wallet),
                () -> done.getAsBoolean() && trip.card(mc.player), () -> {}, 7);
        steps.add("tp-wallet-map", open, this::map, () -> capture.accept("tp-wallet-map"), 8);
        steps.add("tp-wallet-find", () -> {
            click(0, 0, 44, 28);
            CreativeInput.type(screen(), "depot", true);
        }, () -> map() && "depot".equals(read(read(screen(), "getSearch"), "get")),
                () -> capture.accept("tp-wallet-find"), 7);
        steps.add("tp-wallet-select", () -> click(0, 0, 48, 56), trip::walletSelected,
                () -> capture.accept("tp-wallet-select"), 7);
        steps.add("tp-wallet-summon", () -> click(0, 0, 154, 105), this::closed, () -> {}, 12);
        steps.add("tp-wallet-enter", () -> server.accept(trip::enter),
                () -> done.getAsBoolean() && trip.arrived(mc.player) && trip.card(mc.player), () -> {}, 8);
        steps.add("tp-wallet-destination", () -> server.accept(player -> {
            if (!trip.arrived(player) || !trip.card(player) || player.containerMenu != player.inventoryMenu)
                throw new IllegalStateException("Wallet destination, payment or card lost at " + player.position());
        }), () -> done.getAsBoolean() && closed(), () -> {}, 4);
    }

    private static void use(Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.outlineHit(mc, pos));
    }

    private Screen screen() { return (Screen) active.get(); }

    private boolean map() {
        return screen() != null && screen().getClass().getSimpleName()
                .equals(legacy() ? "ConsolidatedScreen" : "TeleportScreen");
    }

    private boolean closed() {
        var player = Minecraft.getInstance().player;
        return screen() == null && player.containerMenu == player.inventoryMenu;
    }

    private boolean editor() {
        if (!legacy()) return screen() != null && screen().getClass().getSimpleName().equals("NewLocationScreen");
        return map() && ((List<?>) read(screen(), "temporaryWidgets")).stream()
                .anyMatch(w -> w.getClass().getSimpleName().equals("NewLocationModal") && (boolean) read(w, "isVisible"));
    }

    private Object selection() {
        Object location;
        if (!legacy()) {
            Object selection = read(screen(), "getSelected");
            location = selection == null ? null : read(selection, "getThird");
        } else try {
            var field = screen().getClass().getDeclaredField("selectedLocation");
            field.setAccessible(true);
            location = field.get(screen());
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing TemPad selected location", error);
        }
        return location;
    }

    private void click(int oldX, int oldY, int x, int y) {
        Screen screen = screen();
        int px = legacy() ? (screen.width - 249) / 2 + oldX : (int) read(screen, "getLocalLeft") + x;
        int py = legacy() ? (screen.height - 138) / 2 + oldY : (int) read(screen, "getLocalTop") + y;
        HostedInput.click(screen, version, px, py);
    }

    private boolean named(Object point) {
        Object name = read(point, "getName");
        return NAME.equals(legacy() ? name : ((Component) name).getString());
    }

    private static Object read(Object owner, String method) {
        try {
            return owner.getClass().getMethod(method).invoke(owner);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing TemPad " + method, error);
        }
    }

    private static Object chronons(ItemStack item) {
        try {
            return Class.forName(MOD + "api.tva_device.ChrononHandlerKt")
                    .getMethod("getChronons", ItemStack.class).invoke(null, item);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing TemPad chronon handler", error);
        }
    }

    private final class Trip {
        private Vec3 base;
        private ItemStack device;
        private int charged;
        private int cost;
        private BlockPos station;
        private UUID saved;
        private int walletSlot;
        private int color;

        void colorPicker() {
            var player = Minecraft.getInstance().player;
            steps.add("tp-palette", () -> {
                editorScreen = screen();
                editorMenu = player.containerMenu;
                color = editorColor();
                click(0, 0, 12, 52);
            }, this::palette, () -> capture.accept("tp-palette"), 6);
            steps.add("tp-hue", () -> {
                var hue = screen().children().stream().filter(w -> w.getClass().getSimpleName().equals("HueSelector"))
                        .map(AbstractWidget.class::cast).findFirst().orElseThrow();
                HostedInput.click(screen(), version, hue.getX() + hue.getWidth() / 2, hue.getY() + hue.getHeight() / 2);
            }, () -> palette() && editorColor() != color, () -> {
                color = editorColor();
                capture.accept("tp-hue");
            }, 5);
            steps.add("tp-tinted", () -> HostedInput.click(screen(), version, 2, 2),
                    () -> screen() == editorScreen && editor() && player.containerMenu == editorMenu && editorColor() == color,
                    () -> capture.accept("tp-tinted"), 5);
        }

        private Screen editorScreen;
        private net.minecraft.world.inventory.AbstractContainerMenu editorMenu;

        private boolean palette() {
            return screen() != null && screen().getClass().getName().equals(
                    "earth.terrarium.olympus.client.components.color.ColorPickerOverlay")
                    && Minecraft.getInstance().player.containerMenu == editorMenu;
        }

        private int editorColor() {
            return rgb(read(read(editorScreen, "getCurrentColor"), "getValue"));
        }

        private int rgb(Object value) { return (int) read(value, "getValue") & 0xffffff; }

        private boolean selected() {
            Object point = selection();
            return point != null && named(point) && (legacy() || rgb(read(point, "getColor")) == color);
        }

        void prepare(ServerPlayer player) {
            device = player.getMainHandItem().copy();
            if (device.isEmpty()) throw new IllegalStateException("Lost held TemPad");
            if (legacy()) return;
            try {
                var source = chronons(player.getMainHandItem());
                int capacity = (int) read(source, "getMaxPower");
                var action = Class.forName(MOD + "api.ActionType");
                source.getClass().getMethod("insert", int.class, action)
                        .invoke(source, capacity, action.getField("Execute").get(null));
                charged = (int) read(source, "getPower");
                cost = Class.forName(MOD + "common.config.CommonConfig$TimeDoor").getField("costPerDoor").getInt(null);
                if (charged != capacity || cost <= 0 || cost > charged)
                    throw new IllegalStateException("Unexpected TemPad charge " + charged + "/" + capacity + " cost " + cost);
                player.inventoryMenu.broadcastFullState();
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot charge held TemPad", error);
            }
        }

        boolean funded(Player player) { return held(player, charged); }

        private boolean held(Player player, int expected) {
            var stack = player.getMainHandItem();
            return stack.is(device.getItem()) && stack.getCount() == 1 && player.containerMenu.getCarried().isEmpty()
                    && (legacy() || (int) read(chronons(stack), "getPower") == expected);
        }

        private void checkSaved(ServerPlayer player) {
            try {
                Map<?, ?> points;
                if (legacy()) {
                    points = (Map<?, ?>) Class.forName("me.codexadrian.tempad.common.data.TempadLocationHandler")
                            .getMethod("getLocations", Level.class, UUID.class).invoke(null, player.level(), player.getUUID());
                } else {
                    var storage = Class.forName(MOD + "common.location_handlers.DefaultLocationHandler")
                            .getConstructor(GameProfile.class).newInstance(player.getGameProfile());
                    points = (Map<?, ?>) read(storage, "getLocations");
                }
                if (points.size() != 1) throw new IllegalStateException("Expected one saved point, got " + points);
                Object point = points.values().iterator().next();
                UUID id = (UUID) points.keySet().iterator().next();
                if (saved == null) saved = id;
                if (!saved.equals(id)) throw new IllegalStateException("TemPad point changed identity");
                boolean matches = legacy() ? read(point, "getBlockPos").equals(BlockPos.containing(base.x, Math.ceil(base.y), base.z))
                        : read(point, "getPos").equals(base);
                if (!legacy() && rgb(read(point, "getColor")) != color)
                    throw new IllegalStateException("Saved TemPad color differs from the Olympus selection");
                if (!matches || !named(point) || !player.level().dimension().equals(read(point, legacy() ? "getLevelKey" : "getDimension")))
                    throw new IllegalStateException("Incorrect saved point " + point + " at " + base);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Missing saved TemPad points", error);
            }
        }

        void placeStation(ServerPlayer player) {
            var blocks = BuiltInRegistries.BLOCK;
            Block block = blocks.stream().filter(b -> "tempad:workstation".equals(String.valueOf(blocks.getKey(b))))
                    .findFirst().orElseThrow();
            station = player.blockPosition().north(2);
            var state = block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
            var level = player.level();
            if (!level.isEmptyBlock(station) || !level.isEmptyBlock(station.east()) || !level.setBlockAndUpdate(station, state))
                throw new IllegalStateException("No space for TemPad workstation at " + station);
            block.setPlacedBy(level, station, state, player, new ItemStack(block.asItem()));
            if (!placed(level)) throw new IllegalStateException("Workstation is missing one of its two halves");
        }

        boolean placed(Level level) {
            return level.getBlockEntity(station) != null && "tempad:workstation_child".equals(
                    String.valueOf(BuiltInRegistries.BLOCK.getKey(level.getBlockState(station.east()).getBlock())));
        }

        boolean chosen() {
            try {
                var field = screen().getClass().getDeclaredField("selected");
                field.setAccessible(true);
                var selection = field.get(screen());
                return selection != null && saved.equals(read(selection, "getSecond"));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing Portal Setup selection", failure);
            }
        }

        private ItemStack stored(Object handler) throws ReflectiveOperationException {
            return (ItemStack) handler.getClass().getMethod("getStackInSlot", int.class).invoke(handler, 0);
        }

        private Object component(ItemStack stack, String name) throws ReflectiveOperationException {
            return Class.forName(MOD + "common.registries.ModComponentsKt")
                    .getMethod(name, Class.forName("net.neoforged.neoforge.common.MutableDataComponentHolder"))
                    .invoke(null, stack);
        }

        void stationSaved(ServerPlayer player) {
            try {
                var inventory = read(player.level().getBlockEntity(station), "getInventory");
                var stack = stored(inventory);
                var target = component(stack, "getSelectedPos");
                if (!player.getMainHandItem().isEmpty() || !stack.is(device.getItem())
                        || target == null || !saved.equals(read(target, "getId")))
                    throw new IllegalStateException("Workstation did not keep the selected location");
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect workstation contents", error);
            }
        }

        private static Item item(String id) {
            var items = BuiltInRegistries.ITEM;
            return items.stream().filter(i -> id.equals(String.valueOf(items.getKey(i)))).findFirst().orElseThrow();
        }

        private static Object cards(ItemStack wallet) throws ReflectiveOperationException {
            return Class.forName(MOD + "common.items.WalletItemKt").getMethod("getItems", ItemStack.class).invoke(null, wallet);
        }

        void wallet(ServerPlayer player) {
            try {
                if (!stored(read(player.level().getBlockEntity(station), "getInventory")).isEmpty())
                    throw new IllegalStateException("Device remained in workstation after pickup");
                charged -= cost;
                if (!funded(player) || charged < cost) throw new IllegalStateException("Unexpected remaining device power");
                // A separate point forces travel through the wallet handler instead of the saved map point.
                base = base.add(0, 0, 10);
                var wallet = new ItemStack(item("tempad:card_wallet"));
                var card = TempadFixture.program(new ItemStack(item(TempadFixture.CARD)), "depot", base);
                var contents = cards(wallet);
                var rest = (ItemStack) contents.getClass().getMethod("insertItem", ItemStack.class, boolean.class)
                        .invoke(contents, card, false);
                if (!rest.isEmpty()) throw new IllegalStateException("Wallet rejected programmed card");
                for (walletSlot = 9; walletSlot < 36 && !player.getInventory().getItem(walletSlot).isEmpty(); walletSlot++) {}
                if (walletSlot == 36) throw new IllegalStateException("No room for card wallet");
                player.getInventory().setItem(walletSlot, wallet);
                player.inventoryMenu.broadcastFullState();
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot prepare card wallet", error);
            }
        }

        boolean card(Player player) {
            var wallet = player.getInventory().getItem(walletSlot);
            if (wallet.isEmpty()) return false;
            try {
                var card = stored(cards(wallet));
                if (card.isEmpty()) return false;
                var target = component(card, "getPortalTarget");
                return target != null && base.equals(read(read(target, "getLocation"), "getPos"));
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect the programmed card", error);
            }
        }

        boolean walletSelected() {
            var selected = read(screen(), "getSelected");
            return selected != null && "tempad:wallet".equals(String.valueOf(read(selected, "getFirst")))
                    && base.equals(read(read(selected, "getThird"), "getPos"));
        }

        void depart(ServerPlayer player) {
            base = player.position();
            checkSaved(player);
            if (!funded(player)) throw new IllegalStateException("Saving a point changed the device");
            player.teleportTo(base.x + 10, base.y, base.z);
        }

        boolean away(Player player) {
            return player.position().distanceToSqr(base.add(10, 0, 0)) < 1 && funded(player);
        }

        void enter(ServerPlayer player) {
            String type = (legacy() ? "me.codexadrian.tempad." : MOD) + "common.entity.TimedoorEntity";
            var doors = player.level().getEntitiesOfClass(Entity.class, player.getBoundingBox().inflate(5),
                    e -> e.getClass().getName().equals(type) && player.getUUID().equals(read(e, "getOwner")));
            if (doors.size() != 1 || !held(player, charged - cost))
                throw new IllegalStateException("Expected one funded source timedoor, got " + doors);
            var door = doors.get(0);
            if (door.position().distanceToSqr(base) < 36) throw new IllegalStateException("Source door too close to base");
            // Step into the entry. TemPad alone resolves and moves the player to the destination.
            player.teleportTo(door.getX(), door.getY(), door.getZ());
        }

        boolean arrived(Player player) {
            return player.position().distanceToSqr(base) < 4 && held(player, charged - cost);
        }

        void verify(ServerPlayer player) {
            checkSaved(player);
            if (!arrived(player) || player.containerMenu != player.inventoryMenu)
                throw new IllegalStateException("Unexpected TemPad destination or inventory at " + player.position());
        }
    }
}
