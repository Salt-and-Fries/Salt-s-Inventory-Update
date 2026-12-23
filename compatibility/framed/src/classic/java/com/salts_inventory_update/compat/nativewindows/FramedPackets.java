package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import xfacthd.framedblocks.common.crafting.FramingSawRecipe;
import xfacthd.framedblocks.common.menu.FramingSawWithEncoderMenu;
import xfacthd.framedblocks.common.menu.IFramingSawMenu;
import xfacthd.framedblocks.common.net.payload.ServerboundEncodeFramingSawPatternPayload;
import xfacthd.framedblocks.common.net.payload.ServerboundSelectFramingSawRecipePayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class FramedPackets {
    private FramedPackets() {}

    static void register(MenuType<AbstractContainerMenu> type, boolean manual) {
        DesktopServerApi.registerNativePayload(type, ServerboundSelectFramingSawRecipePayload.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var action = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                    ServerboundSelectFramingSawRecipePayload.CODEC, context.data());
            if (context.menu() instanceof IFramingSawMenu && FramedMenus.active(context, action.containerId()))
                context.menu().clickMenuButton(context.player(), action.recipeIdx());
        });
        if (!manual) return;
        DesktopServerApi.registerNativePayload(type, ServerboundEncodeFramingSawPatternPayload.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            if (!(context.menu() instanceof FramingSawWithEncoderMenu menu)) return;
            var action = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                    ServerboundEncodeFramingSawPatternPayload.STREAM_CODEC, context.data());
            if (!FramedMenus.active(context, action.containerId()) || action.inputs().length == 0) return;
            var holder = context.player().level().getRecipeManager().byKey(action.recipeId()).orElse(null);
            if (holder != null && holder.value() instanceof FramingSawRecipe recipe
                    && action.inputs().length == 1 + recipe.getAdditives().size())
                menu.tryEncodePattern(recipe, action.inputs());
        });
    }
}
