package dev.lunar;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Base screen with flat, animated buttons. */
abstract class SaturnScreen extends Screen {
    private static final class Btn {
        final Hud.Box box;
        final String label;
        final BooleanSupplier state;
        final Runnable action;
        float hover;
        int style;

        Btn(Hud.Box box, String label, BooleanSupplier state, Runnable action) {
            this.box = box;
            this.label = label;
            this.state = state;
            this.action = action;
        }
    }

    private final List<Btn> buttons = new ArrayList<>();

    SaturnScreen(String title) { super(Component.literal(title)); }

    @Override
    protected void init() {
        buttons.clear();
        layout();
    }

    protected abstract void layout();

    protected void button(String label, int x, int y, int w, int h, Runnable action) {
        buttons.add(new Btn(new Hud.Box(x, y, w, h), label, null, action));
    }

    protected void toggle(String label, int x, int y, int w, int h, BooleanSupplier state, Runnable action) {
        buttons.add(new Btn(new Hud.Box(x, y, w, h), label, state, action));
    }

    /** Selectable tile: filled underline while its state is true. */
    protected void tab(String label, int x, int y, int w, int h, BooleanSupplier state, Runnable action) {
        Btn b = new Btn(new Hud.Box(x, y, w, h), label, state, action);
        b.style = 1;
        buttons.add(b);
    }

    /** Module card: icon, name and switch. */
    protected void card(String label, int x, int y, int w, int h, BooleanSupplier state, Runnable action) {
        Btn b = new Btn(new Hud.Box(x, y, w, h), label, state, action);
        b.style = 2;
        buttons.add(b);
    }

    protected void drawButtons(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int accent = LunarClient.config.accent();
        for (Btn b : buttons) {
            Hud.Box box = b.box;
            b.hover += ((box.contains(mouseX, mouseY) ? 1f : 0f) - b.hover) * 0.25f;
            Draw.round(g, box.x(), box.y(), box.w(), box.h(), Draw.mix(0xC0251533, 0xF0432552, b.hover));
            int textY = box.y() + (box.h() - 8) / 2;
            if (b.style == 1) {
                boolean on = b.state.getAsBoolean();
                if (on) Draw.round(g, box.x(), box.y(), box.w(), box.h(), accent);
                Draw.centered(g, font, b.label, box.x() + box.w() / 2, textY, on ? 0xFF1B0B14 : 0xFFB7A8C6);
            } else if (b.style == 2) {
                boolean on = b.state.getAsBoolean();
                int edge = on ? Draw.alpha(accent, 0.65f) : 0x30FFFFFF;
                Draw.round(g, box.x(), box.y(), box.w(), box.h(), edge);
                Draw.round(g, box.x() + 1, box.y() + 1, box.w() - 2, box.h() - 2,
                        Draw.mix(on ? 0xFF3A1D30 : 0xFF21172D, 0xFF4A2A48, b.hover * 0.6f));
                int sx = box.x() + box.w() - 22;
                Draw.round(g, sx, box.y() + 5, 16, 8, on ? accent : 0xFF453755);
                Draw.round(g, sx + (on ? 9 : 1), box.y() + 6, 6, 6, 0xFFFFFFFF);
                if (box.h() >= 32) Icons.draw(g, b.label, box.x() + 7, box.y() + 6, on ? accent : 0xFFA797B8);
                g.text(font, font.plainSubstrByWidth(b.label, box.w() - 10), box.x() + 7, box.y() + box.h() - 12,
                        on ? 0xFFFFFFFF : 0xFFA797B8, false);
            } else if (b.state == null) {
                int grow = (int) ((box.w() - 8) * b.hover / 2);
                g.fill(box.x() + box.w() / 2 - grow, box.y() + box.h() - 2,
                        box.x() + box.w() / 2 + grow, box.y() + box.h() - 1, accent);
                Draw.centered(g, font, b.label, box.x() + box.w() / 2, textY, 0xFFFFFFFF);
            } else {
                boolean on = b.state.getAsBoolean();
                g.text(font, b.label, box.x() + 6, textY, on ? 0xFFFFFFFF : 0xFF8890A8, false);
                int sx = box.x() + box.w() - 22, sy = box.y() + (box.h() - 8) / 2;
                Draw.round(g, sx, sy, 16, 8, on ? accent : 0xFF3A4158);
                Draw.round(g, sx + (on ? 9 : 1), sy + 1, 6, 6, 0xFFFFFFFF);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            for (Btn b : List.copyOf(buttons)) {
                if (b.box.contains(event.x(), event.y())) {
                    b.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
