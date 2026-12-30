package com.salts_inventory_update.compat.bumblezone;

import com.salts_inventory_update.compat.client.WindowHeaderButtons;
import com.salts_inventory_update.api.client.desktop.*;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** SIU frame pixels recolored to the original honey/wood materials. */
final class BumblezoneChrome {
    private static final ResourceLocation HONEY=ResourceLocation.fromNamespaceAndPath("salts_inventory_compat","textures/gui/bumblezone/honey_window.png");
    private static final ResourceLocation WOOD=ResourceLocation.fromNamespaceAndPath("salts_inventory_compat","textures/gui/bumblezone/wood_window.png");
    private BumblezoneChrome() { }
    static void paint(DesktopRenderContext<?,?> c,List<DesktopControlState> controls,Component title,boolean briefcase) {
        int x=c.windowX(),y=c.windowY(),w=c.windowWidth();
        c.windowNineSlice(briefcase?WOOD:HONEY,x,y,w,briefcase?23:c.windowHeight());
        int right=controls.stream().filter(s->s.control()!=DesktopWindowControl.RESIZE_GRIP).mapToInt(s->s.bounds().x()-3).min().orElse(x+w-6);
        c.text(c.trimToWidth(title.getString(),Math.max(0,right-x-7)),x+7,y+5,briefcase?0xFFF5E2BF:0xFF49341D,false);
        WindowHeaderButtons.draw(c, controls);
    }
}
