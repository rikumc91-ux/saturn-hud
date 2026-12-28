package com.bloodclient.ui;

import com.bloodclient.core.ConfigManager;
import com.bloodclient.core.ModuleRegistry;
import com.bloodclient.core.Setting;
import com.bloodclient.core.Theme;

/** Shared state handed to every screen. */
public record UiContext(ModuleRegistry registry, ConfigManager config, Setting<String> themeId) {
    public Theme theme() { return Theme.byId(themeId.get()); }
}
