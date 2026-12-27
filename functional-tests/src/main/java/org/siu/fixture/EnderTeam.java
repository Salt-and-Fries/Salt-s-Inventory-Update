package org.siu.fixture;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.siu.fixture.AeFluxFixture.DiskSetting;

/** Real FTB party in the isolated EnderDrives world. The local player starts as a member. */
public final class EnderTeam {
    private EnderTeam() {}

    private static final UUID LEADER = UUID.fromString("241ad7e9-f454-4762-81b6-37def11688a7");
    private static final String NAME = "Transit";

    private static Object manager() throws ReflectiveOperationException {
        Class<?> api = Class.forName("dev.ftb.mods.ftbteams.api.FTBTeamsAPI");
        return api.getMethod("api").getReturnType().getMethod("getManager").invoke(api.getMethod("api").invoke(null));
    }

    private static Object party(ServerPlayer player, UUID expected) throws ReflectiveOperationException {
        Object manager = manager();
        Object team = ((Optional<?>) manager.getClass().getMethod("getTeamForPlayer", ServerPlayer.class)
                .invoke(manager, player)).orElseThrow();
        if (!expected.equals(team.getClass().getMethod("getOwner").invoke(team)))
            throw new IllegalStateException("Unexpected FTB party owner");
        return team;
    }

    public static void join(ServerPlayer player) {
        try {
            Object manager = manager();
            // Use the FTB offline-player overloads, then join with the connected player.
            manager.getClass().getMethod("playerLoggedIn", ServerPlayer.class, UUID.class, String.class)
                    .invoke(manager, null, LEADER, "TransitHost");
            Object team = manager.getClass().getMethod("createParty", UUID.class, ServerPlayer.class,
                    String.class, String.class, Class.forName("dev.ftb.mods.ftblibrary.icon.Color4I"))
                    .invoke(manager, LEADER, null, NAME, null, null);
            team.getClass().getMethod("join", ServerPlayer.class).invoke(team, player);
            party(player, LEADER);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot join the FTB party", failure);
        }
    }

    public static void transfer(ServerPlayer player, ServerLevel level, String version) {
        try {
            Object team = party(player, LEADER);
            Object target = version.startsWith("1.") ? player.getGameProfile()
                    : Class.forName("net.minecraft.server.players.NameAndId").getConstructor(UUID.class, String.class)
                            .newInstance(player.getUUID(), player.getName().getString());
            team.getClass().getMethod("transferOwnership", CommandSourceStack.class, target.getClass())
                    .invoke(team, level.getServer().createCommandSourceStack().withSuppressedOutput(), target);
            if (!team.equals(party(player, player.getUUID())))
                throw new IllegalStateException("Ownership transfer replaced the FTB party");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot transfer the FTB party", failure);
        }
    }

    private static Object read(ItemStack stack, String method) throws ReflectiveOperationException {
        return stack.getItem().getClass().getMethod(method, ItemStack.class).invoke(null, stack);
    }

    public static boolean stored(ServerPlayer player, DiskSetting setting, boolean member, String version) {
        ItemStack stack = player.getMainHandItem();
        if (!setting.stored(stack)) return false;
        try {
            Object prefix = read(stack, "getSafeScopePrefix");
            if (setting == DiskSetting.GLOBAL) return "global".equals(prefix);
            Object owner = read(stack, "getOwnerUUID");
            if (setting == DiskSetting.PERSONAL)
                return player.getUUID().equals(owner) && ("player_" + owner).equals(prefix);
            UUID leader = member ? LEADER : player.getUUID();
            Object party = party(player, leader);
            // 26.1.2 keys Team storage by party UUID across leadership changes.
            // The two earlier releases key it by the current leader's UUID.
            String id = version.startsWith("1.") ? leader.toString()
                    : party.getClass().getMethod("getTeamId").invoke(party).toString();
            return leader.equals(owner) && id.equals(read(stack, "getStoredTeamId"))
                    && NAME.equals(read(stack, "getStoredTeamName")) && ("team_" + id).equals(prefix);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot verify the EnderDrives storage scope", failure);
        }
    }
}
