package com.salts_inventory_update.server;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import java.lang.reflect.*;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/** Native menus can synchronously broadcast from inside their clicked callback. */
class NativeCursorBroadcastTest {
    static Method mutate;
    static ThreadLocal<AbstractContainerMenu> active;
    @BeforeAll @SuppressWarnings("unchecked") static void setup() throws Exception {
        SharedConstants.tryDetectVersion(); Bootstrap.bootStrap();
        com.salts_inventory_update.functionaltest.HeadlessItemDefaults.bindStackCapacity();
        mutate=DesktopContainerSessions.class.getDeclaredMethod("withCursorMutation",AbstractContainerMenu.class,Runnable.class);mutate.setAccessible(true);
        var context=DesktopContainerSessions.class.getDeclaredField("CURSOR_MUTATION_MENU");context.setAccessible(true);active=(ThreadLocal<AbstractContainerMenu>)context.get(null);
    }
    @AfterEach void clear(){active.remove();}
    static void run(AbstractContainerMenu menu,Runnable action) {
        try{mutate.invoke(null,menu,action);}catch(InvocationTargetException e){if(e.getCause() instanceof RuntimeException r)throw r;if(e.getCause() instanceof Error fatal)throw fatal;throw new IllegalStateException(e.getCause());}
        catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    private static ContainerSynchronizer synchronizer() throws Exception {
        var player = HeadlessFixtures.uninitialized(ServerPlayer.class);
        var ctor=Class.forName(DesktopContainerSessions.class.getName()+"$SessionSynchronizer").getDeclaredConstructors()[0];ctor.setAccessible(true);
        return (ContainerSynchronizer) ctor.newInstance(player, null);
    }

    private static final class Payload {
        final Menu menu = new Menu();
        ItemStack cursor = new ItemStack(Items.WATER_BUCKET);
        int broadcasts;

        DesktopServerPayloadContext<?> context() {
            var type = DesktopServerPayloadContext.class;
            return (DesktopServerPayloadContext<?>) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "menu" -> menu;
                        case "carriedStack" -> cursor.copy();
                        case "setCarriedStack" -> {
                            assertNull(active.get());
                            assertTrue(menu.getCarried().isEmpty());
                            cursor = ((ItemStack) args[0]).copy();
                            yield null;
                        }
                        case "broadcastChanges" -> { broadcasts++; yield null; }
                        default -> throw new AssertionError(method.getName());
                    });
        }
    }

    @Test void receiverBroadcastKeepsTheNewBucketUntilCommit() throws Exception {
        var payload = new Payload();
        var sync = synchronizer();
        NativeMenuCursor.apply(payload.context(), () -> {
            assertTrue(payload.menu.getCarried().is(Items.WATER_BUCKET));
            payload.menu.setCarried(new ItemStack(Items.BUCKET));
            sync.sendCarriedChange(payload.menu, payload.menu.getCarried());
            assertTrue(payload.menu.getCarried().is(Items.BUCKET));
            assertTrue(payload.cursor.is(Items.WATER_BUCKET));
        });
        assertTrue(payload.cursor.is(Items.BUCKET));
        assertEquals(1, payload.cursor.getCount());
        assertEquals(1, payload.broadcasts);
        assertTrue(payload.menu.getCarried().isEmpty());
        assertNull(active.get());
    }

    @Test void interruptedReceiverCannotConsumeTheOriginalStack() {
        var payload = new Payload();
        var failure = new IllegalStateException("receiver interrupted");
        assertSame(failure, assertThrows(IllegalStateException.class, () -> NativeMenuCursor.apply(payload.context(), () -> {
            payload.menu.getCarried().shrink(1);
            throw failure;
        })));
        assertTrue(payload.cursor.is(Items.WATER_BUCKET));
        assertEquals(1, payload.cursor.getCount());
        assertEquals(0, payload.broadcasts);
        assertTrue(payload.menu.getCarried().isEmpty());
        assertNull(active.get());
    }

    @Test void broadcastDuringClickDoesNotEraseTheNativeResult() throws Exception {
        var synchronizer = synchronizer();
        var menu=new Menu();menu.setCarried(new ItemStack(Items.DIRT,3));
        run(menu,()->synchronizer.sendCarriedChange(menu,menu.getCarried()));
        assertEquals(3,menu.getCarried().getCount());assertEquals(Items.DIRT,menu.getCarried().getItem());
        assertNull(active.get());
    }
    @Test void nestedAndFailedOperationsRestoreTheirPreviousScope() {
        var outer=new Menu();var inner=new Menu();
        run(outer,()->{
            assertSame(outer,active.get());
            run(inner,()->assertSame(inner,active.get()));assertSame(outer,active.get());
            assertThrows(IllegalStateException.class,()->run(inner,()->{throw new IllegalStateException("native callback failed");}));
            assertSame(outer,active.get());
        });
        assertNull(active.get());
    }
    @Test void publicNativeMenuObservationIsScopedAndPlayerSpecific() throws Exception {
        var player = HeadlessFixtures.uninitialized(ServerPlayer.class);
        var other = HeadlessFixtures.uninitialized(ServerPlayer.class);
        var menu=new Menu();
        Object session = HeadlessFixtures.serverSession(1, menu);
        Class<?> sessionType = session.getClass();
        var scoped=DesktopContainerSessions.class.getDeclaredMethod("withNetworkSession",ServerPlayer.class,sessionType,Runnable.class);scoped.setAccessible(true);
        assertTrue(com.salts_inventory_update.api.server.desktop.DesktopSessions.activeNetworkMenu(player).isEmpty());
        scoped.invoke(null,player,session,(Runnable)()->{
            assertSame(menu,com.salts_inventory_update.api.server.desktop.DesktopSessions.activeNetworkMenu(player).orElseThrow());
            assertTrue(com.salts_inventory_update.api.server.desktop.DesktopSessions.activeNetworkMenu(other).isEmpty());
        });
        assertTrue(com.salts_inventory_update.api.server.desktop.DesktopSessions.activeNetworkMenu(player).isEmpty());
    }
    static final class Menu extends AbstractContainerMenu {
        Menu(){super(MenuType.GENERIC_9x1,1);}
        @Override public boolean stillValid(Player player){return true;}
        @Override public ItemStack quickMoveStack(Player player,int index){return ItemStack.EMPTY;}
    }
}
