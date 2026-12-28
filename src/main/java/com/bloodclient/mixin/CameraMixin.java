package com.bloodclient.mixin;

import com.bloodclient.Hooks;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Points the camera where freelook is looking, without turning the player. */
@Mixin(Camera.class)
public class CameraMixin {
    @ModifyVariable(method = "setRotation", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float bloodclient$yaw(float yaw) {
        return Hooks.freelook ? Hooks.freelookYaw : yaw;
    }

    @ModifyVariable(method = "setRotation", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private float bloodclient$pitch(float pitch) {
        return Hooks.freelook ? Hooks.freelookPitch : pitch;
    }
}
