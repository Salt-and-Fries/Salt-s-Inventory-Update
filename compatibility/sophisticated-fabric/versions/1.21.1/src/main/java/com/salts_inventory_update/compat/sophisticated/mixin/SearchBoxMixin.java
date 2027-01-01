package com.salts_inventory_update.compat.sophisticated.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.salts_inventory_update.compat.sophisticated.client.SophisticatedSearchBoxAccess;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.TextBox;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Dimension;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;

/** Keep the Fabric port's native search animation inside the movable toolbar. */
@Mixin(targets = "net.p3pp3rf1y.sophisticatedcore.client.gui.SearchBox", remap = false)
public abstract class SearchBoxMixin extends TextBox implements SophisticatedSearchBoxAccess {
    @Shadow @Final @Mutable private int maximizedWidth;
    @Unique private boolean salts_inventory_update$hosted;
    @Unique private int salts_inventory_update$hostedX;

    protected SearchBoxMixin(Position position, Dimension dimension) {
        super(position, dimension);
    }

    @Override
    public boolean salts_inventory_update$isExpandedOrFocused() {
        // The port uses the field height for its collapsed magnifier width.
        return isFocused() || getWidth() > getHeight();
    }

    @Override
    public void salts_inventory_update$setHostedBounds(int x, int width) {
        this.salts_inventory_update$hosted = true;
        this.salts_inventory_update$hostedX = x;
        this.maximizedWidth = Math.max(getHeight(), width);
        if (getWidth() > this.maximizedWidth) updateDimensions(this.maximizedWidth, getHeight());
    }

    @ModifyArg(
        method = "renderBg",
        at = @At(
            value = "INVOKE",
            target = "Lnet/p3pp3rf1y/sophisticatedcore/client/gui/SearchBox;setPosition(Lnet/p3pp3rf1y/sophisticatedcore/client/gui/utils/Position;)V"
        ),
        index = 0,
        remap = false
    )
    private Position salts_inventory_update$expandRightInHostedWindow(Position position) {
        return this.salts_inventory_update$hosted
            ? new Position(this.salts_inventory_update$hostedX, position.y()) : position;
    }
}
