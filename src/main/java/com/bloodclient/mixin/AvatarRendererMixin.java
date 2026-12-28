package com.bloodclient.mixin;

import com.bloodclient.Hooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/Avatar;D)Z",
            at = @At("HEAD"), cancellable = true)
    private void bloodclient$ownName(Avatar avatar, double distance,
                                     CallbackInfoReturnable<Boolean> cir) {
        if (Hooks.ownNametag && avatar == Minecraft.getInstance().player && !avatar.isInvisible()) {
            cir.setReturnValue(true);
        }
    }
}
