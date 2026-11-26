package net.kindling.monsoon.impl.client.entity.model;

import net.kindling.monsoon.impl.entity.AirshipEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;

@SuppressWarnings("ALL")
public class AirshipEntityModel<T extends AirshipEntity> extends EntityModel<T> {
    private final ModelPart body;
    private final ModelPart front_wings;
    private final ModelPart right_front;
    private final ModelPart left_front;
    private final ModelPart back_wings;
    private final ModelPart left_back;
    private final ModelPart right_back;
    private final ModelPart steering_wing;
    private final ModelPart cockpit;
    private final ModelPart stairs;

    public AirshipEntityModel(ModelPart root) {
        this.body = root.getChild("body");
        this.front_wings = this.body.getChild("front_wings");
        this.right_front = this.front_wings.getChild("right_front");
        this.left_front = this.front_wings.getChild("left_front");
        this.back_wings = this.body.getChild("back_wings");
        this.left_back = this.back_wings.getChild("left_back");
        this.right_back = this.back_wings.getChild("right_back");
        this.steering_wing = this.body.getChild("steering_wing");
        this.cockpit = this.body.getChild("cockpit");
        this.stairs = this.cockpit.getChild("stairs");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData body = modelPartData.addChild("body", ModelPartBuilder.create()
                        .uv(512, 265).cuboid(-32.0F, 4.0F, -150.0F, 64.0F, 32.0F, 7.0F, new Dilation(0.0F))
                        .uv(16, 32).cuboid(-48.0F, -44.0F, -143.0F, 96.0F, 96.0F, 272.0F, new Dilation(0.0F))
                        .uv(96, 208).cuboid(-48.0F, -12.0F, 129.0F, 32.0F, 32.0F, 64.0F, new Dilation(0.0F))
                        .uv(96, 208).mirrored().cuboid(16.0F, -12.0F, 129.0F, 32.0F, 32.0F, 64.0F, new Dilation(0.0F)).mirrored(false)
                        .uv(0, 0).cuboid(-32.0F, -44.0F, 129.0F, 32.0F, 32.0F, 112.0F, new Dilation(0.0F))
                        .uv(0, 0).mirrored().cuboid(0.0F, -44.0F, 129.0F, 32.0F, 32.0F, 112.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.pivot(0.0F, -73.0F, -38.0F));

        ModelPartData front_wings = body.addChild("front_wings", ModelPartBuilder.create(),
                ModelTransform.pivot(0.0F, 37.0F, -111.0F));

        ModelPartData right_front = front_wings.addChild("right_front", ModelPartBuilder.create(),
                ModelTransform.pivot(-45.0F, 0.0F, 1.0F));

        ModelPartData cube_r1 = right_front.addChild("cube_r1", ModelPartBuilder.create()
                        .uv(264, 198).cuboid(-64.0F, -72.5894F, -139.4716F, 6.0F, 68.0F, 6.0F, new Dilation(0.0F)),
                ModelTransform.of(45.0F, 60.0F, 148.0F, 0.7854F, 0.0F, 1.5708F));

        ModelPartData cube_r2 = right_front.addChild("cube_r2", ModelPartBuilder.create()
                        .uv(0, 140).cuboid(-61.0F, 50.0F, 48.0F, 0.0F, 92.0F, 40.0F, new Dilation(0.0F)),
                ModelTransform.of(45.0F, 60.0F, 148.0F, -1.5708F, 0.0F, 1.5708F));

        ModelPartData left_front = front_wings.addChild("left_front", ModelPartBuilder.create(),
                ModelTransform.pivot(45.0F, 0.0F, 3.0F));

        ModelPartData cube_r3 = left_front.addChild("cube_r3", ModelPartBuilder.create()
                        .uv(264, 198).mirrored().cuboid(58.0F, -72.5894F, -139.4716F, 6.0F, 68.0F, 6.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(-45.0F, 60.0F, 146.0F, 0.7854F, 0.0F, -1.5708F));

        ModelPartData cube_r4 = left_front.addChild("cube_r4", ModelPartBuilder.create()
                        .uv(0, 140).mirrored().cuboid(61.0F, 50.0F, 48.0F, 0.0F, 92.0F, 40.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(-45.0F, 60.0F, 146.0F, -1.5708F, 0.0F, -1.5708F));

        ModelPartData back_wings = body.addChild("back_wings", ModelPartBuilder.create(),
                ModelTransform.pivot(0.0F, 37.0F, 33.0F));

        ModelPartData left_back = back_wings.addChild("left_back", ModelPartBuilder.create(),
                ModelTransform.pivot(45.0F, 0.0F, 0.0F));

        ModelPartData cube_r5 = left_back.addChild("cube_r5", ModelPartBuilder.create()
                        .uv(264, 198).mirrored().cuboid(58.0F, 27.1127F, -39.7696F, 6.0F, 68.0F, 6.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(-45.0F, 60.0F, 5.0F, 0.7854F, 0.0F, -1.5708F));

        ModelPartData cube_r6 = left_back.addChild("cube_r6", ModelPartBuilder.create()
                        .uv(0, 140).mirrored().cuboid(61.0F, -91.0F, 48.0F, 0.0F, 92.0F, 40.0F, new Dilation(0.0F)).mirrored(false),
                ModelTransform.of(-45.0F, 60.0F, 5.0F, -1.5708F, 0.0F, -1.5708F));

        ModelPartData right_back = back_wings.addChild("right_back", ModelPartBuilder.create(),
                ModelTransform.pivot(-45.0F, 0.0F, 0.0F));

        ModelPartData cube_r7 = right_back.addChild("cube_r7", ModelPartBuilder.create()
                        .uv(264, 198).cuboid(-64.0F, 27.1127F, -39.7696F, 6.0F, 68.0F, 6.0F, new Dilation(0.0F)),
                ModelTransform.of(45.0F, 60.0F, 5.0F, 0.7854F, 0.0F, 1.5708F));

        ModelPartData cube_r8 = right_back.addChild("cube_r8", ModelPartBuilder.create()
                        .uv(0, 140).cuboid(-61.0F, -91.0F, 48.0F, 0.0F, 92.0F, 40.0F, new Dilation(0.0F)),
                ModelTransform.of(45.0F, 60.0F, 5.0F, -1.5708F, 0.0F, 1.5708F));

        ModelPartData steering_wing = body.addChild("steering_wing", ModelPartBuilder.create()
                        .uv(480, 7).cuboid(0.0F, 0.0F, 3.0F, 0.0F, 55.0F, 73.0F, new Dilation(0.0F))
                        .uv(240, 198).cuboid(-3.0F, 0.0F, -3.0F, 6.0F, 57.0F, 6.0F, new Dilation(0.0F)),
                ModelTransform.pivot(0.0F, 84.0F, -66.0F));

        ModelPartData cockpit = body.addChild("cockpit", ModelPartBuilder.create()
                        .uv(480, 80).cuboid(-32.0F, -1.0F, -21.0F, 64.0F, 32.0F, 96.0F, new Dilation(0.0F))
                        .uv(480, 0).cuboid(-32.0F, -1.0F, -69.0F, 64.0F, 32.0F, 48.0F, new Dilation(0.0F))
                        .uv(64, 144).cuboid(-32.0F, -2.0F, -69.0F, 64.0F, 1.0F, 48.0F, new Dilation(0.0F))
                        .uv(576, 208).cuboid(-32.0F, 30.0F, -69.0F, 64.0F, 1.0F, 48.0F, new Dilation(0.0F)),
                ModelTransform.pivot(0.0F, 53.0F, -58.0F));

        ModelPartData stairs = cockpit.addChild("stairs", ModelPartBuilder.create()
                        .uv(480, 256).cuboid(-4.0F, 2.0F, 4.0F, 8.0F, 4.0F, 4.0F, new Dilation(0.0F))
                        .uv(480, 256).cuboid(-4.0F, 6.0F, 8.0F, 8.0F, 4.0F, 4.0F, new Dilation(0.0F))
                        .uv(480, 256).cuboid(-4.0F, 10.0F, 12.0F, 8.0F, 4.0F, 4.0F, new Dilation(0.0F)),
                ModelTransform.pivot(0.0F, 29.0F, 71.0F));

        ModelPartData cube_r9 = stairs.addChild("cube_r9", ModelPartBuilder.create()
                        .uv(480, 264).cuboid(-5.0F, -29.0416F, -9.6569F, 10.0F, 23.0F, 4.0F, new Dilation(0.0F)),
                ModelTransform.of(0.0F, 15.0F, 25.0F, 0.7854F, 0.0F, 0.0F));

        return TexturedModelData.of(modelData, 800, 400);
    }

    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        //
    }

    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.body.render(matrices, vertices, light, overlay, color);
    }
}