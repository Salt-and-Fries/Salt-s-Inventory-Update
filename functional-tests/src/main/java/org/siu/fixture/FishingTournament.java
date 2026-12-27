package org.siu.fixture;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

/** The tournament journal has no slots. Use its own page origin and publisher button packets. */
public final class FishingTournament {
    public enum Action {
        EXTEND("fish-duration", 114, 91),
        START("fish-active", 121, 200),
        CANCEL("fish-reset", 121, 200);

        public final String frame;
        private final int x;
        private final int y;

        Action(String frame, int x, int y) {
            this.frame = frame;
            this.x = x;
            this.y = y;
        }
    }

    private static final String SCREEN = "com.wdiscute.starcatcher.tournament.StandScreen";
    private UUID original;
    private long duration;

    private static Object read(Object owner, String field) {
        try {
            var property = owner.getClass().getDeclaredField(field);
            property.setAccessible(true);
            return property.get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Starcatcher tournament field " + field, failure);
        }
    }

    public void click(Object screen, String version, Action action) {
        if (!(screen instanceof Screen page) || !SCREEN.equals(page.getClass().getName()))
            throw new IllegalStateException("Expected the original tournament journal");
        if (action == Action.EXTEND) {
            Object tournament = read(page, "currentTournament");
            original = (UUID) read(tournament, "tournamentUUID");
            duration = (long) read(tournament, "durationInTicks");
        }
        HostedInput.click(page, version, (int) read(page, "uiX") + action.x, (int) read(page, "uiY") + action.y);
    }

    public boolean displayed(Object screen, Player player, Action action) {
        return screen != null && SCREEN.equals(screen.getClass().getName())
                && matches(read(screen, "currentTournament"), player, action);
    }

    public boolean confirmed(Player player, Action action) {
        return player.containerMenu != player.inventoryMenu && player.containerMenu.slots.isEmpty()
                && matches(read(read(player.containerMenu, "sbe"), "tournament"), player, action);
    }

    private boolean matches(Object tournament, Player player, Action action) {
        if (tournament == null || !player.getUUID().equals(read(tournament, "owner"))) return false;
        boolean reset = action == Action.CANCEL;
        return ((Enum<?>) read(tournament, "status")).name().equals(action == Action.START ? "ACTIVE" : "PREPARING")
                && original.equals(read(tournament, "tournamentUUID")) != reset
                && (long) read(tournament, "durationInTicks") == duration + (reset ? 0 : 1200)
                && player.containerMenu.getCarried().isEmpty();
    }
}
