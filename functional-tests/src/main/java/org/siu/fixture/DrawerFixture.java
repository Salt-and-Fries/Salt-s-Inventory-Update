package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A drawer's front mutates its contents. Aim at the body to open its controls. */
public final class DrawerFixture {
    public static final String ADDON = "titanium:addon_container";
    public static final String ARMORY = "functionalstorage:armory_cabinet";

    private DrawerFixture() {}

    public static List<String> blocks(String version) {
        var names = new ArrayList<>(List.of("oak_1", "oak_2", "oak_4", "framed_4", "fluid_1", "fluid_2", "fluid_4",
                "ender_drawer", "compacting_drawer", "simple_compacting_drawer", "compacting_framed_drawer",
                "framed_simple_compacting_drawer", "storage_controller", "framed_storage_controller"));
        if (!version.equals("1.20.1")) {
            names.add("framed_fluid_4");
            names.add("armory_cabinet");
        }
        return names;
    }

    public static boolean controller(String name) {
        return name.startsWith("drawer-") && name.endsWith("storage_controller");
    }

    public static void aim(Minecraft mc, BlockPos pos) {
        // getHit performs a separate server ray trace against the player's view.
        var delta = Vec3.atCenterOf(pos).subtract(mc.player.getEyePosition());
        mc.player.setYRot((float) Math.toDegrees(Math.atan2(-delta.x, delta.z)));
        mc.player.setXRot((float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalDistance())));
    }

    public static BlockHitResult hit(Minecraft mc, BlockPos pos) {
        var hit = mc.level.clip(new ClipContext(mc.player.getEyePosition(), Vec3.atCenterOf(pos),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals(pos))
            throw new IllegalStateException("Missed drawer " + pos);
        return hit;
    }
}
