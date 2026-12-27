package org.siu.fixture;

import java.util.Locale;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Exercise FTB's real command predicates and chat decorators in a disposable single-player world. */
public final class FtbRanks {
    private static final String RANK = "siuwatcher";
    private String name;

    private static void command(MinecraftServer server, String arguments) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "ftbranks " + arguments);
    }

    public void setup(MinecraftServer server, ServerPlayer player) {
        name = player.getDisplayName().getString();
        verify(server, player, false);
        command(server, "create " + RANK + " 10000");
        for (String node : new String[]{"ftbranks.name_format &bWatcher {name}", "ftbranks.chat_text.color aqua",
                "ftbranks.chat_text.bold true", "command.me false"})
            command(server, "node add " + RANK + " " + node);
    }

    public static PackChat membership(String version, boolean assign) {
        String label = assign ? "rank-assign" : "rank-revoke";
        String verb = assign ? "add" : "remove";
        String reply = assign ? " added to rank " : " removed from rank ";
        // GameProfileArgument requires a player-only selector. The isolated player is nearest.
        return new PackChat(version, label, "ftbranks", "/ftbranks " + verb + " @p " + RANK, message -> {
            String text = message.getString().toLowerCase(Locale.ROOT);
            return text.contains(reply) && text.contains(RANK);
        });
    }

    public static PackChat message(String version, boolean active) {
        String label = active ? "rank-decorated" : "rank-ordinary";
        String text = active ? "Watcher report" : "Regular report";
        return new PackChat(version, label, "ftbranks", text, message -> styled(message, text, active));
    }

    private static boolean styled(Component message, String text, boolean active) {
        Optional<Boolean> result = message.visit((style, part) -> {
            if (!part.contains(text)) return Optional.empty();
            boolean aqua = style.getColor() != null && (style.getColor().getValue() & 0xffffff) == 0x55ffff;
            return Optional.of(style.isBold() == active && aqua == active);
        }, Style.EMPTY);
        return result.orElse(false);
    }

    private String observe(MinecraftServer server, ServerPlayer player, boolean active) {
        var action = server.getCommands().getDispatcher().getRoot().getChild("me");
        boolean permitted = action.canUse(player.createCommandSourceStack());
        String display = player.getDisplayName().getString();
        System.out.println("SIU_FTB_RANK active=" + active + " command.me=" + permitted + " name=" + display);
        if (permitted == active) throw new IllegalStateException("Expected /me allowed=" + !active);
        return display;
    }

    // FTB Ranks 26.1.2.5 caches ranks for one tick. NeoForge can retain the
    // preceding display name after the command, even after permissions update.
    public void refresh(MinecraftServer server, ServerPlayer player, boolean active) {
        String observed = observe(server, player, active);
        if (!observed.equals(name) && !observed.equals("Watcher " + name))
            throw new IllegalStateException("Unexpected unrefreshed name " + observed);
        System.out.println("SIU_FTB_RANK before-explicit-refresh=" + observed);
        try {
            player.getClass().getMethod("refreshDisplayName").invoke(player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot refresh NeoForge display name", failure);
        }
    }

    public void verify(MinecraftServer server, ServerPlayer player, boolean active) {
        String expected = active ? "Watcher " + name : name;
        if (!observe(server, player, active).equals(expected))
            throw new IllegalStateException("Expected display name " + expected);
    }

    public void cleanup(MinecraftServer server, ServerPlayer player) {
        verify(server, player, false);
        command(server, "delete " + RANK);
    }
}
