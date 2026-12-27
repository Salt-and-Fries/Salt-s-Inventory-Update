package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Style;

/** Follow the publisher's clickable award in chat. Do not submit its private command to the server. */
final class AdvancementLinks {
    private static final String ENTRY = "diamonds";
    private static final String ACTION = "advopen " + DiscoveryTabs.id(ENTRY);
    private final String version;
    private final Supplier<?> active;
    private Object hud, previous;

    AdvancementLinks(String version, Supplier<?> active) {
        this.version = version;
        this.active = active;
    }

    void schedule(KeyBindings.Steps steps, Consumer<String> capture) {
        var mc = Minecraft.getInstance();
        steps.add("settings-award", () -> {
            hud = HudEvidence.hud(mc, version);
            previous = HudEvidence.latest(hud);
            var server = mc.getSingleplayerServer();
            server.execute(() -> {
                var source = server.createCommandSourceStack().withSuppressedOutput();
                server.getCommands().performPrefixedCommand(source, "advancement revoke @a only " + DiscoveryTabs.id(ENTRY));
                server.getCommands().performPrefixedCommand(source, "advancement grant @a only " + DiscoveryTabs.id(ENTRY));
            });
        }, () -> HudEvidence.received(hud, previous, message -> message.<Boolean>visit((style, text) ->
                opensAward(style) ? Optional.of(true) : Optional.empty(), Style.EMPTY).orElse(false)), () -> {}, 5);
        steps.add("settings-announcement", () -> PackChat.open(mc), () -> active.get() instanceof ChatScreen,
                () -> capture.accept("settings-announcement"), 6);
        steps.add("settings-flash", () -> clickAward(mc, (Screen) active.get()), () -> {
            var progress = DiscoveryTabs.selectedProgress(active.get(), ENTRY);
            return progress != null && !progress.isDone();
        }, () -> {}, 2);
        // The publisher blinks between its two dummy progress values for 160 ticks.
        // Wait for the original completed progress object to return to the widget.
        steps.add("settings-advancement", () -> {}, () -> {
            var progress = DiscoveryTabs.selectedProgress(active.get(), ENTRY);
            return progress != null && progress.isDone() && restored(progress);
        }, () -> capture.accept("settings-advancement"), 5);
        steps.add("settings-tree-close", () -> CreativeInput.tap((Screen) active.get(), InputConstants.KEY_ESCAPE,
                CreativeInput.classic(version)), () -> active.get() == null, () -> {}, 6);
    }

    private boolean opensAward(Style style) {
        var event = style == null ? null : style.getClickEvent();
        if (event == null) return false;
        try {
            boolean classic = CreativeInput.classic(version);
            var type = event.getClass();
            var action = (Enum<?>) type.getMethod(classic ? "getAction" : "action").invoke(event);
            return action.name().equals("RUN_COMMAND")
                    && ACTION.equals(type.getMethod(classic ? "getValue" : "command").invoke(event));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the announcement action", failure);
        }
    }

    private void clickAward(Minecraft mc, Screen screen) {
        try {
            Object chat = hud.getClass().getMethod("getChat").invoke(hud);
            // The sender name has a different action. Hit-test the newest rendered
            // text itself, including wrapped lines, before dispatching a real click.
            for (int y = screen.height - 44; y >= screen.height - 71; y -= 9) {
                for (int x = 10; x < Math.min(320, screen.width); x += 18) {
                    Style style = CreativeInput.classic(version)
                            ? (Style) chat.getClass().getMethod("getClickedComponentStyleAt", double.class, double.class)
                                    .invoke(chat, (double) x, (double) y)
                            : chatStyle(mc, chat, screen.height, x, y);
                    if (opensAward(style)) {
                        HostedInput.click(screen, version, x, y);
                        return;
                    }
                }
            }
            throw new IllegalStateException("No visible award link " + ACTION);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate the rendered award link", failure);
        }
    }

    private Style chatStyle(Minecraft mc, Object chat, int height, int x, int y) throws ReflectiveOperationException {
        var collector = Class.forName("net.minecraft.client.gui.ActiveTextCollector");
        var finder = Class.forName(collector.getName() + "$ClickableStyleFinder");
        var display = Class.forName("net.minecraft.client.gui.components.ChatComponent$DisplayMode");
        var hit = finder.getConstructor(Font.class, int.class, int.class).newInstance(mc.font, x, y);
        var ticks = hud.getClass().getMethod("getGuiTicks").invoke(hud);
        chat.getClass().getMethod("captureClickableText", collector, int.class, int.class, display)
                .invoke(chat, hit, height, ticks, display.getField("FOREGROUND").get(null));
        return (Style) finder.getMethod("result").invoke(hit);
    }

    private static boolean restored(Object progress) {
        try {
            var handler = Class.forName("com.clickadv.event.ClientEventHandler");
            var flashing = handler.getDeclaredField("flashingEntry");
            var original = handler.getDeclaredField("progressInfo");
            flashing.setAccessible(true);
            original.setAccessible(true);
            return flashing.get(null) == null && original.get(null) == progress;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot verify the awarded advancement", failure);
        }
    }
}
