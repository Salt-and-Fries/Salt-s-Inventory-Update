package org.siu.fixture;

import com.google.gson.Gson;
import com.salts_inventory_update.server.DesktopContainerSessions;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import org.siu.fixture.SharedMouse.Ledger;
import org.siu.fixture.SharedMouse.Step;

/** Opens real block menus. Only the two clients perform item operations. */
final class SharedMouseServer {
    private final Path dir = Path.of(System.getenv("SIU_MOUSE_DIR"));
    private final Gson gson = new Gson();
    private final Step[] steps = Step.values();
    private ServerPlayer a, b;
    private BlockPos pos;
    private Container storage;
    private int index, round;
    private boolean prepared, aWon;
    private long deadline;

    private void setup(MinecraftServer server) throws IOException {
        var players = server.getPlayerList();
        a = players.getPlayer(UUID.fromString(Files.readString(dir.resolve("a.join"))));
        b = players.getPlayer(UUID.fromString(Files.readString(dir.resolve("b.join"))));
        if (a == null || b == null || a == b || players.getPlayers().size() != 2 || !server.isDedicatedServer())
            throw new IllegalStateException("Expected two different connected players");
        var level = a.serverLevel();
        pos = a.blockPosition().east(2);
        for (int x = -3; x <= 2; x++) for (int z = -2; z <= 3; z++) {
            level.setBlock(pos.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 3);
            for (int y = 0; y < 4; y++) level.setBlock(pos.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
        b.teleportTo(a.getX(), a.getY(), a.getZ() + 1);
        for (var p : java.util.List.of(a, b)) {
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            p.inventoryMenu.broadcastFullState();
        }
        System.out.println("SIU_MOUSE_SERVER shared players=" + a.getName().getString() + "," + b.getName().getString());
        Files.createFile(dir.resolve("joined"));
    }

    private void open(ServerPlayer p) {
        var provider = p.serverLevel().getBlockState(pos).getMenuProvider(p.serverLevel(), pos);
        if (provider == null) throw new IllegalStateException("Missing shared container");
        p.openMenu(provider);
    }

    private void prepare(Step step) {
        if (step == Step.OPEN) {
            if (round == 1) pos = pos.south(2);
            var level = a.serverLevel();
            level.setBlock(pos, (round == 0 ? Blocks.CHEST : Blocks.BARREL).defaultBlockState(), 3);
            storage = (Container) level.getBlockEntity(pos);
            storage.setItem(0, new ItemStack(Items.DIAMOND, 12));
            storage.setItem(1, new ItemStack(Items.EMERALD, 8));
            storage.setItem(2, new ItemStack(Items.GOLD_INGOT, 6));
            storage.setItem(3, new ItemStack(Items.IRON_INGOT, 9));
            storage.setItem(12, new ItemStack(Items.DIAMOND, 6));
            storage.setItem(13, new ItemStack(Items.DIAMOND, 6));
            storage.setItem(14, new ItemStack(Items.DIAMOND, 56));
            open(a);
            open(b);
        } else if (step == Step.REJOIN) open(a);
    }

    private SharedMouse.Hand observe(ServerPlayer p) {
        return SharedMouse.observe(p.getInventory(), p.inventoryMenu.getCarried(),
            DesktopContainerSessions.hasOpenSessionForContainer(p, storage));
    }

    void tick(MinecraftServer server) throws IOException {
        if (round >= 2) return;
        if (a == null) {
            if (Files.exists(dir.resolve("a.join")) && Files.exists(dir.resolve("b.join"))) setup(server);
            return;
        }
        Step step = steps[index];
        String label = step.label(round);
        if (!prepared) {
            if (!Files.exists(dir.resolve(label + ".a.done")) || !Files.exists(dir.resolve(label + ".b.done"))) return;
            prepare(step);
            deadline = System.nanoTime() + 8_000_000_000L;
            prepared = true;
        }
        if (step == Step.CLAIM) aWon = a.inventoryMenu.getCarried().is(Items.DIAMOND);
        if (step == Step.MERGE) aWon = a.inventoryMenu.getCarried().isEmpty();
        var actual = new Ledger(SharedMouse.contents(storage.getContainerSize(), storage::getItem), observe(a), observe(b), aWon);
        var expected = new Ledger(step.storage(), step.hand(true, round, aWon), step.hand(false, round, aWon), aWon);
        boolean clean = a.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(10)).isEmpty();
        if (!actual.equals(expected) || !clean) {
            if (System.nanoTime() < deadline) return;
            throw new IllegalStateException(label + " expected " + expected + " got " + actual + " noDrops=" + clean);
        }
        var tmp = Files.writeString(dir.resolve("ledger.tmp"), gson.toJson(actual));
        Files.move(tmp, dir.resolve(label + ".ledger"), StandardCopyOption.ATOMIC_MOVE);
        System.out.println("SIU_MOUSE_SERVER shared " + label + " verified");
        prepared = false;
        if (++index == steps.length) {
            index = 0;
            round++;
        }
    }
}
