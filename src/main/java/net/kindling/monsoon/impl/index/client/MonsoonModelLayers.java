package net.kindling.monsoon.impl.index.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.kindling.monsoon.impl.Monsoon;
import net.kindling.monsoon.impl.client.block.render.SwitchBlockEntityRenderer;
import net.kindling.monsoon.impl.client.entity.model.AirshipEntityModel;
import net.kindling.monsoon.impl.client.entity.model.LightBeamModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;

@Environment(EnvType.CLIENT)
public interface MonsoonModelLayers {
    EntityModelLayer SWITCH = create("switch");
    EntityModelLayer AIRSHIP = create("airship");
    EntityModelLayer LIGHT_BEAM = create("light_beam");

    private static EntityModelLayer create(String name) {
        return new EntityModelLayer(Monsoon.id(name), "main");
    }

    static void init() {
        EntityModelLayerRegistry.registerModelLayer(AIRSHIP, AirshipEntityModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(LIGHT_BEAM, LightBeamModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(SWITCH, SwitchBlockEntityRenderer::getTexturedModelData);
    }
}
