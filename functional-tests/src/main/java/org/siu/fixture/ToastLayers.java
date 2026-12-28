package org.siu.fixture;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.network.chat.Component;

/** Exercise the installed toast manager and its real config without persisting changes. */
public final class ToastLayers {
    private final String version;
    private Object manager, setting, type, original;
    private SystemToast current;

    public ToastLayers(String version) { this.version = version; }

    public void schedule(HostedSteps steps, Runnable open, BooleanSupplier opened, Runnable close,
                         BooleanSupplier returned, Consumer<String> capture) {
        steps.add("notice-blocked", () -> {
            initialize();
            notification(true);
        }, () -> returned.getAsBoolean() && visible() == null, () -> capture.accept("notice-blocked"), 12);
        steps.add("notice-world", () -> notification(false), () -> visible() == current && returned.getAsBoolean(),
                () -> capture.accept("notice-world"), 18);
        steps.add("notice-open", () -> { clear(); open.run(); }, opened, () -> {}, 8);
        steps.add("notice-inventory", () -> notification(false), () -> opened.getAsBoolean() && visible() == current,
                () -> capture.accept("notice-inventory"), 18);
        steps.add("notice-cleared", this::clear, () -> opened.getAsBoolean() && visible() == null,
                () -> capture.accept("notice-cleared"), 8);
        steps.add("notice-return", close, () -> returned.getAsBoolean() && visible() == null
                && original.equals(WorkshopFixture.read(setting, "get")), () -> {}, 6);
    }

    private void initialize() {
        try {
            boolean modern = version.equals("26.1.2");
            manager = WorkshopFixture.read(Minecraft.getInstance(), modern ? "getToastManager" : "getToasts");
            String expected = modern ? "BetterToastManager" : "BetterToastComponent";
            if (!manager.getClass().getName().equals("dev.shadowsoffire.toastcontrol." + expected))
                throw new IllegalStateException("Toast Control manager not installed " + manager.getClass());
            var cfg = Class.forName("dev.shadowsoffire.toastcontrol.ToastConfig");
            setting = cfg.getField("system").get(cfg.getField("INSTANCE").get(null));
            original = WorkshopFixture.read(setting, "get");
            String key = version.equals("1.20.1") ? "SystemToastIds" : "SystemToastId";
            type = Class.forName(SystemToast.class.getName() + "$" + key).getField("PERIODIC_NOTIFICATION").get(null);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Toast Control setup failed", e); }
    }

    private void clear() { WorkshopFixture.read(manager, "clear"); }

    private void notification(boolean blocked) {
        clear();
        try {
            var setter = setting.getClass().getMethod("set", Object.class);
            setter.invoke(setting, blocked);
            try {
                current = SystemToast.class.getConstructor(type.getClass(), Component.class, Component.class)
                        .newInstance(type, Component.literal("Inventory reminder"), Component.literal("Restock torches"));
                manager.getClass().getMethod("addToast", Toast.class).invoke(manager, current);
                if (blocked ? visible() != null : visible() != current)
                    throw new IllegalStateException("Unexpected toast admission with blocking " + blocked);
            } finally {
                setter.invoke(setting, original);
            }
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Toast Control dispatch failed", e); }
    }

    private Object visible() {
        try {
            return manager.getClass().getMethod("getToast", Class.class, Object.class).invoke(manager, SystemToast.class, type);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot read active toast", e); }
    }
}
