package com.bloodclient.mixin;

import com.bloodclient.Hooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Changes the time of day the client draws. The server's time is untouched. */
@Mixin(targets = "net.minecraft.client.ClientClockManager$ClientClockInstance")
public class ClientClockMixin {
    @Inject(method = "totalTicks", at = @At("RETURN"), cancellable = true)
    private void bloodclient$time(CallbackInfoReturnable<Long> cir) {
        long forced = Hooks.forcedTime;
        if (forced >= 0) {
            long real = cir.getReturnValue();
            cir.setReturnValue(real - Math.floorMod(real, 24000L) + forced);
        }
    }
}
