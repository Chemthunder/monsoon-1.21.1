package net.kindling.monsoon.impl.networking;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.kindling.monsoon.impl.Monsoon;
import net.kindling.monsoon.impl.entity.AirshipEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record AirshipSyncRotationPayload(int entityId, float prevPitch, float prevYaw, float pitch, float yaw, float yawVelocity) implements CustomPayload {
    public static final Id<AirshipSyncRotationPayload> ID = new Id<>(Monsoon.id("sync_rotation"));
    public static final PacketCodec<RegistryByteBuf, AirshipSyncRotationPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.INTEGER,
            AirshipSyncRotationPayload::entityId,
            PacketCodecs.FLOAT,
            AirshipSyncRotationPayload::prevPitch,
            PacketCodecs.FLOAT,
            AirshipSyncRotationPayload::prevYaw,
            PacketCodecs.FLOAT,
            AirshipSyncRotationPayload::pitch,
            PacketCodecs.FLOAT,
            AirshipSyncRotationPayload::yaw,
            PacketCodecs.FLOAT,
            AirshipSyncRotationPayload::yawVelocity,
            AirshipSyncRotationPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public static class Receiver implements ClientPlayNetworking.PlayPayloadHandler<AirshipSyncRotationPayload> {
        public void receive(AirshipSyncRotationPayload payload, ClientPlayNetworking.Context context) {
            MinecraftClient client = context.client();
            if (client.world != null) {
                Entity entity = client.world.getEntityById(payload.entityId);
                if (entity instanceof AirshipEntity ship) {
                    ship.setYaw(payload.yaw);
                    ship.setPitch(payload.pitch);
                    ship.prevPitch = payload.prevPitch;
                    ship.prevYaw2 = payload.prevYaw;
                    ship.yawVelocity = payload.yawVelocity;
                }
            }
        }
    }
}