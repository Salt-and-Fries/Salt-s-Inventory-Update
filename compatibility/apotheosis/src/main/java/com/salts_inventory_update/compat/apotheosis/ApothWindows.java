package com.salts_inventory_update.compat.apotheosis;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import io.netty.buffer.Unpooled;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.EnchantmentMenu;

/** Preserve the original working panel and animated book. The engravings,
 * search boxes and rune arrays belong to the source screen. Only the frame,
 * title and player inventory are desktop controls. */
public abstract class ApothWindows implements DesktopNativeTemplate<AbstractContainerMenu, Void>,
        DesktopWindowDecoration<AbstractContainerMenu, Void> {
    private static final RegistrationSet<ApothMenus> FACTORIES = new RegistrationSet<>();
    private static final DesktopInsets INSETS = new DesktopInsets(7, 26, 7, 7);
    private static final DesktopChromeMetrics CHROME = new DesktopChromeMetrics(22, 7, 8, 11, 11, 3, 5, 6, 0);
    private static final DesktopWindowSurface SURFACE = new DesktopWindowSurface(
        DesktopSurfaceMode.SALT, INSETS, true, List.of(), DesktopViewportPolicy.CLAMP);
    private static final List<DesktopWindowBounds> SEARCH = List.of(new DesktopWindowBounds(16, 16, 110, 11));
    final ApothMenus route;

    ApothWindows(ApothMenus route) { this.route = route; }

    public static void initializeClient() { install(ApothMenus.APOTH); }
    public static void initializeEnchanting() { install(ApothMenus.ENCH); }

    private static void install(String mod) {
        for (var route : ApothMenus.routes(mod))
            NativeWindowPolish.installTemplate(mod, route.id(), () -> new ApothTemplate(route));
        DesktopClientApi.onClientStarted(client -> {
            ApothMenus.register(mod);
            DesktopEnvironment.registerIntegration(mod, () -> {
                for (var route : ApothMenus.routes(mod)) {
                    var type = NativeMenuSupport.type(route.id());
                    if (type == null || !route.position || !FACTORIES.add(route)) continue;
                    DesktopMenuFactories.register(type, (mc, player, id, bytes) ->
                        create(route, id, player.getInventory(), bytes));
                }
            });
        });
    }

    private static AbstractContainerMenu create(ApothMenus route, int id, Inventory inventory, byte[] bytes) {
        // Placebo's ordinary PosFactory accepts exactly one packed position.
        // Raven also sends the three initial user settings.
        if (bytes.length != (route == ApothMenus.RAVEN ? 20 : 8))
            throw new IllegalArgumentException("Unexpected " + route.id() + " opening data");
        var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
        try {
            Class<?> type = Class.forName(route.className());
            var pos = data.readBlockPos();
            if (route == ApothMenus.RAVEN)
                return (AbstractContainerMenu) type.getConstructor(int.class, Inventory.class, BlockPos.class,
                    int.class, int.class, int.class).newInstance(id, inventory, pos, data.readInt(), data.readInt(), data.readInt());
            return (AbstractContainerMenu) type.getConstructor(int.class, Inventory.class, BlockPos.class)
                .newInstance(id, inventory, pos);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing " + route.id() + " menu factory", failure);
        } finally {
            data.release();
        }
    }

    @Override public DesktopWindowSurface surface(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return SURFACE;
    }

    @Override public DesktopWindowDecoration<AbstractContainerMenu, Void> decoration(
            DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return this;
    }

    @Override public DesktopChromeMetrics metrics() { return CHROME; }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (route == ApothMenus.FLETCHING) return Component.translatable("block.minecraft.fletching_table");
        if (route == ApothMenus.RAVEN) return Component.translatable("block.apothic_enchanting.raven_enchanting_table");
        return context.originalTitle();
    }

    @Override public List<DesktopWindowBounds> textInputBounds(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return route == ApothMenus.GEM_CASE || route == ApothMenus.LIBRARY ? SEARCH : List.of();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        boolean info = route.table() && context.model() instanceof EnchantmentMenu menu && menu.getSlot(0).hasItem()
            && Arrays.stream(menu.enchantClue).allMatch(id -> id >= 0);
        return layout(route, context.fontWidth(title(context)), info);
    }

    static DesktopNativeLayout layout(ApothMenus route, int titleWidth, boolean info) {
        int content = route.bodyHeight > 0 ? 176 : route.table() ? 164 : 162;
        int width = Math.max(content, titleWidth + 47 - INSETS.horizontal());
        int offset = (width - content) / 2;
        var layout = DesktopNativeLayout.builder().canvas(width, route.bodyHeight > 0 ? route.bodyHeight :
            route.table() ? 93 : 60).scrollable(false);
        if (route.bodyHeight > 0) {
            layout.keep("workstation", new DesktopWindowBounds(0, 0, 176, route.bodyHeight), offset, 0);
            if (route == ApothMenus.GEM_CASE)
                layout.exterior("upgrade-materials", new DesktopWindowBounds(-65, 16, 65, 93), -65, INSETS.top() + 16);
        } else if (route.table()) {
            layout.keep("enchanting", new DesktopWindowBounds(7, 13, 163, 89), offset, 1);
            if (info) layout.exterior("information", new DesktopWindowBounds(145, -15, 27, 15),
                width + INSETS.horizontal() - 33, -15);
        } else {
            layout.keep("fletching", new DesktopWindowBounds(5, 14, 144, 58), offset + 9, 1);
        }
        return layout.build();
    }

    abstract void frame(DesktopRenderContext<AbstractContainerMenu, Void> context);
    abstract void control(DesktopRenderContext<AbstractContainerMenu, Void> context, int x, int y, int column, int row);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> context, List<DesktopControlState> controls) {
        frame(context);
        int right = context.windowX() + context.windowWidth() - 7;
        for (var state : controls) {
            int column = switch (state.control()) {
                case FOCUS -> 0;
                case CLOSE -> 2;
                case ELLIPSIS -> 3;
                case LOCK -> state.selected() ? 5 : 4;
                case PIN -> 6;
                case LINK -> 9;
                default -> -1;
            };
            if (column < 0) continue;
            var bounds = state.bounds();
            right = Math.min(right, bounds.x() - 7);
            int row = state.pressed() || state.selected() ? 2 : state.hovered() || state.keyboardFocused() ? 1 : 0;
            control(context, bounds.x(), bounds.y(), column, row);
        }
        int left = context.windowX() + 7;
        context.text(context.trimToWidth(title(context).getString(), Math.max(0, right - left)), left,
            context.windowY() + 8, route.bodyHeight > 0 ? 0xFFE7E1E8 : 0xFF404040, false);
    }

    final void receive(DesktopWindowContext<AbstractContainerMenu, Void> context, Object channel, byte[] data) {
        if (!(context instanceof DesktopNativeContext<?, ?> nativeContext)) return;
        Object packet = ApothNetwork.decode(context.minecraft().player, route, channel, data);
        if (packet == null) return;
        nativeContext.runNativeAction(screen -> {
            String name = packet.getClass().getName();
            if (name.equals(ApothNetwork.STATS)) {
                Object stats = ApothUpdates.field(packet, "stats");
                if (ApothNetwork.CLASSIC) {
                    try {
                        var field = context.model().getClass().getDeclaredField("stats");
                        field.setAccessible(true);
                        field.set(context.model(), stats);
                    } catch (ReflectiveOperationException error) {
                        throw new IllegalStateException("Missing Apotheosis table stats", error);
                    }
                } else ForeignMenuAccess.invoke(context.model(), "setStats", new Class<?>[]{stats.getClass()}, stats);
                ((Map<?, ?>) ApothUpdates.field(screen, "clues")).clear();
            } else if (name.equals(ApothNetwork.CLUE)) {
                ForeignMenuAccess.invoke(screen, "acceptClues", new Class<?>[]{int.class, List.class, boolean.class},
                    ApothUpdates.field(packet, "slot"), ApothUpdates.field(packet, "clues"), ApothUpdates.field(packet, "all"));
            } else if (name.equals(ApothNetwork.REROLL)) {
                // The original static receiver uses Minecraft.screen, which is the desktop here.
                ForeignMenuAccess.invoke(screen, "updateCachedState");
                var entries = (List<?>) ApothUpdates.field(screen, "currentItemAffixes");
                var selected = ApothUpdates.field(packet, "newAffix");
                for (int index = 0; index < entries.size(); index++) {
                    if (!selected.equals(ForeignMenuAccess.invoke(entries.get(index), "affix"))) continue;
                    ForeignMenuAccess.invoke(ApothUpdates.field(screen, "list"), "setSelected", new Class<?>[]{int.class}, index);
                    break;
                }
            }
        });
    }
}
