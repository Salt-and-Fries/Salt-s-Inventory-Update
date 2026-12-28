package org.siu.fixture;

import com.mojang.serialization.Lifecycle;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;

/** Exercise the transformed vanilla gate before the hosted fixture creates its disposable world. */
public final class WorldFlow {
    private WorldFlow() {}

    public static void confirm(Minecraft mc) {
        try {
            Class<?> owner = Class.forName("net.minecraft.client.gui.screens.worldselection.WorldOpenFlows");
            var confirm = owner.getDeclaredMethod("confirmWorldCreation", Minecraft.class, CreateWorldScreen.class,
                    Lifecycle.class, Runnable.class, boolean.class);
            confirm.setAccessible(true);
            for (var flags : new Lifecycle[] {Lifecycle.stable(), Lifecycle.experimental()}) {
                int[] calls = new int[1];
                Runnable proceed = () -> calls[0]++;
                confirm.invoke(null, mc, null, flags, proceed, false);
                if (calls[0] != 1) throw new IllegalStateException("Unexpected confirmation count for " + flags);
                System.out.println("WORLD_FLOW continuation " + flags + " exactly once");
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to exercise world confirmation", failure);
        }
    }

    public static void schedule(HostedSteps steps, String mcVersion, Supplier<Screen> screen,
                                Consumer<String> capture) {
        steps.add("world-tag-retained", () -> {}, () -> screen.get() == null
                && BuiltInRegistries.ITEM.wrapAsHolder(Items.APPLE).tags()
                    .anyMatch(tag -> tag.location().toString().equals("siu_fixture:partial"))
                && HudEvidence.received(HudEvidence.hud(Minecraft.getInstance(), mcVersion), null, message ->
                    message.getString().contains("It seems that some tags are a bit")
                    && message.getString().contains("cooked")), () -> {}, 5);
        steps.add("world-partial-tag", () -> PackChat.open(Minecraft.getInstance()),
                () -> screen.get() != null && screen.get().getClass().getName().equals("net.minecraft.client.gui.screens.ChatScreen"),
                () -> capture.accept("world-partial-tag"), 8);
        steps.add("world-tag-close", () -> screen.get().onClose(), () -> screen.get() == null, () -> {}, 5);
    }
}
