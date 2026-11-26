package net.kindling.monsoon.impl.client.entity.model;

import net.kindling.monsoon.impl.entity.AirshipEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;

public class LightBeamModel extends EntityModel<AirshipEntity> {
    private final ModelPart main;

    public LightBeamModel(ModelPart root) {
        this.main = root.getChild("main");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData main = modelPartData.addChild("main", ModelPartBuilder.create(),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));

        ModelPartData cube_r1 = main.addChild("cube_r1", ModelPartBuilder.create()
                        .uv(0, -36).cuboid(0.0F, -55.0F, -18.0F, 0.0F, 55.0F, 36.0F, new Dilation(0.0F)),
                ModelTransform.of(0.0F, 0.0F, -5.0F, 1.5708F, 1.3963F, 1.5708F));

        ModelPartData cube_r2 = main.addChild("cube_r2", ModelPartBuilder.create()
                        .uv(0, -36).cuboid(0.0F, -55.0F, -18.0F, 0.0F, 55.0F, 36.0F, new Dilation(0.0F)),
                ModelTransform.of(5.0F, 0.0F, 0.0F, 3.1416F, 0.0F, -2.9671F));

        ModelPartData cube_r3 = main.addChild("cube_r3", ModelPartBuilder.create()
                        .uv(0, -36).cuboid(0.0F, -55.0F, -18.0F, 0.0F, 55.0F, 36.0F, new Dilation(0.0F)),
                ModelTransform.of(0.0F, 0.0F, 5.0F, -1.5708F, -1.3963F, 1.5708F));

        ModelPartData cube_r4 = main.addChild("cube_r4", ModelPartBuilder.create()
                        .uv(0, -36).cuboid(0.0F, -55.0F, -18.0F, 0.0F, 55.0F, 36.0F, new Dilation(0.0F)),
                ModelTransform.of(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

        return TexturedModelData.of(modelData, 72, 55);
    }

    public void setAngles(AirshipEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        //
    }

    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.main.render(matrices, vertices, light, overlay, color);
    }
}