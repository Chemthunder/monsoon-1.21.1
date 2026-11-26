package net.kindling.monsoon.impl;

import com.mojang.logging.LogUtils;
import eu.midnightdust.lib.config.MidnightConfig;
import net.acoyt.acornlib.api.ALib;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kindling.monsoon.compat.MonsoonConfig;
import net.kindling.monsoon.impl.index.*;
import net.kindling.monsoon.impl.module.AccretionDiscModuleRegistration;
import net.kindling.monsoon.impl.networking.AirshipCollidePayload;
import net.kindling.monsoon.impl.networking.AirshipSyncRotationPayload;
import net.kindling.monsoon.impl.networking.AirshipSyncTickPayload;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;

public class Monsoon implements ModInitializer {
    public static final String MOD_ID = "monsoon";
    public static final Logger LOGGER = LogUtils.getLogger();

    public void onInitialize() {
        /* AcornLib */
        ALib.registerModMenu(MOD_ID, 0xFF233e37);
        MidnightConfig.init(MOD_ID, MonsoonConfig.class);

        /* Initialization */
        MonsoonBlockEntities.init();
        MonsoonBlocks.init();
        MonsoonEntities.init();
        MonsoonItemGroups.init();
        MonsoonItems.init();
        MonsoonSoundEvents.init();

        /* Networking */
        MonsoonNetworking.registerTypes();
        MonsoonNetworking.registerC2SPackets();

        PayloadTypeRegistry.playC2S().register(AirshipSyncTickPayload.ID, AirshipSyncTickPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(AirshipCollidePayload.ID, AirshipCollidePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AirshipSyncRotationPayload.ID, AirshipSyncRotationPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(AirshipSyncTickPayload.ID, new AirshipSyncTickPayload.Receiver());
        ServerPlayNetworking.registerGlobalReceiver(AirshipCollidePayload.ID, new AirshipCollidePayload.Receiver());

        /* Events */
        AccretionDiscModuleRegistration.init();

        LOGGER.info("Monsoons are brewing...");
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
