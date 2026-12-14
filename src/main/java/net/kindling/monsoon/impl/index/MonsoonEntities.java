package net.kindling.monsoon.impl.index;

import net.acoyt.acornlib.api.registrants.EntityTypeRegistrant;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.kindling.monsoon.impl.Monsoon;
import net.kindling.monsoon.impl.client.entity.render.AirshipEntityRenderer;
import net.kindling.monsoon.impl.entity.AirshipEntity;
import net.kindling.monsoon.impl.entity.SeatEntity;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;

@SuppressWarnings("all")
public interface MonsoonEntities {
    EntityTypeRegistrant ENTITIES = new EntityTypeRegistrant(Monsoon.MOD_ID);

    EntityType AIRSHIP = ENTITIES.register("airship", EntityType.Builder.create(AirshipEntity::new, SpawnGroup.MISC).maxTrackingRange(128).dimensions(0.0F, 0.0F).build());
    EntityType SEAT = ENTITIES.register("seat", EntityType.Builder.create(SeatEntity::new, SpawnGroup.MISC).dimensions(1, 1));

    static void init() {
        //
    }

    static void clientInit() {
        EntityRendererRegistry.register(AIRSHIP, AirshipEntityRenderer::new);
        EntityRendererRegistry.register(SEAT, EmptyEntityRenderer::new);
    }
}
