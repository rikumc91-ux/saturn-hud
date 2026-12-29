package com.bloodclient.mixin;

import com.bloodclient.Hooks;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While freelook is held, mouse movement turns the camera instead of your player. */
@Mixin(Entity.class)
public class EntityTurnMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void bloodclient$freelook(double yaw, double pitch, CallbackInfo ci) {
        if (Hooks.freelook && (Object) this == Minecraft.getInstance().player) {
            Hooks.freelookYaw += (float) yaw * 0.15f;
            Hooks.freelookPitch = Math.max(-90f, Math.min(90f, Hooks.freelookPitch + (float) pitch * 0.15f));
            ci.cancel();
        }
    }
}
