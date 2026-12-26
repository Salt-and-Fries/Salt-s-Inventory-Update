package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowState;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSurface;
import com.salts_inventory_update.internal.desktop.WorkspacePreviewSource;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** A world hint can defer to a native attachment only when the same source and
 * the entire exterior rectangle are present on the committed desktop surface. */
public final class NativeBlockAttachment {
    private NativeBlockAttachment() { }

    public static boolean visible(NativeTemplateWindow template, String regionId, DesktopWindowState window,
            DesktopWindowSurface surface, String source, String dimension, Minecraft client) {
        if (template.failed || template.inspecting || template.plan == null
                || !(client.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
                || !source.startsWith("block:")) return false;
        var pos = hit.getBlockPos();
        var owner = WorkspacePreviewSource.blockPosition(source, dimension);
        if (owner == null || owner.x() != pos.getX() || owner.y() != pos.getY() || owner.z() != pos.getZ()) return false;
        return exposed(template.plan, regionId, window, surface,
                client.getWindow().getGuiScaledWidth(), client.getWindow().getGuiScaledHeight());
    }

    static boolean exposed(DesktopNativeLayout layout, String regionId, DesktopWindowState window,
                           DesktopWindowSurface surface, int viewportWidth, int viewportHeight) {
        if (!window.open() || !window.visible() || window.x() >= viewportWidth || window.y() >= viewportHeight
                || (long) window.x() + window.width() <= 0 || (long) window.y() + window.height() <= 0) return false;
        for (var part : layout.regions()) {
            if (!part.exterior() || !part.id().equals(regionId) || !part.cutouts().isEmpty()) continue;
            int x = part.x(), y = part.y(), width = part.source().width(), height = part.source().height();
            long left = (long) x + window.x(), top = (long) y + window.y();
            if (left < 0 || top < 0 || left + width > viewportWidth || top + height > viewportHeight
                    || x < window.width() && x + width > 0 && y < window.height() && y + height > 0) return false;
            // Exterior fragments are painted behind the owner frame. Require a
            // complete committed fragment with no overlapping visual attachment.
            boolean found = false;
            for (var region : surface.regions()) {
                if (!region.visual() || region.x() + region.width() <= x || region.x() >= x + width
                        || region.y() + region.height() <= y || region.y() >= y + height) continue;
                if (found || region.x() != x || region.y() != y || region.width() != width || region.height() != height)
                    return false;
                found = true;
            }
            return found;
        }
        return false;
    }
}
