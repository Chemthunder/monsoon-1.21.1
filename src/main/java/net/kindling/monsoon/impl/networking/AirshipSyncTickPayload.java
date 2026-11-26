package net.kindling.monsoon.impl.networking;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kindling.monsoon.impl.Monsoon;
import net.kindling.monsoon.impl.entity.AirshipEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

@SuppressWarnings("ALL")
public record AirshipSyncTickPayload(int entityId, float movement, float rotation) implements CustomPayload {
    public static final Id<AirshipSyncTickPayload> ID = new Id<>(Monsoon.id("sync_tick"));
    public static final PacketCodec<RegistryByteBuf, AirshipSyncTickPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.INTEGER,
            AirshipSyncTickPayload::entityId,
            PacketCodecs.FLOAT,
            AirshipSyncTickPayload::movement,
            PacketCodecs.FLOAT,
            AirshipSyncTickPayload::rotation,
            AirshipSyncTickPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public static class Receiver implements ServerPlayNetworking.PlayPayloadHandler<AirshipSyncTickPayload> {
        public void receive(AirshipSyncTickPayload payload, ServerPlayNetworking.Context context) {
            context.server().execute(() -> {
                if (context.player().getServerWorld().getEntityById(payload.entityId) != null) {
                    AirshipEntity entity = (AirshipEntity)context.player().getServerWorld().getEntityById(payload.entityId);
                    entity.getDataTracker().set(AirshipEntity.MOVEMENT, payload.movement);
                    entity.getDataTracker().set(AirshipEntity.ROTATION_TARGET, payload.rotation);
                    entity.yawVelocity = payload.rotation;
                }
            });
        }
    }
}