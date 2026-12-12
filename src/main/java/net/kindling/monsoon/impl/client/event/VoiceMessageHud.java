package net.kindling.monsoon.impl.client.event;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.sound.AbstractSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.TickableSoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class VoiceMessageHud implements HudRenderCallback {
    private static final Formatting[] MINECRAFT_PALETTE = {
            Formatting.RED,
            Formatting.GREEN,
            Formatting.AQUA,
            Formatting.GOLD,
            Formatting.LIGHT_PURPLE,
            Formatting.YELLOW,
            Formatting.BLUE,
            Formatting.DARK_AQUA,
            Formatting.DARK_GREEN,
            Formatting.DARK_PURPLE,
            Formatting.DARK_RED
    };

    public static final Manager MANAGER = new Manager();

    @Override
    public void onHudRender(DrawContext context, RenderTickCounter counter) {
        MANAGER.update(counter.getLastFrameDuration());

        List<ActiveSpeaker> speakers = MANAGER.getActiveSpeakers();
        if (speakers.isEmpty()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer textRenderer = client.textRenderer;

        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        int rightMargin = 12;
        int rowHeight = 18;
        int lineThickness = 1;
        int textLineGap = 2;

        int barCount = 4;
        int barWidth = 2;
        int barGap = 1;
        int maxBarHeight = 8;
        int barsTotalWidth = (barCount * barWidth) + ((barCount - 1) * barGap);
        int barsTextGap = 5;

        int totalBlockHeight = (speakers.size() * rowHeight) - (rowHeight - textRenderer.fontHeight - textLineGap - lineThickness);
        int startY = (screenHeight / 2) - (totalBlockHeight / 2);

        for (int i = 0; i < speakers.size(); i++) {
            ActiveSpeaker entry = speakers.get(i);
            int textWidth = textRenderer.getWidth(entry.speaker);
            int contentWidth = barsTotalWidth + barsTextGap + textWidth;

            float eased = 1.0f - (float) Math.pow(1.0f - entry.slideProgress, 3);

            int targetX = screenWidth - rightMargin - contentWidth;
            int offscreenX = screenWidth + 10;
            int currentX = Math.round(MathHelper.lerp(eased, offscreenX, targetX));

            int currentY = startY + (i * rowHeight);
            int baseLineY = currentY + textRenderer.fontHeight - 1;

            float activeFactor = entry.finishing ? entry.slideProgress : 1.0f;

            for (int b = 0; b < barCount; b++) {
                float speed = 0.28f + (b * 0.07f);
                float phase = (b * 1.4f) + (i * 2.1f);
                float wave1 = MathHelper.sin((entry.elapsedTicks * speed) + phase);
                float wave2 = MathHelper.cos((entry.elapsedTicks * (speed * 0.63f)) - phase);
                float normalized = ((wave1 + wave2) * 0.25f) + 0.5f;

                int barHeight = Math.max(2, Math.round((2 + (normalized * (maxBarHeight - 2))) * activeFactor));
                int barX = currentX + (b * (barWidth + barGap));
                int barTopY = baseLineY - barHeight;

                context.fill(barX + 1, barTopY + 1, barX + barWidth + 1, baseLineY + 1, 0xAA000000);
                context.fill(barX, barTopY, barX + barWidth, baseLineY, entry.color);
            }

            int textX = currentX + barsTotalWidth + barsTextGap;
            context.drawTextWithShadow(textRenderer, entry.speaker, textX, currentY, entry.color);

            int lineY = currentY + textRenderer.fontHeight + textLineGap;

            context.fill(currentX + 1, lineY + 1, currentX + contentWidth + 1, lineY + lineThickness + 1, 0xAA000000);
            context.fill(currentX, lineY, currentX + contentWidth, lineY + lineThickness, entry.color);
        }
    }

    public static class VoiceSoundInstance extends AbstractSoundInstance implements TickableSoundInstance {
        private boolean done = false;
        private float ticksSinceLastTick = 0.0f;

        public VoiceSoundInstance(SoundEvent sound) {
            super(sound.getId(), SoundCategory.MASTER, SoundInstance.createRandom());
            this.volume = 1.0f;
            this.pitch = 1.0f;
            this.attenuationType = AttenuationType.NONE;
            this.relative = true;
        }

        @Override
        public boolean isDone() {
            return this.done;
        }

        @Override
        public void tick() {
            this.ticksSinceLastTick = 0.0f;
        }

        public void addFrameTicks(float ticks) {
            this.ticksSinceLastTick += ticks;
        }

        public boolean hasStoppedPlaying() {
            return this.done || this.ticksSinceLastTick > 5.0f;
        }

        public void finish() {
            this.done = true;
        }
    }

    public static class ActiveSpeaker {
        public final Text speaker;
        public final VoiceSoundInstance sound;
        public final int color;
        public float slideProgress = 0.0f;
        public float elapsedTicks = 0.0f;
        public boolean finishing = false;

        public ActiveSpeaker(Text speaker, VoiceSoundInstance sound, int color) {
            this.speaker = speaker;
            this.sound = sound;
            this.color = color;
        }
    }

    public static class Manager {
        private final Map<String, SoundEvent> audioRegistry = new HashMap<>();
        private final List<ActiveSpeaker> activeSpeakers = new ArrayList<>();
        private int speakerCounter = 0;

        public void registerAudio(String key, String modId, String soundName) {
            Identifier id = Identifier.of(modId, soundName);
            audioRegistry.put(key, SoundEvent.of(id));
        }

        public void playMessage(String key, Text speakerName) {
            SoundEvent sound = audioRegistry.get(key);
            if (sound == null) return;

            MinecraftClient client = MinecraftClient.getInstance();
            VoiceSoundInstance instance = new VoiceSoundInstance(sound);
            client.getSoundManager().play(instance);

            int rgb = getColorForIndex(speakerCounter++);
            int argb = 0xFF000000 | rgb;

            activeSpeakers.add(new ActiveSpeaker(speakerName, instance, argb));
        }

        public void stopAll() {
            MinecraftClient client = MinecraftClient.getInstance();
            for (ActiveSpeaker entry : activeSpeakers) {
                entry.sound.finish();
                client.getSoundManager().stop(entry.sound);
                entry.finishing = true;
            }
            speakerCounter = 0;
        }

        private int getColorForIndex(int index) {
            Formatting format = MINECRAFT_PALETTE[Math.abs(index) % MINECRAFT_PALETTE.length];
            Integer colorValue = format.getColorValue();
            return colorValue != null ? colorValue : 0xFFFFFF;
        }

        public void update(float frameTicks) {
            float clampedTicks = Math.min(frameTicks, 1.0f);
            float animationSpeed = 0.15f * clampedTicks;

            Iterator<ActiveSpeaker> iterator = activeSpeakers.iterator();
            while (iterator.hasNext()) {
                ActiveSpeaker entry = iterator.next();
                entry.elapsedTicks += clampedTicks;
                entry.sound.addFrameTicks(clampedTicks);

                if (!entry.finishing && entry.elapsedTicks > 6.0f && entry.sound.hasStoppedPlaying()) {
                    entry.finishing = true;
                }

                if (entry.finishing) {
                    entry.slideProgress = Math.max(0.0f, entry.slideProgress - animationSpeed);
                    if (entry.slideProgress <= 0.0f) {
                        iterator.remove();
                    }
                } else {
                    entry.slideProgress = Math.min(1.0f, entry.slideProgress + animationSpeed);
                }
            }

            if (activeSpeakers.isEmpty()) {
                speakerCounter = 0;
            }
        }

        public List<ActiveSpeaker> getActiveSpeakers() {
            return activeSpeakers;
        }
    }
}
