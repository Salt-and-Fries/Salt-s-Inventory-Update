package org.siu.fixture;

import me.fzzyhmstrs.fzzy_config.config.Config;

/** A Java consumer with an editable setting. Empty configs have no detail editor. */
public final class FzzyPreferences extends Config {
    public boolean visible = true;

    // The API's identifier type changes with Minecraft. Take it from a config
    // created with the target's own public constructor by the shared harness.
    public FzzyPreferences(Config scope) {
        super(scope.getId());
    }
}
