package org.siu.fixture;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;

/** Inspect real list entries with completed offline status responses, without connecting or authenticating. */
public final class ServerLobby {
    private final String version;
    private final boolean fabric;
    private final Supplier<Object> current;
    private final BiConsumer<String, Screen> capture;
    private JoinMultiplayerScreen lobby;
    private ServerSelectionList list;

    public ServerLobby(String version, boolean fabric, Supplier<Object> current, BiConsumer<String, Screen> capture) {
        this.version = version;
        this.fabric = fabric;
        this.current = current;
        this.capture = capture;
    }

    public void schedule(HostedSteps steps, Consumer<Screen> open, BiConsumer<Integer, Integer> pointer) {
        steps.add("lobby-list", () -> {
            lobby = new JoinMultiplayerScreen((TitleScreen) current.get());
            open.accept(lobby);
            populate(false);
            lobby.getServers().save();
        }, () -> current.get() == lobby && lobby.getServers().size() == 2, () -> {}, 12);
        hover(steps, "lobby-match", 0, pointer);
        hover(steps, "lobby-mismatch", 1, pointer);
        if (fabric || !version.equals("1.20.1")) {
            steps.add("lobby-auth", () -> {
                var widget = lobby.children().stream().filter(c -> c.getClass().getSimpleName().equals("AuthButtonWidget"))
                        .map(AbstractWidget.class::cast).findFirst().orElseThrow();
                HostedInput.click(lobby, version, widget.getX() + widget.getWidth() / 2., widget.getY() + widget.getHeight() / 2.);
            }, () -> current.get() instanceof Screen s && s.getClass().getSimpleName().equals("AuthMethodScreen"),
                    () -> capture.accept("lobby-auth", (Screen) current.get()), 12);
            steps.add("lobby-cancel", () -> {
                ((Screen) current.get()).onClose();
                // Newer Auth Me returns a fresh list, so require the saved entries to
                // reload before supplying the same offline ping responses.
                if (current.get() instanceof JoinMultiplayerScreen returned && returned != lobby) {
                    lobby = returned;
                    populate(true);
                }
            }, () -> current.get() == lobby && lobby.getServers().size() == 2,
                    () -> capture.accept("lobby-cancel", lobby), 10);
        }
        steps.add("lobby-return", () -> lobby.onClose(), () -> current.get() instanceof TitleScreen,
                () -> capture.accept("lobby-return", (Screen) current.get()), 12);
    }

    private void hover(HostedSteps steps, String name, int row, BiConsumer<Integer, Integer> pointer) {
        steps.add(name, () -> {
            try {
                var top = AbstractSelectionList.class.getDeclaredMethod("getRowTop", int.class);
                top.setAccessible(true);
                pointer.accept(list.getRowRight() - 9, (int) top.invoke(list, row) + 17);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot locate server row", failure);
            }
        }, () -> current.get() == lobby, () -> capture.accept(name, lobby), 18);
    }

    private void populate(boolean reloaded) {
        try {
            boolean legacy = version.equals("1.20.1");
            var ext = Class.forName("dev.wuffs.bcc." + (legacy ? "contract" : "data") + ".ServerDataExtension");
            var type = Class.forName("dev.wuffs.bcc.data.BetterStatus");
            var checker = Class.forName("dev.wuffs.bcc." + (!legacy ? "BetterCompatibilityChecker" : fabric ? "CommonClass" : "BCC"));
            Object local;
            Object other;
            if (legacy) {
                var holder = Class.forName("dev.wuffs.bcc.data.BetterStatusServerHolder");
                local = holder.getMethod("getStatus").invoke(holder.getField("INSTANCE").get(null));
                other = type.getConstructors()[0].newInstance(1, "Different pack", "2.0", 2, "release", false);
            } else {
                local = checker.getMethod("getBetterStatus").invoke(null);
                other = type.getConstructor(String.class, String.class, boolean.class).newInstance("Different pack", "2.0", false);
            }
            if (local == null) throw new IllegalStateException("No local pack identity");
            var compare = checker.getMethod("comparePingData", type);
            for (int i = 0; i < 2; i++) {
                Object response = i == 0 ? local : other;
                ServerData data = completed(i == 0 ? "Same pack" : "Different pack", legacy);
                ext.getMethod("setBetterData", type).invoke(data, response);
                Object received = ext.getMethod("getBetterData").invoke(data);
                if (!response.equals(received) || (boolean) compare.invoke(null, received) != (i == 0))
                    throw new IllegalStateException("Unexpected compatibility for " + response);
                if (reloaded) {
                    var saved = lobby.getServers().get(i);
                    if (!saved.name.equals(data.name) || !saved.ip.equals(data.ip))
                        throw new IllegalStateException("Server entry changed on account cancellation");
                    lobby.getServers().replace(i, data);
                } else {
                    lobby.getServers().add(data, false);
                }
            }
            list = (ServerSelectionList) WorkshopFixture.member(lobby, "serverSelectionList");
            list.updateOnlineServers(lobby.getServers());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot attach completed server responses", failure);
        }
    }

    private static ServerData completed(String label, boolean legacy) throws ReflectiveOperationException {
        ServerData data;
        String address = label.equals("Same pack") ? "127.0.0.1:1" : "127.0.0.1:2";
        if (legacy) {
            data = ServerData.class.getConstructor(String.class, String.class, boolean.class).newInstance(label, address, false);
            ServerData.class.getField("pinged").setBoolean(data, true);
        } else {
            var kind = Class.forName("net.minecraft.client.multiplayer.ServerData$Type");
            data = ServerData.class.getConstructor(String.class, String.class, kind)
                    .newInstance(label, address, kind.getField("OTHER").get(null));
            var state = Class.forName("net.minecraft.client.multiplayer.ServerData$State");
            ServerData.class.getMethod("setState", state).invoke(data, state.getField("SUCCESSFUL").get(null));
        }
        data.motd = Component.literal("Local compatibility sample");
        data.status = Component.literal("1/8");
        data.ping = 15;
        return data;
    }
}
