package com.salts_inventory_update.controlify;

import com.salts_inventory_update.api.client.desktop.DesktopControllerTarget;
import com.salts_inventory_update.controlify.model.LogicalMenuNavigation;
import com.salts_inventory_update.controlify.model.WorkspaceLayout;
import dev.isxander.controlify.api.vmousesnapping.SnapPoint;
import java.util.ArrayList;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.client.gui.navigation.ScreenDirection;

/** The virtual cursor and D-pad must see the same controls at the same animated positions. */
final class WorkspaceNavigation {
    private WorkspaceNavigation() { }

    static void collect(SaltsControlifyClient owner, WorkspaceLayout<UUID> layout, Consumer<SnapPoint> consumer) {
        project(owner, layout, (id, target, x, y, width, height) -> consumer.accept(snap(x, y, width, height)));
    }

    static SnapPoint next(SaltsControlifyClient owner, WorkspaceLayout<UUID> layout, ScreenDirection direction,
                          double cursorX, double cursorY) {
        var targets = new ArrayList<LogicalMenuNavigation.Target>();
        project(owner, layout, (id, target, x, y, width, height) -> targets.add(new LogicalMenuNavigation.Target(
                id + "/" + target.group(), target.row(), target.column(), x, y, width, height)));
        var next = LogicalMenuNavigation.next(targets, cursorX, cursorY, switch (direction) {
            case LEFT -> LogicalMenuNavigation.Direction.LEFT;
            case RIGHT -> LogicalMenuNavigation.Direction.RIGHT;
            case UP -> LogicalMenuNavigation.Direction.UP;
            case DOWN -> LogicalMenuNavigation.Direction.DOWN;
        });
        if (next == null) return null;
        WorkspaceUiSounds.play(WorkspaceUiSounds.Action.NAVIGATE);
        return snap(next.x(), next.y(), next.width(), next.height());
    }

    private static SnapPoint snap(double x, double y, double width, double height) {
        return new SnapPoint((int) Math.round(x), (int) Math.round(y),
                Math.max(1, (int) Math.round(Math.min(width, height) / 2)));
    }

    private interface ProjectedTarget {
        void accept(UUID id, DesktopControllerTarget target, double x, double y, double width, double height);
    }

    private static void project(SaltsControlifyClient owner, WorkspaceLayout<UUID> layout, ProjectedTarget consumer) {
        var model = owner.model();
        for (var target : owner.desktop().recipeShelfTargets()) {
            consumer.accept(model.focused(), target, target.x() + target.width() / 2.0,
                    target.y() + target.height() / 2.0, target.width(), target.height());
        }
        for (int i = 0; i < 2; i++) {
            UUID id = i == 0 ? model.focused() : model.selected();
            var window = owner.windows().get(id);
            var placement = layout.windows().get(id);
            if (window == null || !window.handle().isOpen() || placement == null || placement.opacity() < 0.1) continue;
            var bounds = owner.desktop().presentationBounds(id);
            for (var target : owner.desktop().controllerTargets(id)) {
                double x = placement.screenX(target.x() + target.width() / 2.0, bounds.x());
                double y = placement.screenY(target.y() + target.height() / 2.0, bounds.y());
                if (owner.desktop().recipeShelfAt(x, y)) continue;
                consumer.accept(id, target, x, y,
                        target.width() * placement.scale(), target.height() * placement.scale());
            }
        }
    }
}
