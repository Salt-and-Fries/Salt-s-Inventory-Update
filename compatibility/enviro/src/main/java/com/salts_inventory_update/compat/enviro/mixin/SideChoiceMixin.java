package com.salts_inventory_update.compat.enviro.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.valoryk.vlib.core.obj.container.config.SidedConfigPacket;
import com.valoryk.vlib.core.obj.container.config.SidedConfigWL;
import com.valoryk.vlib.core.ui.client.VLContainerScreen;
import com.valoryk.vlib.core.ui.client.screen.element.container.base.BaseContainerElement;
import com.valoryk.vlib.core.ui.container.IVLTileContainer;
import com.salts_inventory_update.compat.enviro.EnviroMenus;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The normal screen commits on its tab and close keys. A hosted title-bar
 * close bypasses those keys, so commit each explicit edit to its live owner. */
@Pseudo
@Mixin(targets = "com.valoryk.vlib.core.ui.client.screen.element.sidemenu.sideconfig.SlotConfigElement", remap = false)
abstract class SideChoiceMixin {
    @Shadow protected SidedConfigWL config;

    @Inject(method = "mouseClickedResponse", at = @At("RETURN"))
    private void siu$commitDirection(CallbackInfo callback) {
        if (!(((BaseContainerElement) (Object) this).getScreen() instanceof VLContainerScreen<?> owner)
                || !(owner.getMenu() instanceof IVLTileContainer<?> menu) || menu.getTile() == null) return;
        var type = BuiltInRegistries.MENU.getKey(owner.getMenu().getType());
        if (type == null || !type.getNamespace().equals("envirocore")) return;
        var tag = new CompoundTag();
        tag.put(config.getName(), config.serializeNBT());
        var packet = new SidedConfigPacket(menu.getTile().getBlockPos(), tag);
        boolean indexed = !DesktopEnvironment.isModLoaded("neoforge");
        var sides = EnviroMenus.Control.SIDES;
        DesktopClientApi.routeNativePayload(owner, sides.channel(indexed), sides.encode(packet, indexed));
    }
}
