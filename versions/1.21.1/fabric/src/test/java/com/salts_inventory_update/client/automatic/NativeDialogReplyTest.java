package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class NativeDialogReplyTest {
    @Test void onlyExplicitlyAcceptedChannelsCanEnterInputScope() {
        DesktopNativeDialog.Replies replies = "addon:open"::equals;
        assertTrue(NativeTemplateContexts.dialogReply(replies, "addon:open"));
        assertFalse(NativeTemplateContexts.dialogReply(replies, "addon:state"));
        assertFalse(NativeTemplateContexts.dialogReply(new Object(), "addon:open"));
    }

    @Test void staleOrObscuredRepliesCannotReplaceAnotherScreen() {
        String menu = new String("window");
        assertTrue(NativeTemplateContexts.canOpenDialog(menu, menu, true, true));
        assertFalse(NativeTemplateContexts.canOpenDialog(menu, new String("window"), true, true));
        assertFalse(NativeTemplateContexts.canOpenDialog(null, null, true, true));
        assertFalse(NativeTemplateContexts.canOpenDialog(menu, menu, false, true));
        assertFalse(NativeTemplateContexts.canOpenDialog(menu, menu, true, false));
    }
}
