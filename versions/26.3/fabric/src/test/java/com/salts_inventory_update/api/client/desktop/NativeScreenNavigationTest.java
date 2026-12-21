package com.salts_inventory_update.api.client.desktop;

import com.salts_inventory_update.integration.DesktopRegistrationScope;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NativeScreenNavigationTest {
    @BeforeAll static void bootstrap() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static Screen screen() { return new Screen(null, null, Component.empty()) { }; }
    private static final class Rollback extends RuntimeException { }

    @Test void onlyTheRegisteredRootAndPageFamilyContinueTheView() {
        Screen root=screen(), page=screen(), nested=screen(), unrelated=screen();
        assertFalse(DesktopScreenInterceptors.continuesNativeView(root,page));
        assertThrows(Rollback.class,()->DesktopRegistrationScope.run("navigation-test",()->{
            DesktopScreenInterceptors.registerNativeNavigation("navigation-test",(original,incoming)->original==root && (incoming==page || incoming==nested));
            assertTrue(DesktopScreenInterceptors.continuesNativeView(root,page));
            assertTrue(DesktopScreenInterceptors.continuesNativeView(root,nested));
            assertFalse(DesktopScreenInterceptors.continuesNativeView(root,unrelated));
            assertFalse(DesktopScreenInterceptors.continuesNativeView(unrelated,page));
            throw new Rollback();
        }));
        assertFalse(DesktopScreenInterceptors.continuesNativeView(root,page));
    }

    @Test void aBrokenOptionalRuleCannotBlockAnotherRegisteredFamily() {
        Screen root=screen(), page=screen();
        assertThrows(Rollback.class,()->DesktopRegistrationScope.run("navigation-test",()->{
            DesktopScreenInterceptors.registerNativeNavigation("broken-rule",(original,incoming)->{throw new IllegalStateException("optional integration unavailable");});
            DesktopScreenInterceptors.registerNativeNavigation("healthy-rule",(original,incoming)->original==root && incoming==page);
            assertTrue(DesktopScreenInterceptors.continuesNativeView(root,page));
            throw new Rollback();
        }));
        assertFalse(DesktopScreenInterceptors.continuesNativeView(root,page));
    }

    @Test void conflictingRegistrationRollsBackWithoutReplacingTheOriginalRule() {
        Screen root=screen(), page=screen();
        assertThrows(IllegalStateException.class,()->DesktopRegistrationScope.run("navigation-test",()->{
            DesktopScreenInterceptors.registerNativeNavigation("duplicate-rule",(original,incoming)->false);
            assertThrows(IllegalStateException.class,()->DesktopScreenInterceptors.registerNativeNavigation("duplicate-rule",(original,incoming)->true));
            assertFalse(DesktopScreenInterceptors.continuesNativeView(root,page));
            throw new IllegalStateException("rollback integration");
        }));
        assertFalse(DesktopScreenInterceptors.continuesNativeView(root,page));
    }
}
