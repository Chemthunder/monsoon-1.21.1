package net.kindling.monsoon.impl.networking.c2s;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kindling.monsoon.impl.entity.SeatEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public record ShipControlPayload(float yawDeg, float pitchDeg, float roll, float descend) implements CustomPayload {
    public static final CustomPayload.Id<ShipControlPayload> ID =
            new CustomPayload.Id<>(Identifier.of("monsoon", "ship_control"));

    public static final PacketCodec<RegistryByteBuf, ShipControlPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.FLOAT, ShipControlPayload::yawDeg,
            PacketCodecs.FLOAT, ShipControlPayload::pitchDeg,
            PacketCodecs.FLOAT, ShipControlPayload::roll,
            PacketCodecs.FLOAT, ShipControlPayload::descend,
            ShipControlPayload::new
    );

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }

    public static class Receiver implements ServerPlayNetworking.PlayPayloadHandler<ShipControlPayload> {
        @Override
        public void receive(ShipControlPayload payload, ServerPlayNetworking.Context context) {
            ServerPlayerEntity player = context.player();
            if (player.getVehicle() instanceof SeatEntity seat && seat.getFirstPassenger() == player) {
                seat.setPilotInput(payload.yawDeg(), payload.pitchDeg(), payload.roll(), payload.descend());
            }
        }
    }
}