package net.kindling.monsoon.mixin.client;

import io.netty.util.internal.SuppressJava6Requirement;
import net.kindling.monsoon.impl.client.flight.ShipController;
import net.kindling.monsoon.impl.entity.SeatEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("ALL")
@Mixin(Entity.class)
public abstract class EntityLookMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void monsoon$mouseSteersShip(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        if ((Object) this instanceof ClientPlayerEntity player && player.getVehicle() instanceof SeatEntity) {
            ShipController.addMouseDelta(cursorDeltaX, cursorDeltaY);
            ci.cancel();
        }
    }
}