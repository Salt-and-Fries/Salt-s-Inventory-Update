package org.siu.fixture;

import java.util.function.Consumer;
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
