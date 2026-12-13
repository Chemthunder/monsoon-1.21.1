package net.kindling.monsoon.impl.client.event;

import foundry.veil.api.client.render.MatrixStack;
import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.light.data.AreaLightData;
import foundry.veil.api.client.render.light.renderer.LightRenderHandle;
import foundry.veil.api.event.VeilRenderLevelStageEvent;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.kindling.monsoon.impl.cca.entity.PlayerGameComponent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.render.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;

import java.util.Map;
import java.util.UUID;

public class FlashlightEvents {
    public static Map<UUID, LightRenderHandle<AreaLightData>> flashlights = new Object2ObjectOpenHashMap<>();

    private static final Map<UUID, FlashlightState> states = new Object2ObjectOpenHashMap<>();

    private static class FlashlightState {
        float prevYaw;
        float prevPitch;
        float yawVel;
        float pitchVel;
        float walkTime;
        float idleTime;
        boolean initialized = false;
    }

    public static class Render implements VeilRenderLevelStageEvent {
        @Override
        public void onRenderLevelStage(Stage stage, WorldRenderer levelRenderer, VertexConsumerProvider.Immediate bufferSource, MatrixStack matrixStack, Matrix4fc frustumMatrix, Matrix4fc projectionMatrix, int renderTick, RenderTickCounter deltaTracker, Camera camera, Frustum frustum) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null) return;

            if (stage == Stage.AFTER_SKY) {
                float partialTicks = deltaTracker.getTickDelta(false);
                float dt = Math.min(deltaTracker.getLastFrameDuration(), 0.05F); // Clamp dt to prevent lag-spike snaps

                for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
                    if (player == null) continue;

                    PlayerGameComponent playerComponent = PlayerGameComponent.KEY.get(player);
                    if (playerComponent.isFlashlight()) {
                        FlashlightState state = states.computeIfAbsent(player.getUuid(), u -> new FlashlightState());

                        float yaw = player.getYaw(partialTicks);
                        float pitch = player.getPitch(partialTicks);

                        if (!state.initialized) {
                            state.prevYaw = yaw;
                            state.prevPitch = pitch;
                            state.initialized = true;
                        }

                        float deltaYaw = MathHelper.wrapDegrees(yaw - state.prevYaw);
                        float deltaPitch = pitch - state.prevPitch;
                        state.prevYaw = yaw;
                        state.prevPitch = pitch;

                        float velDecay = 1.0F - (float) Math.exp(-14.0 * dt);
                        state.yawVel = MathHelper.lerp(velDecay, state.yawVel, deltaYaw);
                        state.pitchVel = MathHelper.lerp(velDecay, state.pitchVel, deltaPitch);

                        Vec3d velocity = player.getVelocity();
                        float horizSpeed = (float) Math.hypot(velocity.x, velocity.z);
                        boolean grounded = player.isOnGround();

                        state.idleTime += dt;
                        if (grounded && horizSpeed > 0.01F) {
                            state.walkTime += dt * Math.min(horizSpeed * 32.0F, 14.0F);
                        }

                        float bobIntensity = grounded ? MathHelper.clamp(horizSpeed * 4.5F, 0.0F, 1.0F) : 0.0F;
                        float walkX = MathHelper.cos(state.walkTime * 0.5F) * 0.035F * bobIntensity;
                        float walkY = Math.abs(MathHelper.sin(state.walkTime * 0.5F)) * -0.045F * bobIntensity;

                        Vec3d look = player.getRotationVec(partialTicks);
                        Vec3d worldUp = new Vec3d(0.0, 1.0, 0.0);
                        Vec3d right = look.crossProduct(worldUp);
                        if (right.lengthSquared() < 1.0E-5) {
                            right = new Vec3d(1.0, 0.0, 0.0);
                        } else {
                            right = right.normalize();
                        }
                        Vec3d up = right.crossProduct(look).normalize();

                        float handSign = player.getMainArm() == Arm.RIGHT ? 1.0F : -1.0F;
                        float sideOffset = (0.24F * handSign) + walkX;
                        float verticalOffset = -0.18F + walkY;
                        float forwardOffset = 0.35F;

                        Vec3d targetPos = player.getCameraPosVec(partialTicks)
                                .add(look.multiply(forwardOffset))
                                .add(right.multiply(sideOffset))
                                .add(up.multiply(verticalOffset));

                        Vec3d aimedLook = look
                                .add(right.multiply(walkX * 0.65F - state.yawVel * 0.004F))
                                .add(up.multiply(walkY * 0.65F + state.pitchVel * 0.004F))
                                .normalize();

                        Quaternionf goal = new Quaternionf().lookAlong(
                                new Vector3f((float) -aimedLook.x, (float) -aimedLook.y, (float) -aimedLook.z),
                                new Vector3f(0.0F, 1.0F, 0.0F)
                        );
                        goal.rotateZ(MathHelper.clamp(-state.yawVel * 0.015F, -0.25F, 0.25F));

                        LightRenderHandle<AreaLightData> handle = flashlights.get(player.getUuid());
                        if (handle == null || !handle.isValid()) {
                            AreaLightData flashLight = new AreaLightData();
                            flashLight.setBrightness(1.5F);
                            flashLight.setColor(0xDEA97E);
                            flashLight.setDistance(75.0F);
                            flashLight.setAngle(0.7F);
                            flashLight.setSize(0.7F, 0.7F);
                            flashLight.setOcclusionEnabled(true);
                            flashLight.getPosition().set(targetPos.x, targetPos.y, targetPos.z);
                            flashLight.getOrientation().set(goal);

                            player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5F, 1.0F);
                            handle = VeilRenderSystem.renderer().getLightRenderer().addLight(flashLight);
                            flashlights.put(player.getUuid(), handle);
                        }

                        AreaLightData flashLight = handle.getLightData();

                        float posSmooth = 1.0F - (float) Math.exp(-24.0 * dt);
                        float rotSmooth = 1.0F - (float) Math.exp(-13.0 * dt);

                        flashLight.getPosition().lerp(new Vector3d(targetPos.x, targetPos.y, targetPos.z), posSmooth);
                        flashLight.getOrientation().slerp(goal, rotSmooth).normalize();

                        handle.markDirty();
                    }
                }

                var iterator = flashlights.entrySet().iterator();
                while (iterator.hasNext()) {
                    var entry = iterator.next();
                    PlayerEntity playerByUuid = client.world.getPlayerByUuid(entry.getKey());
                    if (playerByUuid == null || !PlayerGameComponent.KEY.get(playerByUuid).isFlashlight()) {
                        if (playerByUuid != null) {
                            playerByUuid.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5F, 1.0F);
                        }
                        entry.getValue().free();
                        states.remove(entry.getKey());
                        iterator.remove();
                    }
                }
            }
        }
    }

    public static class Disconnect implements ClientPlayConnectionEvents.Disconnect {
        @Override
        public void onPlayDisconnect(ClientPlayNetworkHandler handler, MinecraftClient client) {
            flashlights.values().forEach(LightRenderHandle::free);
            flashlights.clear();
            states.clear();
        }
    }
}
