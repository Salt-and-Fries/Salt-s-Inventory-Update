package org.siu.fixture;

import com.google.gson.Gson;
import com.salts_inventory_update.platform.fabric.api.event.lifecycle.v1.ServerTickEvents;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;

/** Only installed in the dedicated QA server. No custom network messages or game input. */
public final class DedicatedMouseServer extends MouseFixture {
    private final Path dir = Path.of(System.getenv("SIU_MOUSE_DIR"));
    private final Gson gson = new Gson();
    private int sequence;

    public static void install() {
        ServerTickEvents.END_SERVER_TICK.register(new DedicatedMouseServer()::tick);
    }

    private void tick(MinecraftServer server) {
        try {
            if (Files.exists(dir.resolve("stop"))) {
                server.halt(false);
                return;
            }
            Path request = dir.resolve(sequence + ".request");
            if (!Files.exists(request)) return;
            var players = server.getPlayerList().getPlayers();
            if (!server.isDedicatedServer() || players.size() != 1) throw new IllegalStateException("Expected one remote player");
            var command = gson.fromJson(Files.readString(request), Request.class);
            var response = execute(players.get(0), command);
            Path tmp = dir.resolve("response.tmp");
            Files.writeString(tmp, gson.toJson(response));
            Files.move(tmp, dir.resolve(sequence + ".reply"), StandardCopyOption.ATOMIC_MOVE);
            System.out.println("SIU_MOUSE_SERVER step=" + sequence + " action=" + command.action() + " ok=" + response.ok());
            sequence++;
        } catch (IOException error) {
            throw new IllegalStateException("Could not record dedicated fixture", error);
        }
    }

    @Override protected int selected(Inventory inventory) { return inventory.selected; }
    @Override protected Mob cow(ServerPlayer player) { return EntityType.COW.create(player.serverLevel()); }
    @Override protected void flush(ServerPlayer player) { player.inventoryMenu.broadcastFullState(); }

    @Override protected int collectDrops(ServerPlayer player, Item item) {
        int count = 0;
        for (var entity : player.serverLevel().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(16))) {
            if (entity.getItem().is(item)) {
                count += entity.getItem().getCount();
                entity.discard();
            }
        }
        return count;
    }
}
