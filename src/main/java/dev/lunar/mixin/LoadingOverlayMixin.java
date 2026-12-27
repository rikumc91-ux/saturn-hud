package dev.lunar.mixin;

import dev.lunar.Draw;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Paints the Nova loading screen over the vanilla one. */
@Mixin(LoadingOverlay.class)
public class LoadingOverlayMixin {
    @Shadow private float currentProgress;
    @Shadow private long fadeOutStart;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void nova$paint(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        float alpha = fadeOutStart < 0 ? 1f : 1f - (Util.getMillis() - fadeOutStart) / 1000f;
        if (alpha <= 0.02f) return;
        int w = g.guiWidth(), h = g.guiHeight(), cx = w / 2, cy = h / 2;
        int accent = 0xFFFF7A66;
        Draw.space(g, w, h, alpha);
        Draw.star(g, cx, cy - 36, 26, accent, alpha);
        Draw.logo(g, cx, cy - 4, 4, Draw.alpha(0xFFFFFFFF, alpha));
        int bar = Math.min(220, w - 40);
        float progress = Math.max(0f, Math.min(1f, currentProgress));
        Draw.round(g, cx - bar / 2, cy + 42, bar, 6, Draw.alpha(0xFF232A40, alpha));
        Draw.round(g, cx - bar / 2, cy + 42, (int) (bar * progress), 6, Draw.alpha(accent, alpha));
    }
}
