package com.salts_inventory_update.compat.create;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.compat.client.DesktopControlSprites;
import java.util.List;

/** Shared SIU management sprites. Every frame and body now remains native Create artwork. */
final class CreateChrome {
    private CreateChrome() { }
    static void controls(DesktopRenderContext<?,?> c,List<DesktopControlState> controls) {
        var texture=CreatePlatform.id("salts_inventory_update","textures/gui/window_controls.png");
        for(var state:controls) {
            if (state.control() == DesktopWindowControl.RESIZE_GRIP) continue;
            var sprite = DesktopControlSprites.sprite(state);
            var b = state.bounds();
            c.texture(texture,b.x(),b.y(),sprite.sourceX(),sprite.sourceY(),b.width(),b.height(),11,11,132,33);
        }
    }
}
