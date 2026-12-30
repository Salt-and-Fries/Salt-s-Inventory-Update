package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.FakePlayer;

/** Use Create's current block update tag or plain position according to the original menu. */
public final class LinkedCreate {
    private static final String CONTENT = "com.simibubi.create.content.";
    private static final String REQUESTER = CONTENT + "logistics.redstoneRequester.RedstoneRequesterBlockEntity";

    private LinkedCreate() {}

    public static void initialize() {
        try {
            var writer = Class.forName("com.simibubi.create.foundation.blockEntity.SmartBlockEntity")
                    .getMethod("sendToMenu", RegistryFriendlyByteBuf.class);
            var requester = Class.forName(REQUESTER).getMethod("use", Player.class);
            DesktopServerApi.registerLinkedMenus("create", (player, pos, id) -> open(player, pos, id, writer, requester));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Create block menu publisher", failure);
        }
    }

    private static boolean open(ServerPlayer player, BlockPos pos, ResourceLocation id, Method writer, Method requester) {
        var tile = player.serverLevel().getBlockEntity(pos);
        if (!(tile instanceof MenuProvider provider) || tile.isRemoved()) return false;
        String owner = tile.getClass().getName();
        switch (id.getPath()) {
            case "toolbox" -> {
                if (!owner.equals(CONTENT + "equipment.toolbox.ToolboxBlockEntity")) return false;
                if (player.isCrouching()) return true;
            }
            case "schematicannon" -> {
                if (!owner.equals(CONTENT + "schematics.cannon.SchematicannonBlockEntity")) return false;
            }
            case "schematic_table" -> {
                if (!owner.equals(CONTENT + "schematics.table.SchematicTableBlockEntity")) return false;
            }
            case "package_port" -> {
                if (!owner.equals(CONTENT + "logistics.packagePort.frogport.FrogportBlockEntity")
                        && !owner.equals(CONTENT + "logistics.packagePort.postbox.PostboxBlockEntity")) return false;
                // Port use can edit a clipboard or equip goggles. Only issue its menu request.
                if (!player.isCrouching() && !(player instanceof FakePlayer)) player.openMenu(provider, pos);
                return true;
            }
            case "redstone_requester" -> {
                if (!owner.equals(REQUESTER)) return false;
                // This specific method checks network ownership before its sole action, opening the menu.
                invoke(requester, tile, player);
                return true;
            }
            default -> { return false; }
        }
        player.openMenu(provider, buffer -> invoke(writer, tile, buffer));
        return true;
    }

    private static void invoke(Method method, Object tile, Object argument) {
        try {
            method.invoke(tile, argument);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not open Create menu through " + method, failure);
        }
    }
}
