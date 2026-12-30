package com.salts_inventory_update.compat.client;

import com.salts_inventory_update.api.client.desktop.DesktopControlState;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowControl;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/** Standard 1.21.1 controls on custom headers. The owning mod still paints the surrounding frame. */
public final class WindowHeaderButtons {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "salts_inventory_update", "textures/gui/window_controls_management.png");

    private WindowHeaderButtons() {}

    public static void draw(DesktopRenderContext<?, ?> context, List<DesktopControlState> controls) {
        for (var state : controls) {
            if (state.control() == DesktopWindowControl.RESIZE_GRIP) continue;
            var bounds = state.bounds();
            var sprite = DesktopControlSprites.sprite(state);
            context.texture(TEXTURE, bounds.x(), bounds.y(), sprite.sourceX(), sprite.sourceY(),
                    bounds.width(), bounds.height(), DesktopControlSprites.SIZE, DesktopControlSprites.SIZE,
                    14 * DesktopControlSprites.SIZE, DesktopControlSprites.HEIGHT);
        }
    }
}
