package net.kindling.monsoon.impl.networking;

import com.nitron.nitrogen.util.interfaces.ScreenShaker;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kindling.monsoon.impl.Monsoon;
import net.kindling.monsoon.impl.index.MonsoonDimensions;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

@SuppressWarnings("ALL")
public record AirshipCollidePayload(float velocityLength) implements CustomPayload {
    public static final Id<AirshipCollidePayload> ID = new Id<>(Monsoon.id("collide"));
    public static final PacketCodec<RegistryByteBuf, AirshipCollidePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.FLOAT,
            AirshipCollidePayload::velocityLength,
            AirshipCollidePayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public static class Receiver implements ServerPlayNetworking.PlayPayloadHandler<AirshipCollidePayload> {
        @Override
        public void receive(AirshipCollidePayload payload, ServerPlayNetworking.Context context) {
            context.server().execute(() -> {
                context.server().getWorld(MonsoonDimensions.AIRSHIP).getPlayers().forEach(player -> {
                    if (player instanceof ScreenShaker shaker) {
                        shaker.addScreenShake(payload.velocityLength * 2, Math.round(3 * payload.velocityLength));
                    }
                });
            });
        }
    }
}