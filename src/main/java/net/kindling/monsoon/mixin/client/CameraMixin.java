package net.kindling.monsoon.mixin.client;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import net.kindling.monsoon.impl.entity.SeatEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    private static final double EYE_HEIGHT_ABOVE_ANCHOR = 1.55;

    @Shadow @Final private Quaternionf rotation;
    @Shadow @Final private Vector3f horizontalPlane;
    @Shadow @Final private Vector3f verticalPlane;
    @Shadow @Final private Vector3f diagonalPlane;

    @Shadow protected abstract void setPos(double x, double y, double z);

    @Inject(method = "update", at = @At("TAIL"))
    private void monsoon$lockCameraToCockpit(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        if (thirdPerson || focusedEntity == null || !(focusedEntity.getVehicle() instanceof SeatEntity seat)) {
            return;
        }

        BlockPos anchor = seat.getAnchorPos();
        if (anchor == null) return;

        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(focusedEntity.getWorld(), anchor);
        if (subLevel == null) return;

        Vec3d plotEyePos = new Vec3d(anchor.getX() + 0.5, anchor.getY() + EYE_HEIGHT_ABOVE_ANCHOR, anchor.getZ() + 0.5);
        Vec3d worldEyePos = subLevel.lastPose().transformPosition(plotEyePos)
                .lerp(subLevel.logicalPose().transformPosition(plotEyePos), tickDelta);
        this.setPos(worldEyePos.x, worldEyePos.y, worldEyePos.z);

        Quaterniond shipOrientation = new Quaterniond(subLevel.lastPose().orientation())
                .slerp(subLevel.logicalPose().orientation(), tickDelta);

        float seatYawRad = (float) Math.toRadians(seat.getSeatFacing().asRotation());
        Quaternionf cockpit = new Quaternionf().rotationY((float) Math.PI - seatYawRad);

        Quaternionf cameraRotation = new Quaternionf(
                (float) shipOrientation.x,
                (float) shipOrientation.y,
                (float) shipOrientation.z,
                (float) shipOrientation.w
        ).mul(cockpit).normalize();

        this.rotation.set(cameraRotation);
        this.horizontalPlane.set(0.0f, 0.0f, 1.0f).rotate(this.rotation);
        this.verticalPlane.set(0.0f, 1.0f, 0.0f).rotate(this.rotation);
        this.diagonalPlane.set(1.0f, 0.0f, 0.0f).rotate(this.rotation);
    }
}