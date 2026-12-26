package org.siu.fixture;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** A second identity at the connected player's position in the NeoForge pack fixtures. */
final class ServerPeer {
    private ServerPeer() {}

    static ServerPlayer at(ServerLevel level, ServerPlayer user, UUID id, String name) throws ReflectiveOperationException {
        var profile = GameProfile.class.getConstructor(UUID.class, String.class).newInstance(id, name);
        var peer = (ServerPlayer) Class.forName("net.neoforged.neoforge.common.util.FakePlayerFactory")
                .getMethod("get", ServerLevel.class, GameProfile.class).invoke(null, level, profile);
        peer.setPos(user.getX(), user.getY(), user.getZ());
        if (!peer.getUUID().equals(id) || user.getUUID().equals(id))
            throw new IllegalStateException("Expected distinct server players");
        return peer;
    }
}
