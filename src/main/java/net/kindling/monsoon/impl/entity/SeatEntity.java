package net.kindling.monsoon.impl.entity;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.physics.PhysicsPipeline;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.kindling.monsoon.impl.block.HelmSeatBlock;
import net.kindling.monsoon.mixin.access.LivingEntityAccessor;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import java.util.List;
import java.util.Optional;

public class SeatEntity extends Entity {
    private static final TrackedData<Optional<BlockPos>> ANCHOR_POS = DataTracker.registerData(
            SeatEntity.class, TrackedDataHandlerRegistry.OPTIONAL_BLOCK_POS
    );

    private static final double MAX_FLY_SPEED = 32.0;
    private static final double ACCEL_SMOOTHING = 0.12;
    private static final double BRAKE_SMOOTHING = 0.15;
    private static final double PARKING_BRAKE_SMOOTHING = 0.6;
    private static final double GRAVITY_PER_TICK = 0;

    private static final double MOUSE_TURN_SCALE = 1.0;
    private static final double MAX_TURN_RATE = 1.6;
    private static final double MAX_ROLL_RATE = 1.2;
    private static final double TURN_SMOOTHING = 0.25;
    private static final int INPUT_TIMEOUT_TICKS = 3;

    private static final double LEVEL_GAIN = 2.0;
    private static final double BANK_PER_TURN_RATE = 0.5;
    private static final double MAX_BANK = Math.toRadians(40.0);

    private static final int DUPLICATE_CHECK_GRACE_TICKS = 5;

    private float inputYawDeg;
    private float inputPitchDeg;
    private float inputRoll;
    private float inputDescend;
    private long lastInputTime = -1000L;

    private static final double CRASH_MINOR_THRESHOLD = 0.35;
    private static final double CRASH_MODERATE_THRESHOLD = 0.85;
    private static final double CRASH_SEVERE_THRESHOLD = 1.40;
    private static final int CRASH_COOLDOWN_TICKS = 30;

    private final Vector3d expectedLinearVel = new Vector3d();
    private boolean hasExpectedVel = false;
    private int crashCooldownTicks = 0;


    public SeatEntity(EntityType<?> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    public void setAnchorPos(BlockPos pos) {
        this.dataTracker.set(ANCHOR_POS, Optional.of(pos.toImmutable()));
    }

    public BlockPos getAnchorPos() {
        return this.dataTracker.get(ANCHOR_POS).orElse(null);
    }

    public static SeatEntity findAt(World world, BlockPos anchor) {
        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(world, anchor);
        Vec3d center = subLevel != null
                ? subLevel.logicalPose().transformPosition(new Vec3d(anchor.getX() + 0.5, anchor.getY() + 0.1, anchor.getZ() + 0.5))
                : Vec3d.ofCenter(anchor);

        List<SeatEntity> found = world.getEntitiesByClass(
                SeatEntity.class,
                new Box(center, center).expand(3.0),
                seat -> !seat.isRemoved() && anchor.equals(seat.getAnchorPos())
        );
        return found.isEmpty() ? null : found.get(0);
    }

    public Direction getSeatFacing() {
        BlockPos anchor = getAnchorPos();
        if (anchor == null) return Direction.NORTH;

        BlockState state = this.getWorld().getBlockState(anchor);
        return state.contains(HorizontalFacingBlock.FACING)
                ? state.get(HorizontalFacingBlock.FACING)
                : Direction.NORTH;
    }

    public void setPilotInput(float yawDeg, float pitchDeg, float roll, float descend) {
        if (!Float.isFinite(yawDeg) || !Float.isFinite(pitchDeg) || !Float.isFinite(roll) || !Float.isFinite(descend)) return;

        this.inputYawDeg = MathHelper.clamp(yawDeg, -180.0f, 180.0f);
        this.inputPitchDeg = MathHelper.clamp(pitchDeg, -180.0f, 180.0f);
        this.inputRoll = MathHelper.clamp(roll, -1.0f, 1.0f);
        this.inputDescend = MathHelper.clamp(descend, 0.0f, 1.0f);
        this.lastInputTime = this.getWorld().getTime();
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(ANCHOR_POS, Optional.empty());
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.contains("AnchorX")) {
            setAnchorPos(new BlockPos(
                    nbt.getInt("AnchorX"),
                    nbt.getInt("AnchorY"),
                    nbt.getInt("AnchorZ")
            ));
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        BlockPos pos = getAnchorPos();
        if (pos != null) {
            nbt.putInt("AnchorX", pos.getX());
            nbt.putInt("AnchorY", pos.getY());
            nbt.putInt("AnchorZ", pos.getZ());
        }
    }

    @Override
    public void tick() {
        super.tick();

        BlockPos anchor = getAnchorPos();
        if (anchor == null) {
            if (!this.getWorld().isClient) this.discard();
            return;
        }

        SubLevelAccess subLevelAccess = SableCompanion.INSTANCE.getContaining(this.getWorld(), anchor);
        if (subLevelAccess != null) {
            Vec3d plotPos = new Vec3d(anchor.getX() + 0.5, anchor.getY() + 0.1, anchor.getZ() + 0.5);
            Vec3d worldPos = subLevelAccess.logicalPose().transformPosition(plotPos);
            this.setPos(worldPos.x, worldPos.y, worldPos.z);
        }

        if (this.getWorld().isClient || !(this.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }

        if (!(serverWorld.getBlockState(anchor).getBlock() instanceof HelmSeatBlock)) {
            this.discard();
            return;
        }

        if (this.age > DUPLICATE_CHECK_GRACE_TICKS && isDuplicateSeat(serverWorld, anchor)) {
            this.discard();
            return;
        }

        SubLevel rawSubLevel = Sable.HELPER.getContaining(serverWorld, anchor);
        if (rawSubLevel instanceof ServerSubLevel subLevel) {
            PlayerEntity pilot = (this.getFirstPassenger() instanceof PlayerEntity p) ? p : null;
            updateShipPhysics(serverWorld, subLevel, anchor, pilot);
        } else if (!this.hasPassengers()) {
            this.discard();
        }
    }

    private boolean isDuplicateSeat(ServerWorld world, BlockPos anchor) {
        List<SeatEntity> others = world.getEntitiesByClass(
                SeatEntity.class,
                this.getBoundingBox().expand(3.0),
                other -> other != this && !other.isRemoved() && anchor.equals(other.getAnchorPos())
        );

        boolean mineOccupied = this.hasPassengers();
        for (SeatEntity other : others) {
            boolean theirsOccupied = other.hasPassengers();
            if (mineOccupied != theirsOccupied) {
                if (!mineOccupied) return true;
            } else if (other.getId() < this.getId()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int interpolationSteps) {
        BlockPos anchor = getAnchorPos();
        if (anchor != null && SableCompanion.INSTANCE.getContaining(this.getWorld(), anchor) != null) {
            return;
        }
        super.updateTrackedPositionAndAngles(x, y, z, yaw, pitch, interpolationSteps);
    }

    private void updateShipPhysics(ServerWorld world, ServerSubLevel subLevel, BlockPos anchor, PlayerEntity pilot) {
        ServerSubLevelContainer container = SubLevelContainer.getContainer(world);
        if (container == null) return;

        PhysicsPipeline pipeline = container.physicsSystem().getPipeline();
        RigidBodyHandle body = container.physicsSystem().getPhysicsHandle(subLevel);
        if (body == null) return;

        if (crashCooldownTicks > 0) {
            crashCooldownTicks--;
        }

        Vector3d currentLinearVel = new Vector3d(body.getLinearVelocity());
        Vector3d currentAngularVel = new Vector3d(body.getAngularVelocity());

        if (hasExpectedVel && pilot != null && crashCooldownTicks == 0) {
            double unexpectedDeltaV = currentLinearVel.distance(expectedLinearVel);
            double preImpactSpeed = expectedLinearVel.length();
            double postImpactSpeed = currentLinearVel.length();

            if (postImpactSpeed < preImpactSpeed && unexpectedDeltaV >= CRASH_MINOR_THRESHOLD) {
                handleCrash(pilot, unexpectedDeltaV);
                crashCooldownTicks = CRASH_COOLDOWN_TICKS;
            }
        }

        Vector3d targetLinearVel = new Vector3d();
        Vector3d targetAngularVel = new Vector3d();
        double linearLerpFactor = (pilot != null) ? BRAKE_SMOOTHING : PARKING_BRAKE_SMOOTHING;

        if (pilot != null) {
            Quaterniond shipOrientation = new Quaterniond(subLevel.logicalPose().orientation());
            Direction localFacing = getSeatFacing();

            Vector3d shipForward = new Vector3d(localFacing.getOffsetX(), 0, localFacing.getOffsetZ())
                    .rotate(shipOrientation).normalize();
            Vector3d shipUp = new Vector3d(0, 1, 0).rotate(shipOrientation).normalize();
            Vector3d shipRight = new Vector3d(shipForward).cross(shipUp).normalize();

            boolean inputFresh = world.getTime() - lastInputTime <= INPUT_TIMEOUT_TICKS;

            if (inputFresh) {
                double yawRate = toTurnRate(inputYawDeg);
                double pitchRate = toTurnRate(inputPitchDeg);
                double rollRate = inputRoll * MAX_ROLL_RATE;

                targetAngularVel
                        .fma(-yawRate, shipUp)
                        .fma(-pitchRate, shipRight)
                        .fma(rollRate, shipForward);
            }

            boolean manualRoll = inputFresh && inputRoll != 0.0f;
            if (LEVEL_GAIN > 0.0 && !manualRoll) {
                double turnRateRight = -currentAngularVel.dot(shipUp);
                double bank = MathHelper.clamp(turnRateRight * BANK_PER_TURN_RATE, -MAX_BANK, MAX_BANK);
                targetAngularVel.add(bankRollRate(shipForward, shipUp, bank));
            }

            boolean isJumping = ((LivingEntityAccessor) pilot).monsoon$isJumping();
            double forwardInput = pilot.forwardSpeed;
            double strafeInput = -pilot.sidewaysSpeed;
            double verticalInput = (isJumping ? 1.0 : 0.0) - (inputFresh ? inputDescend : 0.0);

            Vector3d inputDir = new Vector3d()
                    .add(new Vector3d(shipForward).mul(forwardInput))
                    .add(new Vector3d(shipRight).mul(strafeInput))
                    .add(new Vector3d(shipUp).mul(verticalInput));

            if (inputDir.lengthSquared() > 0.001) {
                if (inputDir.lengthSquared() > 1.0) {
                    inputDir.normalize();
                }
                targetLinearVel.set(inputDir).mul(MAX_FLY_SPEED);
                linearLerpFactor = ACCEL_SMOOTHING;
            }
        }

        Vector3d nextLinearVel = new Vector3d(currentLinearVel).lerp(targetLinearVel, linearLerpFactor);
        Vector3d nextAngularVel = new Vector3d(currentAngularVel)
                .lerp(targetAngularVel, pilot != null ? TURN_SMOOTHING : PARKING_BRAKE_SMOOTHING);

        if (targetLinearVel.lengthSquared() == 0 && nextLinearVel.lengthSquared() < 0.001) {
            nextLinearVel.zero();
        }
        if (targetAngularVel.lengthSquared() == 0 && nextAngularVel.lengthSquared() < 0.001) {
            nextAngularVel.zero();
        }

        nextLinearVel.y += GRAVITY_PER_TICK;

        this.expectedLinearVel.set(nextLinearVel.x, nextLinearVel.y - GRAVITY_PER_TICK, nextLinearVel.z);
        this.hasExpectedVel = true;

        Vector3d deltaLinear = new Vector3d(nextLinearVel).sub(currentLinearVel);
        Vector3d deltaAngular = new Vector3d(nextAngularVel).sub(currentAngularVel);

        pipeline.addLinearAndAngularVelocity(subLevel, deltaLinear, deltaAngular);
    }

    private void handleCrash(PlayerEntity pilot, double impactDeltaV) {
        Text message;
        if (impactDeltaV >= CRASH_SEVERE_THRESHOLD) {
            message = Text.literal("CRITICAL IMPACT! Hull integrity compromised!").formatted(Formatting.DARK_RED, Formatting.BOLD);
        } else if (impactDeltaV >= CRASH_MODERATE_THRESHOLD) {
            message = Text.literal("Heavy collision detected!").formatted(Formatting.RED);
        } else {
            message = Text.literal("Light hull scrape.").formatted(Formatting.YELLOW);
        }

        //pilot.sendMessage(message, true);
    }


    private static double toTurnRate(float degreesThisTick) {
        double radPerSecond = Math.toRadians(degreesThisTick) * 20.0 * MOUSE_TURN_SCALE;
        return Math.max(-MAX_TURN_RATE, Math.min(MAX_TURN_RATE, radPerSecond));
    }

    private static Vector3d bankRollRate(Vector3d forward, Vector3d up, double bankAngle) {
        Vector3d levelUp = new Vector3d(0.0, 1.0, 0.0).fma(-forward.y, forward);
        double horizontalness = levelUp.length();
        if (horizontalness < 1.0e-3) {
            return new Vector3d();
        }
        levelUp.normalize();

        double fade = MathHelper.clamp(horizontalness / 0.35, 0.0, 1.0)
                * MathHelper.clamp((up.y - 0.1) / 0.5, 0.0, 1.0);

        double rollToLevel = Math.atan2(forward.dot(new Vector3d(up).cross(levelUp)), up.dot(levelUp));
        double error = rollToLevel + bankAngle;

        double rate = MathHelper.clamp(error * LEVEL_GAIN, -MAX_ROLL_RATE, MAX_ROLL_RATE) * fade;
        return new Vector3d(forward).mul(rate);
    }

    @Override
    protected Vec3d getPassengerAttachmentPos(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
        return new Vec3d(0.0, 0.25, 0.0);
    }
}