package com.bloodclient.modules;

import com.bloodclient.core.Category;
import com.bloodclient.core.HudModule;
import com.bloodclient.core.Setting;

public final class CpsModule extends HudModule {
    private final InputTracker input;
    private final Setting<Boolean> showRight;

    public CpsModule(InputTracker input) {
        super("cps", "CPS Counter", "Clicks per second", Category.PVP, 0.01, 0.18);
        this.input = input;
        this.showRight = add(Setting.bool("show_right", false));
    }

    @Override
    public String text() {
        return showRight.get()
                ? input.leftCps() + " | " + input.rightCps() + " CPS"
                : input.leftCps() + " CPS";
    }
}
