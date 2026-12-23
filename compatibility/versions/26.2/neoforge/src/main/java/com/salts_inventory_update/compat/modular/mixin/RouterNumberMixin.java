package com.salts_inventory_update.compat.modular.mixin;

import java.util.function.Predicate;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** 26.2.0.1 constructs both its integer and float widgets against a pre-release
 * EditBox. Keep the publisher's precise ranges and intermediate states on its
 * own text boxes. Accepted edits go through vanilla selection and notification. */
@Pseudo
@Mixin(targets = "me.desht.modularrouters.client.gui.widgets.textfield.TextFieldWidgetMR", remap = false)
abstract class RouterNumberMixin extends EditBox {
    @Unique private Predicate<String> siu$accepted;

    protected RouterNumberMixin(Font font, int width, int height, Component message) {
        super(font, width, height, message);
    }

    public void setFilter(Predicate<String> predicate) {
        siu$accepted = predicate;
    }

    @Override public void setValue(String value) {
        if (siu$accepted == null || siu$accepted.test(value)) super.setValue(value);
    }

    @Override public void insertText(String text) {
        if (siu$accepted != null) {
            var selection = (EditBoxSelection) this;
            int cursor = getCursorPosition(), anchor = selection.siu$highlightPos();
            int start = Math.min(cursor, anchor), end = Math.max(cursor, anchor);
            int remaining = selection.siu$maxLength() - getValue().length() + end - start;
            if (remaining <= 0) return;
            String addition = StringUtil.filterText(text);
            if (addition.length() > remaining) {
                if (Character.isHighSurrogate(addition.charAt(remaining - 1))) remaining--;
                addition = addition.substring(0, remaining);
            }
            if (!siu$accepts(start, end, addition)) return;
        }
        super.insertText(text);
    }

    @Override public void deleteCharsToPos(int position) {
        int cursor = getCursorPosition();
        // A selection is deleted by vanilla through insertText("") above.
        if (siu$accepted == null || cursor != ((EditBoxSelection) this).siu$highlightPos()
                || siu$accepts(Math.min(cursor, position), Math.max(cursor, position), "")) {
            super.deleteCharsToPos(position);
        }
    }

    @Unique private boolean siu$accepts(int start, int end, String text) {
        String proposal = new StringBuilder(getValue()).replace(start, end, text).toString();
        return siu$accepted.test(proposal);
    }
}
