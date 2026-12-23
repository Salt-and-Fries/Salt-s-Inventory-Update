package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.AbstractContainerMenu;

import static com.salts_inventory_update.compat.nativewindows.FurnitureAppliance.ROOT;

public abstract class WorkshopWindow implements DesktopNativeTemplate<AbstractContainerMenu, WorkshopWindow.Controls> {
    private static final String SCREENS = ROOT + "client.gui.screen.";
    private static final String BENCH = SCREENS + "WorkbenchScreen";
    private static final String POST = SCREENS + "PostBoxScreen";
    // 1.21.11+ uses the same CycleButton class for the local filter and server search.
    private static final DesktopWindowBounds SEARCH = new DesktopWindowBounds(184, 62, 26, 16);
    private static final String SEND = ROOT + "client.gui.widget.IconButton";
    private final BiPredicate<DesktopInputContext<?, ?>, byte[]> send;

    WorkshopWindow(BiPredicate<DesktopInputContext<?, ?>, byte[]> send) {
        this.send = send;
    }

    @Override public Controls createState(DesktopWindowSetupContext<AbstractContainerMenu> c) {
        return new Controls(send);
    }

    @Override public DesktopWindowSurface surface(DesktopWindowContext<AbstractContainerMenu, Controls> c) {
        return new DesktopWindowSurface(DesktopSurfaceMode.SALT, new DesktopInsets(6, 20, 6, 6), true, List.of(),
            DesktopViewportPolicy.CLAMP);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Controls> c) {
        var view = c.nativeView();
        var screen = c.state().post;
        int responseWidth = screen != null && field(screen, "responseTranslationKey") instanceof String key
            ? c.minecraft().font.width(Component.translatable(key)) + 13 : 0;
        return layout(view, responseWidth);
    }

    static DesktopNativeLayout layout(DesktopNativeView view, int width) {
        if (view.screenType().equals(BENCH))
            return DesktopNativeLayout.builder().keep("workbench", new DesktopWindowBounds(6, 4, 204, 122), 0, 0).build();
        if (!view.screenType().equals(POST)) return NativeWindowPolish.machine(view);

        // Keep the letter and parcel together. Both attached controls keep their native pixel bounds.
        // The original multiline widget draws its 1024-character counter *below* the envelope.
        // Later releases explicitly disable decorations and no longer need the extra baseline.
        int height = view.widgets().stream().anyMatch(w -> w.type().equals(POST + "$1")) ? 72 : 66;
        var plan = DesktopNativeLayout.builder()
            .keep("parcel", new DesktopWindowBounds(112, 7, 164, height), 0, 0)
            .exterior("addresses", new DesktopWindowBounds(0, 0, 107, 172), -107, 0)
            .exterior("send", new DesktopWindowBounds(282, 18, 24, 26), 176, 31);
        if (width > 0) {
            plan.region(new DesktopNativeRegion("reply", new DesktopWindowBounds(140 - width / 2, -22, width, 22),
                88 - width / 2, height + 30, false, List.of(), true));
        }
        return plan.build();
    }

    protected final void receive(DesktopWindowContext<AbstractContainerMenu, Controls> c, byte[] data) {
        if (data.length == 0) return;
        if (c.model().getClass().getName().equals(ROOT + "inventory.WorkbenchMenu")) {
            c.state().supply(c.model(), data);
        } else if (c.model().getClass().getName().equals(ROOT + "inventory.PostBoxMenu")) {
            c.state().result(data);
        }
    }

    private static Object field(Object screen, String name) {
        try {
            var field = screen.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing furniture screen field " + name, failure);
        }
    }

    public static boolean editing(Object screen, Object focused) {
        return focused != null && screen.getClass().getName().equals(POST) && field(screen, "messageEditBox") == focused;
    }

    public static final class Controls {
        private final BiPredicate<DesktopInputContext<?, ?>, byte[]> send;
        private Int2IntOpenHashMap pending;
        private Object post;

        private Controls(BiPredicate<DesktopInputContext<?, ?>, byte[]> send) {
            this.send = send;
        }

        public boolean press(Object screen, DesktopNativeContext<?, ?> c, double x, double y, int button) {
            if (button != 0 || !(c instanceof DesktopInputContext<?, ?> input)) return false;
            var source = c.nativeSourceAt(x, y).orElse(null);
            if (source == null) return false;
            boolean bench = c.nativeView().screenType().equals(BENCH);
            if (bench && source.x() >= 46 && source.x() < 166 && source.y() >= 18 && source.y() < 106) {
                int index = (int) field(screen, "hoveredIndex");
                if (index >= 0 && (boolean) ForeignMenuAccess.invoke(c.model(), "isPowered")) {
                    if (input.sendMenuButton(index)) click(c);
                    return true;
                }
            }
            for (var widget : c.nativeView().widgets()) {
                if (!widget.visible() || !widget.active()
                        || !DesktopNativeRegion.contains(widget.bounds(), source.x(), source.y())) continue;
                if (bench && SEARCH.equals(widget.bounds())
                        && widget.type().equals(field(screen, "searchNeighboursButton").getClass().getName())) {
                    if (send.test(input, new byte[]{1})) click(c);
                    return true;
                }
                if (c.nativeView().screenType().equals(POST) && widget.type().equals(SEND)) {
                    var selected = field(screen, "selected");
                    if (selected == null) return true;
                    var address = (UUID) ForeignMenuAccess.invoke(selected, "getId");
                    var message = ((String) field(screen, "message")).getBytes(StandardCharsets.UTF_8);
                    var data = ByteBuffer.allocate(16 + message.length);
                    data.putLong(address.getMostSignificantBits()).putLong(address.getLeastSignificantBits()).put(message);
                    if (send.test(input, data.array())) {
                        post = screen;
                        click(c);
                        c.minecraft().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
                    }
                    return true;
                }
            }
            return false;
        }

        private static void click(DesktopNativeContext<?, ?> c) {
            c.minecraft().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        }

        private void supply(AbstractContainerMenu menu, byte[] data) {
            var bytes = ByteBuffer.wrap(data);
            int flags = bytes.get();
            if (flags < 0 || flags > 3 || bytes.remaining() % 8 != 0) return;
            if ((flags & WorkshopActions.FIRST) != 0) pending = new Int2IntOpenHashMap();
            if (pending == null) return;
            while (bytes.hasRemaining()) pending.put(bytes.getInt(), bytes.getInt());
            if ((flags & WorkshopActions.LAST) != 0) {
                ForeignMenuAccess.invoke(menu, "updateItemCounts", new Class<?>[]{Map.class}, pending);
                pending = null;
            }
        }

        private void result(byte[] data) {
            if (post == null || (data[0] != 0 && data[0] != 1)) return;
            boolean success = data[0] == 1;
            String text = new String(data, 1, data.length - 1, StandardCharsets.UTF_8);
            try {
                var result = Class.forName(ROOT + "mail.DeliveryResult")
                    .getConstructor(boolean.class, Optional.class)
                    .newInstance(success, text.isEmpty() ? Optional.empty() : Optional.of(text));
                if (success) ForeignMenuAccess.invoke(post, "clearMessage");
                ForeignMenuAccess.invoke(post, "showResponse", new Class<?>[]{result.getClass()}, result);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot display delivery result", failure);
            }
        }
    }
}
