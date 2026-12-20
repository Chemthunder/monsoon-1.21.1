package net.kindling.monsoon.impl.index;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kindling.monsoon.impl.networking.c2s.ShipControlPayload;
import net.kindling.monsoon.impl.networking.c2s.FlashlightTogglePayload;

public interface MonsoonNetworking {
    static void registerTypes() {
        PayloadTypeRegistry.playC2S().register(FlashlightTogglePayload.ID, FlashlightTogglePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ShipControlPayload.ID, ShipControlPayload.CODEC);
    }

    static void registerC2SPackets() {
        ServerPlayNetworking.registerGlobalReceiver(FlashlightTogglePayload.ID, new FlashlightTogglePayload.Receiver());
        ServerPlayNetworking.registerGlobalReceiver(ShipControlPayload.ID, new ShipControlPayload.Receiver());
    }

    static void registerS2CPackets() {}
}