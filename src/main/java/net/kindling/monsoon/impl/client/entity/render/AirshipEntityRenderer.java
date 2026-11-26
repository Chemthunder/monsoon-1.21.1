package net.kindling.monsoon.impl.client.entity.render;

import net.kindling.monsoon.impl.Monsoon;
import net.kindling.monsoon.impl.client.entity.model.AirshipEntityModel;
import net.kindling.monsoon.impl.client.entity.model.LightBeamModel;
import net.kindling.monsoon.impl.entity.AirshipEntity;
import net.kindling.monsoon.impl.index.client.MonsoonModelLayers;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Vector3f;

public class AirshipEntityRenderer extends EntityRenderer<AirshipEntity> {
    public final AirshipEntityModel<AirshipEntity> airshipEntityModel;
    public final LightBeamModel beamModel;

    public AirshipEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.airshipEntityModel = new AirshipEntityModel<>(ctx.getPart(MonsoonModelLayers.AIRSHIP));
        this.beamModel = new LightBeamModel(ctx.getPart(MonsoonModelLayers.LIGHT_BEAM));
    }

    @Override
    public void render(AirshipEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - yaw));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-MathHelper.lerp(tickDelta, entity.prevPitch, entity.getPitch())));

        if (!entity.isInvisibleTo(MinecraftClient.getInstance().player)) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            matrices.scale(3.4F, 3.4F, 3.4F);
            this.airshipEntityModel.render(
                    matrices,
                    vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(this.getTexture(entity))),
                    light,
                    OverlayTexture.DEFAULT_UV,
                    0xFFFFFF
            );
            matrices.pop();

            if (!entity.isCrashed()) {
                if (entity.getWorld().isNight()) {
                    matrices.push();
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
                    matrices.scale(3.4F, 3.4F, 3.4F);
                    this.airshipEntityModel.render(
                            matrices,
                            vertexConsumers.getBuffer(RenderLayer.getEyes(Monsoon.id("textures/entity/airship/lights.png"))),
                            15728640,
                            OverlayTexture.DEFAULT_UV,
                            0xFFFFFF
                    );
                    matrices.pop();

                    // Cockpit Lights
                    matrices.push();
                    matrices.scale(1.7F, 1.7F, 1.7F);
                    matrices.translate(2.68F, 2.7F, -16.07F);
                    matrices.scale(-1.0F, -1.0F, -1.0F);
                    this.renderBeam(entity, matrices, vertexConsumers, 0.0F, 1.0F, 0.5F, 0.25F, 0.0F, new Vector3f(255 / 255F, 233 / 255F, 146 / 255F), new Vector3f(255 / 255F, 150 / 255F, 146 / 255F));
                    matrices.pop();

                    matrices.push();
                    matrices.scale(1.7F, 1.7F, 1.7F);
                    matrices.translate(-2.68F, 2.7F, -16.07F);
                    matrices.scale(-1.0F, -1.0F, -1.0F);
                    this.renderBeam(entity, matrices, vertexConsumers, 0.0F, 1.0F, 0.5F, 0.25F, 0.0F, new Vector3f(255 / 255F, 233 / 255F, 146 / 255F), new Vector3f(255 / 255F, 150 / 255F, 146 / 255F));
                    matrices.pop();

                    matrices.push();
                    matrices.scale(1.7F, 1.7F, 1.7F);
                    matrices.translate(2.68F, 2.7F, -19.19F);
                    matrices.scale(-1.0F, -1.0F, -1.0F);
                    this.renderBeam(entity, matrices, vertexConsumers, 0.0F, 1.0F, 0.5F, 0.25F, 0.0F, new Vector3f(255 / 255F, 233 / 255F, 146 / 255F), new Vector3f(255 / 255F, 150 / 255F, 146 / 255F));
                    matrices.pop();

                    matrices.push();
                    matrices.scale(1.7F, 1.7F, 1.7F);
                    matrices.translate(-2.68F, 2.7F, -19.19F);
                    matrices.scale(-1.0F, -1.0F, -1.0F);
                    this.renderBeam(entity, matrices, vertexConsumers, 0.0F, 1.0F, 0.5F, 0.25F, 0.0F, new Vector3f(255 / 255F, 233 / 255F, 146 / 255F), new Vector3f(255 / 255F, 150 / 255F, 146 / 255F));
                    matrices.pop();
                }

                // Headlights
                if (entity.getWorld().isNight() || entity.isSpotlight()) {
                    matrices.push();
                    matrices.scale(1.7F, 1.7F, 1.7F);
                    matrices.translate(5.04F, 3.685F, -22.62F);
                    matrices.scale(-1.0F, -1.0F, -1.0F);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                    this.renderBeam(entity, matrices, vertexConsumers, 0.3F, 1.0F, 9.2F, 0.4F, 0.0F, new Vector3f(255 / 255F, 233 / 255F, 146 / 255F), new Vector3f(255 / 255F, 150 / 255F, 146 / 255F));
                    matrices.pop();

                    matrices.push();
                    matrices.scale(1.7F, 1.7F, 1.7F);
                    matrices.translate(3.04F, 3.685F, -22.62F);
                    matrices.scale(-1.0F, -1.0F, -1.0F);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                    this.renderBeam(entity, matrices, vertexConsumers, 0.3F, 1.0F, 11.2F, 0.4F, 0.0F, new Vector3f(255 / 255F, 233 / 255F, 146 / 255F), new Vector3f(255 / 255F, 150 / 255F, 146 / 255F));
                    matrices.pop();

                    matrices.push();
                    matrices.scale(1.7F, 1.7F, 1.7F);
                    matrices.translate(-2.94F, 3.685F, -22.62F);
                    matrices.scale(-1.0F, -1.0F, -1.0F);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                    this.renderBeam(entity, matrices, vertexConsumers, 0.3F, 1.0F, 11.2F, 0.4F, 0.0F, new Vector3f(255 / 255F, 233 / 255F, 146 / 255F), new Vector3f(255 / 255F, 150 / 255F, 146 / 255F));
                    matrices.pop();

                    matrices.push();
                    matrices.scale(1.7F, 1.7F, 1.7F);
                    matrices.translate(-4.94F, 3.685F, -22.62F);
                    matrices.scale(-1.0F, -1.0F, -1.0F);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                    this.renderBeam(entity, matrices, vertexConsumers, 0.3F, 1.0F, 9.2F, 0.4F, 0.0F, new Vector3f(255 / 255F, 233 / 255F, 146 / 255F), new Vector3f(255 / 255F, 150 / 255F, 146 / 255F));
                    matrices.pop();
                }
            }
        }

        matrices.pop();
    }

    @Override
    public Identifier getTexture(AirshipEntity entity) {
        return entity.isCrashed() ? Monsoon.id("textures/entity/airship/crashed_airship.png") : Monsoon.id("textures/entity/airship/airship.png");
    }

    @Override
    public boolean shouldRender(AirshipEntity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @SuppressWarnings("ALL")
    private void renderBeam(AirshipEntity entity, MatrixStack matrices, VertexConsumerProvider vertexConsumers, float bottomSize, float topSize, float height, float bottomAlpha, float topAlpha, Vector3f topColor, Vector3f bottomColor) {
        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getLightning());
        int light = 0xFEFEFE;
        MatrixStack.Entry entry = matrices.peek();

        // Front Face
        buffer.vertex(entry, -bottomSize, 0.0F, bottomSize).color(bottomColor.x, bottomColor.y, bottomColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, -topSize, height, topSize).color(topColor.x, topColor.y, topColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, topSize, height, topSize).color(topColor.x, topColor.y, topColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, bottomSize, 0.0F, bottomSize).color(bottomColor.x, bottomColor.y, bottomColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);

        buffer.vertex(entry, bottomSize, 0.0F, bottomSize).color(topColor.x, topColor.y, topColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, topSize, height, topSize).color(bottomColor.x, bottomColor.y, bottomColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, -topSize, height, topSize).color(bottomColor.x, bottomColor.y, bottomColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, -bottomSize, 0.0F, bottomSize).color(topColor.x, topColor.y, topColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);

        // Left Face
        buffer.vertex(entry, bottomSize, 0.0F, bottomSize).color(bottomColor.x, bottomColor.y, bottomColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, topSize, height, topSize).color(topColor.x, topColor.y, topColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, topSize, height, -topSize).color(topColor.x, topColor.y, topColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, bottomSize, 0.0F, -bottomSize).color(bottomColor.x, bottomColor.y, bottomColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);

        buffer.vertex(entry, -bottomSize, 0.0F, bottomSize).color(topColor.x, topColor.y, topColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, -topSize, height, topSize).color(bottomColor.x, bottomColor.y, bottomColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, -topSize, height, -topSize).color(bottomColor.x, bottomColor.y, bottomColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, -bottomSize, 0.0F, -bottomSize).color(topColor.x, topColor.y, topColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);

        // Back Face
        buffer.vertex(entry, bottomSize, 0.0F, -bottomSize).color(bottomColor.x, bottomColor.y, bottomColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, topSize, height, -topSize).color(topColor.x, topColor.y, topColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, -topSize, height, -topSize).color(topColor.x, topColor.y, topColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, -bottomSize, 0.0F, -bottomSize).color(bottomColor.x, bottomColor.y, bottomColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);

        buffer.vertex(entry, -bottomSize, 0.0F, -bottomSize).color(topColor.x, topColor.y, topColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, -topSize, height, -topSize).color(bottomColor.x, bottomColor.y, bottomColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, topSize, height, -topSize).color(bottomColor.x, bottomColor.y, bottomColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, bottomSize, 0.0F, -bottomSize).color(topColor.x, topColor.y, topColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);

        // Right Face
        buffer.vertex(entry, -bottomSize, 0.0F, -bottomSize).color(bottomColor.x, bottomColor.y, bottomColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, -topSize, height, -topSize).color(topColor.x, topColor.y, topColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, -topSize, height, topSize).color(topColor.x, topColor.y, topColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, -bottomSize, 0.0F, bottomSize).color(bottomColor.x, bottomColor.y, bottomColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);

        buffer.vertex(entry, bottomSize, 0.0F, -bottomSize).color(topColor.x, topColor.y, topColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, topSize, height, -topSize).color(bottomColor.x, bottomColor.y, bottomColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, topSize, height, topSize).color(bottomColor.x, bottomColor.y, bottomColor.z, topAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
        buffer.vertex(entry, bottomSize, 0.0F, bottomSize).color(topColor.x, topColor.y, topColor.z, bottomAlpha).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 1, 0);
    }
}