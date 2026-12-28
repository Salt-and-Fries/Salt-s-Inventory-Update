package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Exercise publisher commands through Minecraft's chat field, including reversible HUD state. */
public record ModReports(String version, boolean fabric) {
    public void schedule(HostedSteps steps, Consumer<PackChat> query, Runnable inventory, Consumer<String> frame) {
        query.accept(report("ticks", "spark", "/spark tps", "TPS from last 5s"));
        query.accept(report("packets", "connectivity", "/connectivity packetsSummary", "Network packet summary of last "));
        if (!version.equals("1.21.11") && !(fabric && version.equals("1.20.1")))
            query.accept(report("days", "incontrol", "/incontrol days", "Current day is "));
        if (CreativeInput.classic(version) || (!fabric && version.equals("26.3"))) {
            query.accept(report("listen", "bwncr", "/bwncr listen", "Event Listening is now on"));
            query.accept(report("quiet", "bwncr", "/bwncr listen", "Event Listening is now off"));
        }
        if (!fabric) pause(steps, query, frame, true);
        inventory.run();
        if (!fabric) pause(steps, query, frame, false);
    }

    private PackChat report(String label, String mod, String command, String expected) {
        return new PackChat(version, "report-" + label, mod, command,
                message -> message.getString().contains(expected));
    }

    private void pause(HostedSteps steps, Consumer<PackChat> query, Consumer<String> frame, boolean pause) {
        String action = pause ? "pause" : "unpause";
        String name = pause ? "report-paused" : "report-resumed";
        // The packet changes the HUD independently of chat feedback.
        query.accept(new PackChat(version, "report-" + action, "simplebackups", "/simplebackups backup " + action, (Component) null));
        steps.add(name, () -> {}, () -> paused() == pause, () -> frame.accept(name), 10);
        // Forge 1.20.1 and NeoForge 1.21.1 draw this warning on the debug text event.
        if (CreativeInput.classic(version)) {
            steps.add(name + "-debug", ModReports::pressDebug, () -> debugVisible() && paused() == pause,
                    () -> frame.accept(name + "-debug"), 12);
            steps.add(name + "-hide", ModReports::pressDebug, () -> !debugVisible() && paused() == pause, () -> {}, 6);
        }
    }

    private static void pressDebug() {
        int f3 = InputConstants.getKey("key.keyboard.f3").getValue();
        try {
            try {
                HostedInput.hold(f3, true);
            } finally {
                HostedInput.hold(f3, false);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not press F3", failure);
        }
    }

    private boolean debugVisible() {
        var client = Minecraft.getInstance();
        if (version.equals("1.20.1")) return (boolean) WorkshopFixture.member(client.options, "renderDebug");
        return (boolean) WorkshopFixture.read(WorkshopFixture.read(client, "getDebugOverlay"), "showDebugScreen");
    }

    private static boolean paused() {
        try {
            return (boolean) Class.forName("de.melanx.simplebackups.client.ClientEventHandler")
                    .getMethod("isPaused").invoke(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the Simple Backups HUD state", failure);
        }
    }
}
