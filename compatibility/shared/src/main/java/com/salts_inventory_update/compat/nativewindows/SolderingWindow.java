package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;

public final class SolderingWindow {
    private static Function<Object, ?> recipeId;

    private SolderingWindow() {}

    static void install(Function<String, ?> parseKey, Function<Object, ?> id) {
        if (!DesktopEnvironment.isModLoaded(SolderingActions.MOD)) return;
        recipeId = id;
        DesktopClientApi.onClientStarted(client -> SolderingActions.bind(parseKey));
        // The inventory is beside the scroll list, not below it. Keep the full
        // list (including the newer search field) and center the output beside it.
        NativeWindowPolish.install(SolderingActions.MOD, SolderingActions.TABLE, view ->
                DesktopNativeLayout.builder()
                        .keep("recipes", new DesktopWindowBounds(4, 17, 97, 142), 0, 0)
                        .keep("result", new DesktopWindowBounds(130, 31, 112, 29), 108, 56)
                        .build());
    }

    public static boolean select(AbstractContainerScreen<?> screen, Object recipe) {
        var type = screen.getMenu().getType();
        var channel = Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type)).withPath(SolderingActions.SELECT);
        byte[] data = recipeId.apply(recipe).toString().getBytes(StandardCharsets.UTF_8);
        return DesktopClientApi.routeNativePayload(screen, channel, data) != DesktopNativePayload.UNHOSTED;
    }
}
