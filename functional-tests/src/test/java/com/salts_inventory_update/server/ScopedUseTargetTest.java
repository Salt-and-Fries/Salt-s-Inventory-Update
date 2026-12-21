package com.salts_inventory_update.server;

import static org.junit.jupiter.api.Assertions.*;

import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScopedUseTargetTest {
    private static Method withPendingUseTarget;
    private static Map<?, ?> targets;
    private ServerPlayer first;
    private ServerPlayer second;

    @BeforeAll static void bootstrap() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var field = DesktopContainerSessions.class.getDeclaredField("PENDING_USE_TARGETS");
        field.setAccessible(true);
        targets = (Map<?, ?>) field.get(null);
        withPendingUseTarget = DesktopContainerSessions.class.getDeclaredMethod(
            "withPendingUseTarget", ServerPlayer.class, String.class, Supplier.class);
        withPendingUseTarget.setAccessible(true);
    }

    private static ServerPlayer player() {
        var player = HeadlessFixtures.uninitialized(ServerPlayer.class);
        player.connection = HeadlessFixtures.uninitialized(ServerGamePacketListenerImpl.class);
        return player;
    }

    @BeforeEach void setup() {
        first = player();
        second = player();
    }

    @AfterEach void cleanup() {
        for (var player : List.of(first, second)) {
            targets.remove(player);
            targets.remove(player.connection);
        }
    }

    private static Object pending(ServerPlayer player) {
        // 1.20.1 keys the scope by connection, newer versions use the player.
        return targets.get(targets.containsKey(player) ? player : player.connection);
    }

    private static Object scoped(ServerPlayer player, String key, Supplier<?> action) {
        try {
            return withPendingUseTarget.invoke(null, player, key, action);
        } catch (InvocationTargetException failure) {
            if (failure.getCause() instanceof RuntimeException runtime) throw runtime;
            if (failure.getCause() instanceof Error error) throw error;
            throw new AssertionError(failure.getCause());
        } catch (IllegalAccessException failure) {
            throw new AssertionError(failure);
        }
    }

    @Test void successfulCallbackCannotLeakItsBlockToTheNextItemMenu() {
        assertEquals("native-result", scoped(first, "block:first", () -> {
            assertEquals("block:first", pending(first));
            return "native-result";
        }));
        assertNull(pending(first));
        scoped(first, null, () -> {
            assertNull(pending(first));
            return null;
        });
    }

    @Test void nativeExceptionAlwaysReleasesThePendingTarget() {
        var expected = new IllegalStateException("native opener failed");
        assertSame(expected, assertThrows(IllegalStateException.class,
            () -> scoped(first, "block:first", () -> { throw expected; })));
        assertNull(pending(first));
    }

    @Test void nestedOpenRestoresTheOuterSourceAndThenClearsIt() {
        scoped(first, "block:outer", () -> {
            scoped(first, "block:inner", () -> {
                assertEquals("block:inner", pending(first));
                return null;
            });
            assertEquals("block:outer", pending(first));
            return null;
        });
        assertNull(pending(first));
    }

    @Test void twoPlayersAndAnUncapturedNestedActionCannotBorrowEachOthersSource() {
        scoped(first, "block:first", () -> {
            scoped(second, "block:second", () -> {
                assertEquals("block:first", pending(first));
                assertEquals("block:second", pending(second));
                return null;
            });
            scoped(first, null, () -> {
                assertNull(pending(first));
                return null;
            });
            assertEquals("block:first", pending(first));
            assertNull(pending(second));
            return null;
        });
        assertNull(pending(first));
        assertNull(pending(second));
    }
}
