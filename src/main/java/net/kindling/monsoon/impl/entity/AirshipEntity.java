package net.kindling.monsoon.impl.entity;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.light.data.AreaLightData;
import foundry.veil.api.client.render.light.renderer.LightRenderHandle;
import foundry.veil.api.quasar.particle.ParticleEmitter;
import foundry.veil.api.quasar.particle.ParticleSystemManager;
import net.kindling.monsoon.api.multipart.MultipartEntity;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kindling.monsoon.impl.index.MonsoonEntities;
import net.kindling.monsoon.impl.networking.AirshipCollidePayload;
import net.kindling.monsoon.impl.networking.AirshipSyncRotationPayload;
import net.kindling.monsoon.impl.networking.AirshipSyncTickPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.*;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

public class AirshipEntity extends Entity implements MultipartEntity {
    private static final List<Vec3d> SPOTLIGHT_OFFSETS = List.of(
            new Vec3d( 1.5, 5, 37.5),  // Front Right
            new Vec3d(-1.5, 5, 37.5),  // Front Left
            new Vec3d( 7.5, 5, 37.5),  // Mid Right
            new Vec3d(-7.5, 5, 37.5)   // Mid Left
    );

    private static class SpotlightInstance {
        final Vec3d localOffset;
        AreaLightData data;
        LightRenderHandle<AreaLightData> handle;
        float localYaw;
        float localPitch;

        SpotlightInstance(Vec3d localOffset) {
            this.localOffset = localOffset;
        }
    }

    private final List<SpotlightInstance> spotlights = new ArrayList<>();

    public static final TrackedData<Boolean> CRASHED = DataTracker.registerData(AirshipEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    public static final TrackedData<Boolean> SPOTLIGHT = DataTracker.registerData(AirshipEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    public static final TrackedData<Float> SPOTLIGHT_LOCAL_YAW = DataTracker.registerData(AirshipEntity.class, TrackedDataHandlerRegistry.FLOAT);
    public static final TrackedData<Float> SPOTLIGHT_LOCAL_PITCH = DataTracker.registerData(AirshipEntity.class, TrackedDataHandlerRegistry.FLOAT);

    public static final TrackedData<Float> ROTATION_TARGET = DataTracker.registerData(AirshipEntity.class, TrackedDataHandlerRegistry.FLOAT);
    public static final TrackedData<Float> MOVEMENT = DataTracker.registerData(AirshipEntity.class, TrackedDataHandlerRegistry.FLOAT);

    private static final Identifier THRUSTER_EMITTER = Identifier.of("monsoon", "thruster");

    private record EmitterSlot(Identifier id, Vec3d offset) {}

    private static final List<EmitterSlot> EMITTER_SLOTS = List.of(
            new EmitterSlot(THRUSTER_EMITTER, new Vec3d( 3.215, 21.531, -40.555)),
            new EmitterSlot(THRUSTER_EMITTER, new Vec3d(-3.215, 21.531, -40.555)),
            new EmitterSlot(THRUSTER_EMITTER, new Vec3d( 6.815, 14.731, -29.555)),
            new EmitterSlot(THRUSTER_EMITTER, new Vec3d(-6.815, 14.731, -29.555))
    );

    private final List<ParticleEmitter> thrusterEmitters = new ArrayList<>();

    public final AirshipPart section1;
    public final AirshipPart section2;
    public final AirshipPart section3;
    public final AirshipPart window;
    public final AirshipPart lowerSection1;
    public final AirshipPart lowerSection2;
    public final AirshipPart cockpit;
    public final AirshipPart pipes1;
    public final AirshipPart pipes2;
    public final AirshipPart lowerPipes1;
    public final AirshipPart lowerPipes2;
    public final AirshipPart lowerPipes3;
    public final AirshipPart lowerPipes4;
    public final AirshipPart[] parts;
    private final EntityDimensions VISIBLE_DIMENSIONS;

    public float clientForwardMovement;
    public float prevYaw2;
    private float movementMultiplier;
    public float yawVelocity;
    private int lerpSteps;
    private double x;
    private double y;
    private double z;
    private double yaw;
    private double pitch;
    private boolean pressingLeft;
    private boolean pressingRight;
    private boolean pressingForward;
    private boolean pressingBack;
    private boolean pressingDown;
    private boolean pressingUp;
    private double airshipYaw;
    private double airshipPitch;

    private int creationCooldown = 0;

    public AirshipEntity(EntityType<?> type, World world) {
        super(type, world);
        float sixteen = 3.4075F;

        this.VISIBLE_DIMENSIONS = EntityDimensions.fixed(100.0F, 20.0F);
        this.section1 = new AirshipPart(this, 20.4F, 20.4F, new Vec3d(0.0F, 4.46F, -9.14F), new Vec3d(0.0F, -20.0F, 0.0F));
        this.section2 = new AirshipPart(this, 20.4F, 20.4F, new Vec3d(0.0F, 4.46F, 9.555F), new Vec3d(0.0F, -20.0F, 0.0F));
        this.section3 = new AirshipPart(this, 20.4F, 20.4F, new Vec3d(0.0F, 4.46F, 28.26), new Vec3d(0.0F, -20.0F, 0.0F));
        this.window = new AirshipPart(this, 13.6F, 6.815F, new Vec3d(0.0F, 7.846F, 33.15F), new Vec3d(0.0F, -20.0F, 0.0F));
        this.lowerSection1 = new AirshipPart(this, 13.6F, 6.815F, new Vec3d(0.0F, -2.35, 11.255F), new Vec3d(0.0F, -3.05, 0.0F));
        this.lowerSection2 = new AirshipPart(this, 13.6F, 6.815F, new Vec3d(0.0F, -2.35, 18.055F), new Vec3d(0.0F, -3.05, 0.0F));
        this.cockpit = new AirshipCockpitPart(this, 13.6F, 6.815F, new Vec3d(0.0F, -2.35, 28.255F), new Vec3d(0.0F, -3.05, 0.0F));
        this.pipes1 = new AirshipPart(this, 13.6F, 6.815F, new Vec3d(0.0F, 18.046F, -26.155F), new Vec3d(0.0F, -20.0F, 0.0F));
        this.pipes2 = new AirshipPart(this, 13.6F, 6.815F, new Vec3d(0.0F, 18.046F, -36.34F), new Vec3d(0.0F, -20.0F, 0.0F));
        this.lowerPipes1 = new AirshipPart(this, 6.815F, 6.815F, new Vec3d(sixteen*2, 18.046F - sixteen*2, -22.74F), new Vec3d(0.0F, -20.0F, 0.0F));
        this.lowerPipes2 = new AirshipPart(this, 6.815F, 6.815F, new Vec3d(-sixteen*2, 18.046F - sixteen*2, -22.74F), new Vec3d(0.0F, -20.0F, 0.0F));
        this.lowerPipes3 = new AirshipPart(this, 6.815F, 6.815F, new Vec3d(sixteen*2, 18.046F - sixteen*2, -22.74F - sixteen*2), new Vec3d(0.0F, -20.0F, 0.0F));
        this.lowerPipes4 = new AirshipPart(this, 6.815F, 6.815F, new Vec3d(-sixteen*2, 18.046F - sixteen*2, -22.74F - sixteen*2), new Vec3d(0.0F, -20.0F, 0.0F));
        this.parts = new AirshipPart[]{
                this.section1,
                this.section2,
                this.section3,
                this.window,
                this.lowerSection1,
                this.lowerSection2,
                this.cockpit,
                this.pipes1,
                this.pipes2,
                this.lowerPipes1,
                this.lowerPipes2,
                this.lowerPipes3,
                this.lowerPipes4
        };
    }

    public AirshipEntity(World world, double x, double y, double z) {
        this(MonsoonEntities.AIRSHIP, world);
        this.setPosition(x, y, z);
    }

    public void initDataTracker(DataTracker.Builder builder) {
        builder.add(CRASHED, false);
        builder.add(SPOTLIGHT, false);
        builder.add(SPOTLIGHT_LOCAL_YAW, 0.0F);
        builder.add(SPOTLIGHT_LOCAL_PITCH, 0.0F);
        builder.add(ROTATION_TARGET, 0.0F);
        builder.add(MOVEMENT, 0.0F);
    }


    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.isSneaking() && player.isCreativeLevelTwoOp()) {
            boolean crashed = this.isCrashed();
            this.setCrashed(!crashed);

            player.swingHand(hand, !player.getWorld().isClient);

            return ActionResult.SUCCESS;
        }

        return ActionResult.PASS;
    }

    public void tick() {
        super.tick();
        this.prevPitch = this.getPitch();
        this.prevYaw2 = this.getYaw();

        World world = this.getWorld();
        if (!this.isCrashed()) {
            if (!this.getWorld().isClient && this.getFirstPassenger() instanceof LivingEntity livingDriver) {
                this.updateServerSpotlightAim(livingDriver);
            }

            this.lerpTick();
            //this.setPitch(0.0F);
            if (!this.getWorld().isClient) {
                boolean collides = false;

                for(AirshipPart part : this.parts) {
                    if (part.wouldCollideWithBlocks(Vec3d.ZERO, this.getPitch(), this.getYaw(), 0.0F)) {
                        collides = true;
                        break;
                    }
                }

                if (collides) {
                    //this.setPosition(this.getPos().add(0.0F, 0.01, 0.0F));
                }
            }

            if (this.isLogicalSideForUpdatingMovement()) {
                this.updateVelocity();
                if (this.getWorld().isClient && this.getFirstPassenger() != null && this.getFirstPassenger().equals(MinecraftClient.getInstance().player)) {
                    this.updateMovement();
                }

                this.move(MovementType.SELF, this.getVelocity());
                if (this.getWorld().isClient
                        && this.getFirstPassenger() != null
                        && this.getFirstPassenger().equals(MinecraftClient.getInstance().player)
                        && (this.dataTracker.get(ROTATION_TARGET) != MathHelper.clamp(this.yawVelocity, -1.0F, 1.0F)
                        || this.dataTracker.get(MOVEMENT) != MathHelper.clamp(this.getVelocity().horizontalLength(), -1.0F, 1.0F))
                ) {
                    AirshipSyncTickPayload payload = new AirshipSyncTickPayload(
                            this.getId(),
                            MathHelper.clamp((float)this.getVelocity().horizontalLength(), -1.0F, 1.0F),
                            MathHelper.clamp(this.yawVelocity, -1.0F, 1.0F)
                    );

                    ClientPlayNetworking.send(payload);
                }
            } else {
                this.setVelocity(Vec3d.ZERO);
            }

            if (this.getVelocity().length() > 0.1) {
                this.movementMultiplier = MathHelper.clamp(this.movementMultiplier + 1.0F, 0.0F, (float)this.getVelocity().length());
            }

            boolean onGround = false;

            for (AirshipPart part : this.parts) {
                if (part.wouldCollideWithBlocks(this.getVelocity().add(0.0F, -0.01, 0.0F), 0.0F, this.getYaw() + this.yawVelocity, 0.0F)) {
                    onGround = this.getVelocity().length() == 0.0;
                    break;
                }
            }

            if (this.getWorld() instanceof ServerWorld serverWorld) {
                serverWorld.getPlayers(serverPlayerEntity -> serverPlayerEntity.getWorld().isChunkLoaded(new ChunkPos(this.getBlockPos()).x, new ChunkPos(this.getBlockPos()).z) && this.getControllingPassenger() != serverPlayerEntity).forEach(player -> {
                    AirshipSyncRotationPayload payload = new AirshipSyncRotationPayload(
                            this.getId(),
                            this.prevPitch,
                            this.prevYaw2,
                            this.getPitch(),
                            this.getYaw(),
                            this.yawVelocity
                    );

                    ServerPlayNetworking.send(player, payload);
                });
            }
        }

        for (AirshipPart part : this.parts) {
            this.rotatePart(part, -this.getPitch() * (float)Math.PI / 180.0F, -this.getYaw() * (float)Math.PI / 180.0F);
        }

        if (this.getWorld().isClient) {
            this.updateThrusters();
            this.updateClientSpotlights();
        }
    }

    private void updateServerSpotlightAim(LivingEntity driver) {
        if (!this.isSpotlight() || this.isCrashed()) return;

        Vec3d refOffset = new Vec3d(0.0, -1.5, 33.5)
                .rotateX(-this.getPitch() * MathHelper.RADIANS_PER_DEGREE)
                .rotateY(-this.getYaw() * MathHelper.RADIANS_PER_DEGREE);
        Vec3d refWorldPos = this.getPos().add(refOffset);

        HitResult hit = driver.raycast(64.0D, 1.0F, false);
        Vec3d diff = hit.getPos().subtract(refWorldPos);

        if (diff.lengthSquared() > 1.0E-4) {
            float worldTargetYaw = (float) (MathHelper.atan2(diff.z, diff.x) * MathHelper.DEGREES_PER_RADIAN) - 90.0F;
            float worldTargetPitch = (float) (-(MathHelper.atan2(diff.y, diff.horizontalLength()) * MathHelper.DEGREES_PER_RADIAN));

            float localYaw = MathHelper.wrapDegrees(worldTargetYaw - this.getYaw());
            float localPitch = worldTargetPitch - this.getPitch();

            this.dataTracker.set(SPOTLIGHT_LOCAL_YAW, localYaw);
            this.dataTracker.set(SPOTLIGHT_LOCAL_PITCH, localPitch);
        }
    }

    private void freeSpotlights() {
        for (SpotlightInstance spot : this.spotlights) {
            if (spot.handle != null) {
                spot.handle.free();
                spot.handle = null;
            }
        }
        this.spotlights.clear();
    }

    private void updateClientSpotlights() {
        var lightRenderer = VeilRenderSystem.renderer().getLightRenderer();
        boolean enabled = this.dataTracker.get(SPOTLIGHT) && !this.isCrashed() && !this.isRemoved();

        if (!enabled) {
            if (!this.spotlights.isEmpty()) {
                this.freeSpotlights();
            }
            return;
        }

        if (this.spotlights.isEmpty()) {
            float initialLocalYaw = this.dataTracker.get(SPOTLIGHT_LOCAL_YAW);
            float initialLocalPitch = this.dataTracker.get(SPOTLIGHT_LOCAL_PITCH);

            for (Vec3d offset : SPOTLIGHT_OFFSETS) {
                SpotlightInstance spot = new SpotlightInstance(offset);
                spot.data = new AreaLightData()
                        .setBrightness(2.5F)
                        .setColor(0xFFF4D6)
                        .setDistance(64.0F)
                        .setAngle((float) Math.toRadians(35.0))
                        .setSize(0.5, 0.5)
                        .setInscatteringStrength(10.0F);

                spot.handle = lightRenderer.addLight(spot.data);
                spot.localYaw = initialLocalYaw;
                spot.localPitch = initialLocalPitch;
                this.spotlights.add(spot);
            }
        }

        Entity driver = this.getFirstPassenger();
        HitResult driverHit = null;
        if (driver instanceof LivingEntity livingDriver) {
            driverHit = livingDriver.raycast(64.0D, 1.0F, false);
        }

        float smoothFactor = 0.1F;

        for (SpotlightInstance spot : this.spotlights) {
            Vec3d rotatedOffset = spot.localOffset
                    .rotateX(-this.getPitch() * MathHelper.RADIANS_PER_DEGREE)
                    .rotateY(-this.getYaw() * MathHelper.RADIANS_PER_DEGREE);
            Vec3d lightWorldPos = this.getPos().add(rotatedOffset);
            spot.data.getPositionMutable().set(lightWorldPos.x, lightWorldPos.y, lightWorldPos.z);

            float targetLocalYaw;
            float targetLocalPitch;

            if (driverHit != null) {
                Vec3d diff = driverHit.getPos().subtract(lightWorldPos);
                if (diff.lengthSquared() > 1.0E-4) {
                    float worldTargetYaw = (float) (MathHelper.atan2(diff.z, diff.x) * MathHelper.DEGREES_PER_RADIAN) - 90.0F;
                    float worldTargetPitch = (float) (-(MathHelper.atan2(diff.y, diff.horizontalLength()) * MathHelper.DEGREES_PER_RADIAN));

                    targetLocalYaw = MathHelper.wrapDegrees(worldTargetYaw - this.getYaw());
                    targetLocalPitch = worldTargetPitch - this.getPitch();
                } else {
                    targetLocalYaw = spot.localYaw;
                    targetLocalPitch = spot.localPitch;
                }
            } else {
                targetLocalYaw = this.dataTracker.get(SPOTLIGHT_LOCAL_YAW);
                targetLocalPitch = this.dataTracker.get(SPOTLIGHT_LOCAL_PITCH);
            }

            spot.localYaw = MathHelper.lerpAngleDegrees(smoothFactor, spot.localYaw, targetLocalYaw);
            spot.localPitch = MathHelper.lerp(smoothFactor, spot.localPitch, targetLocalPitch);

            float finalWorldYaw = this.getYaw() + spot.localYaw;
            float finalWorldPitch = this.getPitch() + spot.localPitch;

            Vec3d dir = Vec3d.fromPolar(finalWorldPitch, finalWorldYaw).normalize().negate();
            float upX = 0.0F;
            float upY = Math.abs(dir.y) > 0.999 ? 0.0F : 1.0F;
            float upZ = Math.abs(dir.y) > 0.999 ? 1.0F : 0.0F;

            spot.data.getOrientationMutable()
                    .identity()
                    .lookAlong((float) dir.x, (float) dir.y, (float) dir.z, upX, upY, upZ);
        }
    }


    private void updateThrusters() {
        if (!this.getWorld().isClient) return;
        var client = MinecraftClient.getInstance();
        if (client.world == null) return;

        if (this.isCrashed()) {
            if (!this.thrusterEmitters.isEmpty()) {
                for (ParticleEmitter e : this.thrusterEmitters) e.remove();
                this.thrusterEmitters.clear();
            }
            return;
        }

        boolean anyRemoved = false;
        for (ParticleEmitter e : this.thrusterEmitters) {
            if (e.isRemoved()) { anyRemoved = true; break; }
        }
        if (anyRemoved) {
            for (ParticleEmitter e : this.thrusterEmitters) e.remove();
            this.thrusterEmitters.clear();
        }

        float yawRad   = -this.getYaw()   * MathHelper.RADIANS_PER_DEGREE;
        float pitchRad = -this.getPitch() * MathHelper.RADIANS_PER_DEGREE;

        // Quaternionf uses the opposite pitch sign to Vec3d.rotateX, so negate
        // pitchRad here. Yaw conventions agree, so yawRad is used as-is.
        Quaternionf emitterRotation = new Quaternionf()
                .rotateY(yawRad)
                .rotateX(-pitchRad);

        if (this.thrusterEmitters.isEmpty()) {
            if (this.creationCooldown-- > 0) return;

            var renderer = VeilRenderSystem.renderer();
            if (renderer == null) return;
            var manager = renderer.getParticleManager();
            if (manager == null) return;
            if (manager.getLevel() == null) {
                this.creationCooldown = 5;
                return;
            }

            boolean failed = false;
            for (EmitterSlot slot : EMITTER_SLOTS) {
                ParticleEmitter emitter = manager.createEmitter(slot.id());
                if (emitter == null) {
                    System.err.println("[Monsoon] createEmitter returned null for " + slot.id());
                    failed = true;
                    break;
                }
                emitter.setAttachedEntity(this);
                emitter.setPosition(slot.offset().rotateX(pitchRad).rotateY(yawRad));
                emitter.setRotation(emitterRotation);
                manager.addParticleSystem(emitter);
                this.thrusterEmitters.add(emitter);
            }

            if (failed) {
                for (ParticleEmitter e : this.thrusterEmitters) e.remove();
                this.thrusterEmitters.clear();
                this.creationCooldown = 20;
                return;
            }
        }

        for (int i = 0; i < this.thrusterEmitters.size() && i < EMITTER_SLOTS.size(); i++) {
            ParticleEmitter emitter = this.thrusterEmitters.get(i);
            Vec3d rotatedOffset = EMITTER_SLOTS.get(i).offset().rotateX(pitchRad).rotateY(yawRad);
            emitter.setPosition(rotatedOffset);
            emitter.setRotation(emitterRotation);
        }
    }

    @Override
    public void onRemoved() {
        super.onRemoved();
        if (this.getWorld().isClient) {
            this.freeSpotlights();

            for (ParticleEmitter emitter : this.thrusterEmitters) {
                emitter.remove();
            }
            this.thrusterEmitters.clear();
        }
    }

    public void rotatePart(AirshipPart part, float x, float y) {
        Vec3d rel = part.getAbsolutePosition().subtract(part.getAbsolutePivot());
        rel = rel.rotateX(x).rotateY(y);
        Vec3d transformedPos = part.getAbsolutePivot().subtract(part.getAbsolutePosition()).add(rel);
        part.move(transformedPos);
    }

    private void updateMovement() {
        if (this.hasPassengers()) {
            float f = 0.0F;
            float g = 0.0F;
            double airshipVelocity = this.getVelocity().horizontalLength() / 80.0F;
            if (this.pressingLeft) {
                this.yawVelocity = (float)Math.max(-0.1, this.yawVelocity - airshipVelocity);
            }

            if (this.pressingRight) {
                this.yawVelocity = (float)Math.min(0.1, this.yawVelocity + airshipVelocity);
            }

            if (this.pressingUp) {
                g += 5.0E-4F;
            }

            if (this.pressingDown) {
                g -= 5.0E-4F;
            }

            if (this.pressingForward) {
                f += 0.001F;
            }

            if (this.pressingBack) {
                f -= 0.001F;
            }

            if (g < 0.0F) {
                for (AirshipPart part : this.parts) {
                    if (part.wouldCollideWithBlocks(this.getVelocity().add(MathHelper.sin(-this.getYaw() * ((float)Math.PI / 180F)) * f, g, MathHelper.cos(this.getYaw() * ((float)Math.PI / 180F)) * f), 0.0F, this.getYaw() + this.yawVelocity, 0.0F)) {
                        if (this.getVelocity().length() != 0.0F) {
                            AirshipCollidePayload payload = new AirshipCollidePayload((float)this.getVelocity().length());
                            ClientPlayNetworking.send(payload);
                        }

                        this.setVelocity(0.0F, 0.0F, 0.0F);
                        this.yawVelocity = 0.0F;
                        return;
                    }
                }

                this.setYaw(this.getYaw() + this.yawVelocity);
                if (this.getVelocity().horizontalLength() < 0.4) {
                    this.setVelocity(this.getVelocity().add(MathHelper.sin(-this.getYaw() * ((float)Math.PI / 180F)) * f, g, MathHelper.cos(this.getYaw() * ((float)Math.PI / 180F)) * f));
                }
            }
        }
    }

    public boolean shouldRender(double distance) {
        return true;
    }

    public boolean shouldRender(double cameraX, double cameraY, double cameraZ) {
        return true;
    }

    public boolean hasCustomName() {
        return false;
    }

    public void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.contains("Crashed")) {
            this.setCrashed(nbt.getBoolean("Crashed"));
        }
        if (nbt.contains("Spotlight")) {
            this.setSpotlight(nbt.getBoolean("Spotlight"));
        }
        if (nbt.contains("SpotlightYaw")) {
            this.dataTracker.set(SPOTLIGHT_LOCAL_YAW, nbt.getFloat("SpotlightYaw"));
        }
        if (nbt.contains("SpotlightPitch")) {
            this.dataTracker.set(SPOTLIGHT_LOCAL_PITCH, nbt.getFloat("SpotlightPitch"));
        }
    }

    public void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putBoolean("Crashed", this.isCrashed());
        nbt.putBoolean("Spotlight", this.isSpotlight());
        nbt.putFloat("SpotlightYaw", this.dataTracker.get(SPOTLIGHT_LOCAL_YAW));
        nbt.putFloat("SpotlightPitch", this.dataTracker.get(SPOTLIGHT_LOCAL_PITCH));
    }

    public void onSpawnPacket(EntitySpawnS2CPacket packet) {
        super.onSpawnPacket(packet);
        AirshipPart[] entityParts = this.getEntityParts();

        for (int i = 1; i < entityParts.length; i++) {
            entityParts[i].setId(i + packet.getEntityId());
        }
    }

    public AirshipPart[] getEntityParts() {
        return this.parts;
    }

    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int interpolationSteps) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.airshipYaw = yaw;
        this.airshipPitch = pitch;
        this.lerpSteps = 10;
    }

    public Direction getMovementDirection() {
        return this.getHorizontalFacing().rotateYClockwise();
    }

    private void lerpTick() {
        if (this.isLogicalSideForUpdatingMovement()) {
            this.lerpSteps = 0;
            this.updateTrackedPosition(this.getX(), this.getY(), this.getZ());
        }

        if (this.lerpSteps > 0) {
            double d = this.getX() + (this.x - this.getX()) / this.lerpSteps;
            double e = this.getY() + (this.y - this.getY()) / this.lerpSteps;
            double f = this.getZ() + (this.z - this.getZ()) / this.lerpSteps;
            double g = MathHelper.wrapDegrees(this.airshipYaw - this.getYaw());
            this.setYaw(this.getYaw() + (float)g / (float)this.lerpSteps);
            this.setPitch(this.getPitch() + (float)(this.airshipPitch - this.getPitch()) / (float)this.lerpSteps);
            --this.lerpSteps;
            this.setPosition(d, e, f);
            this.setRotation(this.getYaw(), this.getPitch());
        }

    }

    private void updateVelocity() {
        float velocityDecay = 0.999F;
        Vec3d vec3d = this.getVelocity();
        this.setVelocity(vec3d.x * velocityDecay, vec3d.y * velocityDecay, vec3d.z * velocityDecay);
        this.yawVelocity *= velocityDecay;
    }

    public void updatePassengerPosition(Entity passenger, PositionUpdater positionUpdater) {
        if (this.hasPassenger(passenger)) {
            float offset = passenger.equals(this.getFirstPassenger()) ? 0.0F : 2.0F;
            if (this.getPassengerList().indexOf(passenger) % 2 == 0) {
                offset *= -1.0F;
            }

            Vec3d vec3d = new Vec3d(passenger.equals(this.getFirstPassenger()) ? 32.5F : 31.5F, -6.0F, offset).rotateY(-this.getYaw() * ((float)Math.PI / 180F) - ((float)Math.PI / 2F));
            passenger.setPosition(this.getX() + vec3d.x, this.getY() + vec3d.y, this.getZ() + vec3d.z);
            passenger.setYaw(passenger.getYaw() + this.yawVelocity);
            passenger.setHeadYaw(passenger.getHeadYaw() + this.yawVelocity);
        }
    }

    public Vec3d updatePassengerForDismount(LivingEntity passenger) {
        Vec3d localOffset = new Vec3d(10.5, 2.0, 19.5)
                .rotateY(-this.getYaw() * MathHelper.RADIANS_PER_DEGREE);
        return this.getPos().add(localOffset);
    }

    protected void copyEntityData(Entity entity) {
        entity.setBodyYaw(this.getYaw());
        entity.setYaw(entity.getYaw());
        entity.setHeadYaw(entity.getYaw());
    }

    public void onPassengerLookAround(Entity passenger) {
        this.copyEntityData(passenger);
    }

    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengerList().size() < getMaxPassengers();
    }

    protected static int getMaxPassengers() {
        return 3;
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof LivingEntity living ? living : null;
    }

    public void setInputs(boolean pressingLeft, boolean pressingRight, boolean pressingForward, boolean pressingBack, boolean pressingDown, boolean pressingUp) {
        this.pressingLeft = pressingLeft;
        this.pressingRight = pressingRight;
        this.pressingForward = pressingForward;
        this.pressingBack = pressingBack;
        this.pressingDown = pressingDown;
        this.pressingUp = pressingUp;
    }

    public Box getVisibilityBoundingBox() {
        return this.VISIBLE_DIMENSIONS.getBoxAt(this.getPos());
    }

    public void setCrashed(boolean crashed) {
        this.dataTracker.set(CRASHED, crashed);
    }

    public boolean isCrashed() {
        return this.dataTracker.get(CRASHED);
    }

    public void setSpotlight(boolean spotlight) {
        this.dataTracker.set(SPOTLIGHT, spotlight);
    }

    public boolean isSpotlight() {
        return this.dataTracker.get(SPOTLIGHT);
    }
}