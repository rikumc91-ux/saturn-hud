package com.bloodclient.modules;

import com.bloodclient.Hooks;
import com.bloodclient.core.Category;
import com.bloodclient.core.Module;

public final class NametagsModule extends Module {
    public NametagsModule() {
        super("nametags", "Nametags", "See your own nametag in third person", Category.VISUAL);
    }

    @Override protected void onEnable() { Hooks.ownNametag = true; }

    @Override protected void onDisable() { Hooks.ownNametag = false; }
}
