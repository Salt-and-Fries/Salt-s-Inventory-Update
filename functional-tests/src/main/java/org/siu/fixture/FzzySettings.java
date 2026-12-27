package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

/** Fzzy's real client commands. Only the two single-setting consumer scopes belong to QA. */
public final class FzzySettings {
    private static final String ROOT = "me.fzzyhmstrs.fzzy_config.";
    // Fabric resolves the root caption from the owning mod's loader metadata.
    private final String owner;
    private final String version;
    private final Supplier<?> active;
    private final Minecraft mc = Minecraft.getInstance();
    private Language before;

    public FzzySettings(String version, String owner, Supplier<?> active) {
        this.version = version;
        this.owner = owner;
        this.active = active;
    }

    public void schedule(HostedSteps steps, Consumer<String> capture, BooleanSupplier overlayClear) {
        steps.add("fzzy-register", () -> {
            register("inventory");
            register("overlay");
        }, () -> active.get() == null, () -> {}, 4);
        command(steps, capture, "fzzy-configure", "/configure " + owner, "fzzy-root", () -> open(owner));
        steps.add("fzzy-root-close", this::escape, () -> active.get() == null, () -> {}, 6);
        command(steps, capture, "fzzy-subscope", "/configure " + owner + " overlay", "fzzy-detail",
                () -> open(owner + ".overlay"));
        steps.add("fzzy-detail-close", this::escape, () -> active.get() == null, () -> {}, 6);
        command(steps, capture, "fzzy-reload", "/fzzy_config_reload_resources", "fzzy-reloaded",
                () -> active.get() == null && Language.getInstance() != before && overlayClear.getAsBoolean());
    }

    private void command(HostedSteps steps, Consumer<String> capture, String label,
                         String text, String result, BooleanSupplier ready) {
        var chat = new PackChat(version, label, "fzzy_config", text, (Component) null);
        steps.add(label + "-chat", () -> PackChat.open(mc), () -> chat.ready(active.get(), false), () -> {}, 5);
        steps.add(label, () -> chat.type(active.get()), () -> chat.ready(active.get(), true),
                () -> capture.accept(label), 8);
        steps.add(result, () -> {
            before = Language.getInstance();
            chat.submit(mc, active.get());
        }, ready, () -> {
            if (active.get() != null) capture.accept(result);
        }, 10);
    }

    private void escape() {
        CreativeInput.tap((Screen) active.get(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    private boolean open(String scope) {
        if (active.get() == null || !active.get().getClass().getName().equals(ROOT + "screen.internal.ConfigScreen"))
            return false;
        try {
            return (boolean) Class.forName(ROOT + "api.ConfigApiJava").getMethod("isScreenOpen", String.class)
                    .invoke(null, scope);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot verify Fzzy scope " + scope, failure);
        }
    }

    private void register(String path) {
        try {
            var api = Class.forName(ROOT + "api.ConfigApiJava");
            var type = Class.forName(ROOT + "api.RegisterType");
            var config = Class.forName(ROOT + "config.Config");
            var key = Class.forName("net.minecraft.resources."
                    + (CreativeInput.classic(version) ? "ResourceLocation" : "Identifier"));
            var id = version.equals("1.20.1") ? key.getConstructor(String.class, String.class).newInstance(owner, path)
                    : key.getMethod("fromNamespaceAndPath", String.class, String.class).invoke(null, owner, path);
            var scopeId = config.getConstructor(key).newInstance(id);
            var constructor = Class.forName("org.siu.fixture.FzzyPreferences").getConstructor(config);
            Supplier<Object> factory = () -> {
                try { return constructor.newInstance(scopeId); }
                catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot create Fzzy config", failure); }
            };
            Object client = type.getField("CLIENT").get(null);
            var loaded = api.getMethod("isConfigLoaded", String.class, type);
            String scope = owner + "." + path;
            // Fzzy's String overload looks up the config owning a member. It tries
            // only prefixes before a dot, so a bare scope tests the namespace alone.
            String member = scope + ".visible";
            if ((boolean) loaded.invoke(null, member, client)) throw new IllegalStateException("Scope already in use " + scope);
            // First launch needs Fzzy's read-or-create step before its file watcher registers.
            Object created = api.getMethod("registerAndLoadConfig", Supplier.class, type).invoke(null, factory, client);
            if (!id.equals(config.getMethod("getId").invoke(created)) || !(boolean) loaded.invoke(null, member, client)
                    || (boolean) loaded.invoke(null, member, type.getField("SERVER").get(null)))
                throw new IllegalStateException("Expected a client-only Fzzy config " + scope);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot register the Fzzy client provider", failure);
        }
    }
}
