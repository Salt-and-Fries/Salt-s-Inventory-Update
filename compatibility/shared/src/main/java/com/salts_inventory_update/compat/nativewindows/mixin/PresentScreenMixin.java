package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"net.mehvahdjukaar.supplementaries.client.screens.PresentScreen",
                  "net.mehvahdjukaar.supplementaries.client.screens.TrappedPresentScreen"}, remap = false)
abstract class PresentScreenMixin implements DesktopNativeTextInput {
    @Unique private static final String siu$recipient = "net.mehvahdjukaar.supplementaries.client.screens.widgets.PlayerSuggestionBoxWidget";
    @Unique private static final String siu$description = "net.mehvahdjukaar.supplementaries.client.screens.widgets.MultiLineEditBoxWidget";

    // These two TextFieldHelper editors are not vanilla EditBox widgets.
    @Override public boolean desktopNativeTextInputFocused() {
        var focused = ((AbstractContainerScreen<?>) (Object) this).getFocused();
        if (focused == null) return false;
        String name = focused.getClass().getName();
        return (name.equals(siu$recipient) || name.equals(siu$description))
                && (boolean) ForeignMenuAccess.invoke(focused, "canConsumeInput");
    }

    @Inject(method = "pack", at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$seal(CallbackInfo ci) {
        var owner = (AbstractContainerScreen<?>) (Object) this;
        var menu = owner.getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        ci.cancel();
        if (!menu.getSlot(0).hasItem()) return;
        var channel = BuiltInRegistries.MENU.getKey(menu.getType());
        var data = new FriendlyByteBuf(Unpooled.buffer());
        try {
            if (channel.getPath().equals("present")) {
                data.writeUtf(siu$text(owner, siu$recipient), 256);
                data.writeUtf(siu$text(owner, siu$description), 256);
            }
            byte[] bytes = new byte[data.readableBytes()];
            data.readBytes(bytes);
            // Normal close is scoped by Core to the current desktop input owner.
            // The original clientSideCloseContainer would close the whole workspace.
            if (DesktopClientApi.routeNativePayload(owner, channel, bytes) == DesktopNativePayload.QUEUED)
                Minecraft.getInstance().player.closeContainer();
        } finally {
            data.release();
        }
    }

    @Unique private static String siu$text(AbstractContainerScreen<?> owner, String widget) {
        var field = owner.children().stream().filter(w -> w.getClass().getName().equals(widget))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing gift editor " + widget));
        return (String) ForeignMenuAccess.invoke(field, "getText");
    }
}
