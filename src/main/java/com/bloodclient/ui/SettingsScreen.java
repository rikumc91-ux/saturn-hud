package com.bloodclient.ui;

import com.bloodclient.core.Module;
import com.bloodclient.core.Setting;
import com.bloodclient.core.Theme;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

/** Controls for one module: switches for booleans, steppers for numbers. */
final class SettingsScreen extends BloodScreen {
    private final Module module;

    SettingsScreen(UiContext ui, Screen parent, Module module) {
        super(module.name() + " settings", ui, parent);
        this.module = module;
    }

    @Override
    protected void draw(GuiGraphicsExtractor g, Theme theme, int mouseX, int mouseY) {
        int w = Math.min(260, width - 20);
        int h = 62 + module.settings().size() * 20;
        int x = (width - w) / 2;
        int y = Math.max(2, (height - h) / 2);
        panel(g, x, y, w, h, theme.background());
        g.text(font, module.name(), x + 10, y + 10, theme.accent(), true);

        int ry = y + 28;
        for (Setting<?> setting : module.settings()) {
            g.text(font, setting.key(), x + 10, ry + 4, theme.text(), false);
            control(g, theme, setting, x + w - 10, ry, mouseX, mouseY);
            ry += 20;
        }
        button(g, "Reset", x + 10, ry + 6, 70, 16, false, mouseX, mouseY, () -> {
            module.settings().forEach(Setting::reset);
            ui.config().save();
        });
        button(g, "Done", x + w - 80, ry + 6, 70, 16, true, mouseX, mouseY, this::onClose);
    }

    @SuppressWarnings("unchecked") // the runtime value identifies the setting's type
    private void control(GuiGraphicsExtractor g, Theme theme, Setting<?> setting, int right, int y,
                         int mouseX, int mouseY) {
        Object value = setting.get();
        if (value instanceof Boolean on) {
            toggle(g, right - 24, y + 2, on, () -> ((Setting<Boolean>) setting).set(!on));
            return;
        }
        String shown = value instanceof Double d
                ? String.format(Locale.ROOT, "%.2f", d) : String.valueOf(value);
        if (value instanceof Number) {
            button(g, "-", right - 80, y, 16, 16, false, mouseX, mouseY, () -> step(setting, -1));
            button(g, "+", right - 16, y, 16, 16, false, mouseX, mouseY, () -> step(setting, 1));
            g.text(font, shown, right - 40 - font.width(shown) / 2, y + 4, theme.text(), false);
        } else {
            g.text(font, shown, right - font.width(shown), y + 4, theme.muted(), false);
        }
    }

    @SuppressWarnings("unchecked")
    private void step(Setting<?> setting, int direction) {
        try {
            if (setting.get() instanceof Integer i) {
                ((Setting<Integer>) setting).set(i + direction);
            } else if (setting.get() instanceof Double d) {
                double next = Math.round((d + direction * 0.05) * 100.0) / 100.0;
                ((Setting<Double>) setting).set(next);
            }
        } catch (IllegalArgumentException atLimit) {
            // Setting.set rejects out-of-range values, so the control stops at its bound.
        }
    }
}
