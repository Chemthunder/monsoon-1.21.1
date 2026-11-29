package net.kindling.monsoon.impl.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class SpotlightEntity extends Entity {
    private static final TrackedData<Float> SYNCED_YAW = DataTracker.registerData(SpotlightEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> SYNCED_PITCH = DataTracker.registerData(SpotlightEntity.class, TrackedDataHandlerRegistry.FLOAT);

    @Nullable
    private Entity linkedVehicle;
    @Nullable
    private UUID linkedVehicleUuid;
    @Nullable
    private BlockPos target;

    public SpotlightEntity(EntityType<?> type, World world) {
        super(type, world);
    }

    public void setLinkedVehicle(@Nullable Entity vehicle) {
        this.linkedVehicle = vehicle;
        this.linkedVehicleUuid = vehicle != null ? vehicle.getUuid() : null;
    }

    @Nullable
    public Entity getLinkedVehicle() {
        if (this.linkedVehicle != null && !this.linkedVehicle.isRemoved()) {
            return this.linkedVehicle;
        }
        if (this.linkedVehicleUuid != null && this.getWorld() instanceof ServerWorld serverWorld) {
            this.linkedVehicle = serverWorld.getEntity(this.linkedVehicleUuid);
            return this.linkedVehicle;
        }
        return null;
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.getWorld().isClient) {
            Entity vehicle = this.getLinkedVehicle();
            LivingEntity driver = vehicle != null ? vehicle.getControllingPassenger() : null;

            if (driver != null) {
                HitResult hit = driver.raycast(64.0D, 0.0F, false);
                lookAtPos(hit.getPos());
            } else if (this.target != null) {
                lookAtPos(Vec3d.ofCenter(this.target));
            }

            this.dataTracker.set(SYNCED_YAW, this.getYaw());
            this.dataTracker.set(SYNCED_PITCH, this.getPitch());
        } else {
            this.prevYaw = this.getYaw();
            this.prevPitch = this.getPitch();
            this.setYaw(this.dataTracker.get(SYNCED_YAW));
            this.setPitch(this.dataTracker.get(SYNCED_PITCH));
        }
    }

    private void lookAtPos(Vec3d worldTargetPos) {
        Vec3d eyePos = this.getEyePos();
        Vec3d diff = eyePos.relativize(worldTargetPos);

        float targetYaw = (float) (MathHelper.atan2(diff.z, diff.x) * (180.0 / Math.PI)) - 90.0F;
        float targetPitch = (float) (-(MathHelper.atan2(diff.y, diff.horizontalLength()) * (180.0 / Math.PI)));

        rotateTowardsAngles(targetYaw, targetPitch);
    }

    private void rotateTowardsAngles(float targetYaw, float targetPitch) {
        float maxTurnSpeed = 10.0F;

        this.prevYaw = this.getYaw();
        this.prevPitch = this.getPitch();

        float newYaw = MathHelper.stepUnwrappedAngleTowards(this.getYaw(), targetYaw, maxTurnSpeed);
        float newPitch = MathHelper.stepTowards(this.getPitch(), targetPitch, maxTurnSpeed);

        this.setYaw(newYaw);
        this.setPitch(newPitch);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(SYNCED_YAW, 0.0F);
        builder.add(SYNCED_PITCH, 0.0F);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.containsUuid("LinkedVehicle")) {
            this.linkedVehicleUuid = nbt.getUuid("LinkedVehicle");
        }
        if (nbt.contains("TargetX")) {
            this.target = new BlockPos(nbt.getInt("TargetX"), nbt.getInt("TargetY"), nbt.getInt("TargetZ"));
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (this.linkedVehicleUuid != null) {
            nbt.putUuid("LinkedVehicle", this.linkedVehicleUuid);
        }
        if (this.target != null) {
            nbt.putInt("TargetX", this.target.getX());
            nbt.putInt("TargetY", this.target.getY());
            nbt.putInt("TargetZ", this.target.getZ());
        }
    }
}
