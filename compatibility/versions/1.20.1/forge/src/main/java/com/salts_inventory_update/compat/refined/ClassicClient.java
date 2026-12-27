package com.salts_inventory_update.compat.refined;

import com.salts_inventory_update.compat.SessionFragments;

import com.mojang.blaze3d.platform.InputConstants;
import com.refinedmods.refinedstorage.RSKeyBindings;
import com.refinedmods.refinedstorage.api.network.grid.GridType;
import com.refinedmods.refinedstorage.container.GridContainerMenu;
import com.refinedmods.refinedstorage.network.grid.GridClearMessage;
import com.refinedmods.refinedstorage.network.grid.GridCraftingPreviewResponseMessage;
import com.refinedmods.refinedstorage.network.grid.GridCraftingStartResponseMessage;
import com.refinedmods.refinedstorage.screen.CrafterManagerScreen;
import com.refinedmods.refinedstorage.screen.grid.CraftingSettingsScreen;
import com.refinedmods.refinedstorage.screen.grid.GridScreen;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.client.input.KeyEvent;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkDirection;

public final class ClassicClient {
    private static final ClassicScope<ClassicView> RECEIVING = new ClassicScope<>();

    private ClassicClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(mc -> CompatibilityRegistrations.register("refinedstorage", () ->
                DesktopClientApi.registerNativeMatcher(ResourceIds.of("salts_inventory_compat", "refined_classic"),
                        95, ClassicWindows.install(), lookup -> true, lookup -> new View())));
    }

    public static boolean send(Object message) {
        int id = ClassicPackets.actionId(message);
        if (id < 0) return false;
        var action = ClassicPackets.ACTIONS.get(id);
        return DesktopClientApi.sendNativePayload(action.owner(), ClassicWindows.ACTION, () -> action.encode(id, message));
    }

    public static ClassicView receiving() { return RECEIVING.current(); }

    public static ClassicView current() {
        var receiving = RECEIVING.current();
        if (receiving != null) return receiving;
        return DesktopClientApi.currentNativeMenu() instanceof ClassicView owner ? owner : null;
    }

    public static <T> boolean apply(Class<T> type, Consumer<T> callback) {
        var owner = RECEIVING.current();
        if (owner == null) return false;
        callback.accept(type.cast(owner.siu$classicScreen()));
        return true;
    }

    private static final class View implements DesktopNativeTemplate<AbstractContainerMenu, SessionFragments> {
        @Override public SessionFragments createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
            return new SessionFragments();
        }

        @Override public void closed(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
            context.state().clear();
        }

        @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu, SessionFragments> context, KeyEvent event) {
            if (!(context.model() instanceof ClassicView view)
                    || !(context instanceof DesktopNativeContext<?, ?> owner)) return false;
            var host = view.siu$classicScreen();
            var search = host instanceof GridScreen grid ? grid.getSearchField()
                    : host instanceof CrafterManagerScreen manager ? manager.getSearchField() : null;
            if (search == null || !search.visible || !search.active) return false;
            var key = InputConstants.getKey(event.key(), event.scancode());
            if (RSKeyBindings.FOCUS_SEARCH_BAR.isActiveAndMatches(key)) {
                return owner.runNativeAction(screen -> {
                    screen.keyPressed(event.key(), event.scancode(), event.modifiers());
                    screen.setFocused(search.isFocused() ? search : null);
                });
            }
            if (!(context.model() instanceof GridContainerMenu menu) || search.isFocused()
                    || !RSKeyBindings.CLEAR_GRID_CRAFTING_MATRIX.isActiveAndMatches(key)) return false;
            var type = menu.getGrid().getGridType();
            return (type == GridType.CRAFTING || type == GridType.PATTERN)
                    && owner.runNativeAction(screen -> send(new GridClearMessage()));
        }

        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
            var title = context.originalTitle();
            if (title.getContents() instanceof TranslatableContents key
                    && key.getKey().equals("gui.refinedstorage.interface") && !I18n.exists(key.getKey()))
                return Component.translatable("block.refinedstorage.interface");
            return title;
        }

        @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, SessionFragments> context, int index) {
            return context.nativeView().screenType().endsWith(".UpgradeScreen");
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, SessionFragments> context) {
            return ClassicLayout.compose(context.nativeView(),
                    context.model() instanceof GridContainerMenu grid ? grid.getGrid().getGridType() : null);
        }

        @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context,
                                            ResourceLocation channel, byte[] fragment) {
            if (!channel.equals(ClassicWindows.UPDATE)) return;
            var data = context.state().receive(fragment);
            if (data == null) return;
            var owner = (ClassicView) context.model();
            var screen = owner.siu$classicScreen();
            if (screen == null || screen.getMenu() != context.model()) throw new IllegalStateException("Missing RS screen");
            var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
            try {
                var update = ClassicPackets.UPDATES.get(buffer.readUnsignedByte());
                if (!update.owner().isInstance(context.model()))
                    throw new IllegalArgumentException("RS update for another menu");
                // A delayed response must not replace the desktop or another grid's dialog.
                if ((update.type() == GridCraftingPreviewResponseMessage.class
                        || update.type() == GridCraftingStartResponseMessage.class)
                        && (!(context.minecraft().screen instanceof CraftingSettingsScreen amount)
                        || amount.getParent() != screen || DesktopClientApi.currentNativeMenu() != context.model())) return;
                RECEIVING.with(owner, () -> update.receive(buffer, context.minecraft().getConnection().getConnection(),
                        NetworkDirection.PLAY_TO_CLIENT));
            } finally {
                buffer.release();
            }
        }
    }
}
