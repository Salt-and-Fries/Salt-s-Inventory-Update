package org.siu.fixture;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;

/** Read only the messages and boss bars the active client actually received. */
final class HudEvidence {
    private HudEvidence() {}

    static Object hud(Minecraft mc, String version) {
        try {
            return version.equals("26.2") || version.equals("26.3")
                    ? mc.gui.getClass().getField("hud").get(mc.gui) : mc.gui;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect HUD", failure);
        }
    }

    static Map<?, ?> events(Object hud) {
        try {
            var overlay = hud.getClass().getMethod("getBossOverlay").invoke(hud);
            var field = BossHealthOverlay.class.getDeclaredField("events");
            field.setAccessible(true);
            return (Map<?, ?>) field.get(overlay);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the active boss overlay", failure);
        }
    }

    private static List<?> messages(Object hud) {
        try {
            var chat = hud.getClass().getMethod("getChat").invoke(hud);
            var messages = ChatComponent.class.getDeclaredField("allMessages");
            messages.setAccessible(true);
            return (List<?>) messages.get(chat);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot observe chat feedback", failure);
        }
    }

    static Object latest(Object hud) {
        var messages = messages(hud);
        return messages.isEmpty() ? null : messages.get(0);
    }

    static boolean received(Object hud, Object previous, String expected) {
        return received(hud, previous, message -> message.getString().equals(expected));
    }

    static boolean received(Object hud, Object previous, Predicate<Component> matches) {
        for (Object message : messages(hud)) {
            if (message == previous) break;
            try {
                var content = (Component) message.getClass().getMethod("content").invoke(message);
                if (matches.test(content)) return true;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read chat feedback", failure);
            }
        }
        return false;
    }
}
