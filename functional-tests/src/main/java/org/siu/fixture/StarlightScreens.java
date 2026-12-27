package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Only the two 1.21.1 releases expose these screens. Drive their own controls. */
public enum StarlightScreens {
    TABLET("tablet", "book", "BookScreen"),
    EYE("eye", "seeking_eye", "SeekingEyeScreen");

    private static final String PACKAGE = "cn.leolezury.eternalstarlight.common.client.gui.screen.";
    private static final String MESSAGE = "message.eternal_starlight.gatekeeper_";
    public final String name;
    public final String item;
    private final String screen;

    StarlightScreens(String name, String item, String screen) {
        this.name = "starlight-" + name;
        this.item = "eternal_starlight:" + item;
        this.screen = screen;
    }

    public boolean ready(Object page, boolean entered) {
        if (page == null || !page.getClass().getName().equals(PACKAGE + screen)) return false;
        if (this == TABLET) return (int) read(page, "scrollProgress") == (entered ? 9 : 0);
        try {
            var animating = page.getClass().getDeclaredMethod("transitioning");
            animating.setAccessible(true);
            if ((boolean) animating.invoke(page)) return false;
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot inspect Seeking Eye animation", ex);
        }
        return ((Enum<?>) read(page, "state")).name().equals(entered ? "CATEGORY" : "MAIN")
                && (read(page, "currentCategory") != null) == entered
                && star(page, entered ? "SELECT_ENTRY" : "OPEN_CATEGORY") != null;
    }

    private static Object star(Object page, String action) {
        for (var star : (List<?>) read(page, "stars")) {
            if (((Enum<?>) read(star, "behavior")).name().equals(action) && (float) read(star, "alpha") >= .25f
                    && !(boolean) read(star, "removeAfterAnim")) return star;
        }
        return null;
    }

    public void navigate(Object page, boolean back) {
        var view = (Screen) page;
        if (this == TABLET) {
            if (back) CreativeInput.tap(view, InputConstants.KEY_UP, true);
            else HostedInput.scroll(view, "1.21.1", view.width / 2.0, view.height / 2.0, -1);
            return;
        }
        var target = star(page, back ? "BACK" : "OPEN_CATEGORY");
        if (target == null) throw new IllegalStateException("Missing Seeking Eye control");
        HostedInput.click(view, "1.21.1", (float) read(target, "x"), (float) read(target, "y"));
    }

    public static boolean dialogue(Object page, boolean permitted, boolean refused) {
        if (page == null || !page.getClass().getName().equals(PACKAGE + "GatekeeperDialogueScreen")
                || (boolean) read(page, "challenged") != permitted) return false;
        String message = Component.translatable(MESSAGE + (refused ? "deny_trade" : "intro")).getString();
        return ((Component) read(page, "currentText")).getString().equals(message)
                && (int) read(read(page, "text"), "tickCount") == message.length();
    }

    public static void choose(Object page, String choice) {
        var view = (Screen) page;
        var button = view.children().stream().filter(Button.class::isInstance).map(Button.class::cast)
                .filter(b -> b.getMessage().equals(Component.translatable(MESSAGE + choice)))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing Gatekeeper option " + choice));
        HostedInput.click(view, "1.21.1", button.getX() + button.getWidth() / 2.0, button.getY() + button.getHeight() / 2.0);
    }

    public static void unlock(ServerPlayer player, ServerLevel level, HostedMerchant trade) {
        var npc = level.getEntity(trade.id());
        if (npc == null || read(npc, "conversationTarget") != null || !trade.funded(player)
                || player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty())
            throw new IllegalStateException("Refused Gatekeeper trade changed the menu, payment or conversation owner");
        // The publisher checks this vanilla advancement on the next conversation.
        var server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(level)
                .withEntity(player).withSuppressedOutput(), "advancement grant @s only minecraft:end/kill_dragon");
        // The Gatekeeper gives the first newly permitted visitor a single challenge loot bag.
        trade.expectReward();
    }

    private static Object read(Object target, String name) {
        try {
            var field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot inspect " + name + " on " + target.getClass().getName(), ex);
        }
    }
}
