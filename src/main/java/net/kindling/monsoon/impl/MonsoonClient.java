package net.kindling.monsoon.impl;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.platform.VeilEventPlatform;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.kindling.monsoon.compat.AppleskinCompat;
import net.kindling.monsoon.impl.client.audio.MonsoonAudioEngine;
import net.kindling.monsoon.impl.client.event.AudioEngineEvents;
import net.kindling.monsoon.impl.client.event.CurrencyReadoutEvent;
import net.kindling.monsoon.impl.client.event.FlashlightEvents;
import net.kindling.monsoon.impl.client.event.HeldItemDisplayHudEvent;
import net.kindling.monsoon.impl.client.hud.VoiceMessageHud;
import net.kindling.monsoon.impl.client.info.BlockInfoOverlay;
import net.kindling.monsoon.impl.client.info.provider.BigSignInfoProvider;
import net.kindling.monsoon.impl.client.screen.InternetRequiredScreen;
import net.kindling.monsoon.impl.event.KeyInputHandler;
import net.kindling.monsoon.impl.game.util.GameUtils;
import net.kindling.monsoon.impl.index.*;
import net.kindling.monsoon.impl.index.client.MonsoonModelLayers;
import net.kindling.monsoon.impl.networking.AirshipSyncRotationPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import squeek.appleskin.api.event.HUDOverlayEvent;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;

public class MonsoonClient implements ClientModInitializer {
    public static final MonsoonAudioEngine AUDIO_ENGINE = new MonsoonAudioEngine();

    private static boolean hasShownInternetScreen = false;

    public void onInitializeClient() {
        init();
        initBlockInfo();
        initNetworking();
        initEvents();
        initVoiceMessages();

        Compat.appleskin();
    }

    private void init() {
        MonsoonBlockEntities.clientInit();
        MonsoonBlocks.clientInit();
        MonsoonEntities.clientInit();
        MonsoonFog.init();
        BlockInfoOverlay.init();

        MonsoonModelLayers.init();
    }

    private void initBlockInfo() {
        BlockInfoOverlay.registerProvider(new BigSignInfoProvider());
    }

    private void initNetworking() {
        MonsoonNetworking.registerS2CPackets();
        MonsoonNetworking.registerC2SPackets();

        ClientPlayNetworking.registerGlobalReceiver(AirshipSyncRotationPayload.ID, new AirshipSyncRotationPayload.Receiver());
    }

    private void initEvents() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!hasShownInternetScreen && !netIsAvalible() && screen instanceof TitleScreen) {
                hasShownInternetScreen = true;
                client.setScreen(new InternetRequiredScreen());
            }
        });

        HudRenderCallback.EVENT.register(new VoiceMessageHud());
        HudRenderCallback.EVENT.register(new HeldItemDisplayHudEvent());
        HudRenderCallback.EVENT.register(new CurrencyReadoutEvent());

        ClientPlayConnectionEvents.DISCONNECT.register(new FlashlightEvents.Disconnect());
        VeilEventPlatform.INSTANCE.onVeilRenderLevelStage(new FlashlightEvents.Render());

        ClientPlayConnectionEvents.JOIN.register(new AudioEngineEvents.Join());
        ClientPlayConnectionEvents.DISCONNECT.register(new AudioEngineEvents.Disconnect());
        ClientTickEvents.END_CLIENT_TICK.register(new AudioEngineEvents.Tick());

        KeyInputHandler.register();
    }

    private void initVoiceMessages() {
        VoiceMessageHud.MANAGER.registerAudio("intro", "monsoon", "voice.mission_control.intro");
    }

    private class Compat {
        protected static void appleskin() {
            if (FabricLoader.getInstance().isModLoaded("appleskin")) {
                HUDOverlayEvent.Exhaustion.EVENT.register(new AppleskinCompat.Exhaustion());
                HUDOverlayEvent.Saturation.EVENT.register(new AppleskinCompat.Saturation());
                HUDOverlayEvent.HungerRestored.EVENT.register(new AppleskinCompat.HungerRestored());
                HUDOverlayEvent.HealthRestored.EVENT.register(new AppleskinCompat.HealthRestored());
            }
        }
    }

    public static boolean isAliveAndInSurvival() {
        if (MinecraftClient.getInstance().player == null) return false;
        return GameUtils.isAliveAndInSurvival(MinecraftClient.getInstance().player);
    }

    private static boolean netIsAvalible() {
        try {
            final URL url = new URL("http://api.mojang.com");
            final URLConnection conn = url.openConnection();
            conn.connect();
            conn.getInputStream().close();
            return true;
        } catch (MalformedURLException e) {
            throw new RuntimeException();
        } catch (IOException e) {
            return false;
        }
    }
}
