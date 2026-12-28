package com.bloodclient.ui;

import com.bloodclient.core.GridHud;
import com.bloodclient.core.HudLayout;
import com.bloodclient.core.HudModule;
import com.bloodclient.core.Module;
import com.bloodclient.modules.ArmorHudModule;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Draws enabled HUD modules and computes their on-screen bounds. */
public final class HudRenderer {
    private static final int PAD = 4;
    private static final int HEIGHT = 16;
    private static final Logger LOG = LoggerFactory.getLogger("BloodClient");

    public record Bounds(int x, int y, int width, int height) {
        public boolean contains(double px, double py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }
    }

    private final UiContext ui;

    public HudRenderer(UiContext ui) { this.ui = ui; }

    public void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft client = Minecraft.getInstance();
        if (client.gui.screen() instanceof HudEditorScreen) return; // the editor draws its own copy
        for (Module module : ui.registry().all()) {
            if (module instanceof HudModule hud && hud.enabled()) {
                try {
                    String text = hud.text();
                    if (!text.isEmpty()) {
                        draw(graphics, client.font, hud, text,
                                bounds(client.font, hud, text, graphics.guiWidth(), graphics.guiHeight()));
                    }
                } catch (RuntimeException e) {
                    LOG.error("HUD module {} failed to render; disabling it", hud.id(), e);
                    ui.registry().setEnabled(hud, false);
                }
            }
        }
    }

    Bounds bounds(Font font, HudModule hud, String text, int screenWidth, int screenHeight) {
        double scale = hud.scale.get();
        boolean grid = hud instanceof GridHud;
        int baseWidth = grid ? ((GridHud) hud).gridWidth() : font.width(text) + PAD * 2;
        int baseHeight = grid ? ((GridHud) hud).gridHeight() : HEIGHT;
        List<ItemStack> gear = gear(hud);
        if (!gear.isEmpty()) {
            baseWidth = 54;
            baseHeight = gear.size() * 18 + 2;
        }
        int width = (int) Math.ceil(baseWidth * scale);
        int height = (int) Math.ceil(baseHeight * scale);
        return new Bounds(HudLayout.toPixel(hud.x.get(), screenWidth, width),
                HudLayout.toPixel(hud.y.get(), screenHeight, height), width, height);
    }

    void draw(GuiGraphicsExtractor graphics, Font font, HudModule hud, String text, Bounds b) {
        float scale = hud.scale.get().floatValue();
        graphics.pose().pushMatrix();
        try {
            graphics.pose().translate(b.x(), b.y());
            graphics.pose().scale(scale, scale);
            List<ItemStack> gear = gear(hud);
            if (!gear.isEmpty()) {
                drawGear(graphics, font, hud, gear);
            } else if (hud instanceof GridHud grid) {
                drawCells(graphics, font, hud, grid);
            } else {
                if (hud.background.get()) {
                    graphics.fill(0, 0, font.width(text) + PAD * 2, HEIGHT, 0x90000000);
                    graphics.fill(0, 0, 1, HEIGHT, ui.theme().accent());
                }
                graphics.text(font, text, PAD, PAD, ui.theme().text(), hud.shadow.get());
            }
        } finally {
            graphics.pose().popMatrix(); // keep the matrix stack balanced if drawing throws
        }
    }

    private static List<ItemStack> gear(HudModule hud) {
        return hud instanceof ArmorHudModule armor ? armor.items() : List.of();
    }

    private void drawGear(GuiGraphicsExtractor graphics, Font font, HudModule hud, List<ItemStack> gear) {
        if (hud.background.get()) graphics.fill(0, 0, 54, gear.size() * 18 + 2, 0x90000000);
        int y = 2;
        for (ItemStack stack : gear) {
            graphics.item(stack, 2, y);
            String amount = stack.isDamageableItem()
                    ? Integer.toString(stack.getMaxDamage() - stack.getDamageValue())
                    : "x" + stack.getCount();
            graphics.text(font, amount, 22, y + 4, ui.theme().text(), hud.shadow.get());
            y += 18;
        }
    }

    private void drawCells(GuiGraphicsExtractor graphics, Font font, HudModule hud, GridHud grid) {
        for (GridHud.Cell c : grid.cells()) {
            if (c.pressed() || hud.background.get()) {
                graphics.fill(c.x(), c.y(), c.x() + c.width(), c.y() + c.height(),
                        c.pressed() ? ui.theme().accent() : 0x90000000);
            }
            graphics.text(font, c.label(), c.x() + (c.width() - font.width(c.label())) / 2,
                    c.y() + (c.height() - 8) / 2, ui.theme().text(), hud.shadow.get());
        }
    }
}
