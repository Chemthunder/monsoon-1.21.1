package net.kindling.monsoon.impl.client.info;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class BlockInfoOverlay {
    private static final int PAD_X = 4;
    private static final int PAD_Y = 3;
    private static final int MIN_WIDTH = 56;
    private static final int DIVIDER_GAP = 7;
    private static final int DIVIDER_COLOR = 0x40FFFFFF;
    private static final int WORLD_GAP = 6;
    private static final int SCREEN_EDGE = 4;
    private static final int SCREEN_TOP = 16;
    private static final double TOP_LIFT = 0.45;
    private static final double SIDE_SHIFT = 0.7;
    private static final float[] TOP_SCALES = {1.0F, 0.8F, 0.65F};
    private static final float SIDE_SCALE = 0.8F;
    private static final float STICKY_MARGIN = 24.0F;
    private static final float SMOOTHING_MS = 60.0F;
    private static final long STATE_TTL = 500L;
    private static final int MAX_STATES = 32;
    private static final long NOTICE_MS = 2000L;
    private static final long FADE_MS = 600L;

    private record Palette(int background, int borderTop, int borderBottom) {
    }

    private static final Palette TOOLTIP_PALETTE =
            new Palette(0xF0100010, TooltipBorder.DEFAULT_TOP, TooltipBorder.DEFAULT_BOTTOM);
    private static final Palette NOTICE_PALETTE =
            new Palette(0xF02A1C0C, 0xF0F2C94C, 0xF0A0641E);

    private record Point(float x, float y) {
    }

    private record Placement(float x, float y, float scale) {
    }

    private record Anchor(float x, float y, float scale, boolean above, long seen) {
    }

    private static final List<BlockInfoProvider> BLOCK_PROVIDERS = new ArrayList<>();
    private static final List<EntityInfoProvider> ENTITY_PROVIDERS = new ArrayList<>();
    private static final List<Supplier<Collection<BlockPos>>> TRACKERS = new ArrayList<>();
    private static final Map<Object, Anchor> ANCHORS = new HashMap<>();

    private static boolean initialized;

    private static BlockPos noticePos;
    private static Text noticeTitle;
    private static List<Text> noticeBody = List.of();
    private static long noticeStart;

    private static Text screenTitle;
    private static List<Text> screenBody = List.of();
    private static long screenStart;

    private static List<InfoSection> tutorialSections = List.of();
    private static float tutorialAlpha;

    private BlockInfoOverlay() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        HudRenderCallback.EVENT.register(BlockInfoOverlay::onRenderHud);
    }

    public static void registerProvider(BlockInfoProvider provider) {
        BLOCK_PROVIDERS.add(provider);
    }

    public static void registerEntityProvider(EntityInfoProvider provider) {
        ENTITY_PROVIDERS.add(provider);
    }

    public static void registerTracker(Supplier<Collection<BlockPos>> tracker) {
        TRACKERS.add(tracker);
    }

    public static void showNotice(BlockPos pos, Text title) {
        showNotice(pos, title, List.of());
    }

    public static void showNotice(BlockPos pos, Text title, List<Text> body) {
        noticePos = pos.toImmutable();
        noticeTitle = title;
        noticeBody = List.copyOf(body);
        noticeStart = System.currentTimeMillis();
    }

    public static void showScreenNotice(Text title, List<Text> body) {
        screenTitle = title;
        screenBody = List.copyOf(body);
        screenStart = System.currentTimeMillis();
    }

    public static void clearScreenNotice() {
        screenTitle = null;
        screenBody = List.of();
    }

    public static void setTutorialPanel(List<InfoSection> sections, float alpha) {
        tutorialSections = List.copyOf(sections);
        tutorialAlpha = MathHelper.clamp(alpha, 0.0F, 1.0F);
    }

    public static void clearTutorialPanel() {
        tutorialSections = List.of();
        tutorialAlpha = 0.0F;
    }

    private static void onRenderHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient minecraft = MinecraftClient.getInstance();
        if (minecraft.world == null || minecraft.player == null || minecraft.options.hudHidden) {
            return;
        }
        context.draw();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        try {
            renderFrame(context, minecraft, minecraft.world);
        } finally {
            context.draw();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
    }

    private static void renderFrame(DrawContext context, MinecraftClient minecraft, World world) {
        drawScreenPanels(context, minecraft);
        BlockPos notice = drawBlockNotice(context, minecraft);

        BlockPos targeted = null;
        if (minecraft.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            targeted = hit.getBlockPos();
            if (!targeted.equals(notice)) {
                drawBlockPanel(context, minecraft, world, targeted, hit);
            }
        } else if (minecraft.crosshairTarget instanceof EntityHitResult hit && hit.getType() == HitResult.Type.ENTITY) {
            drawEntityPanel(context, minecraft, world, hit.getEntity(), hit);
        }

        for (Supplier<Collection<BlockPos>> tracker : TRACKERS) {
            for (BlockPos pos : tracker.get()) {
                if (!pos.equals(targeted) && !pos.equals(notice)) {
                    drawBlockPanel(context, minecraft, world, pos, null);
                }
            }
        }
    }

    private static BlockPos drawBlockNotice(DrawContext context, MinecraftClient minecraft) {
        if (noticePos == null || noticeTitle == null) {
            return null;
        }
        long age = System.currentTimeMillis() - noticeStart;
        if (age >= NOTICE_MS) {
            noticePos = null;
            noticeTitle = null;
            noticeBody = List.of();
            return null;
        }
        List<InfoSection> sections = noticeBody.isEmpty()
                ? List.of(InfoSection.heading(noticeTitle))
                : List.of(InfoSection.of(noticeTitle, noticeBody));
        BlockPos pos = noticePos;
        float alpha = MathHelper.clamp((NOTICE_MS - age) / (float) FADE_MS, 0.0F, 1.0F);

        context.draw();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        drawWorldPanel(context, minecraft, pos, minecraft.world.getBlockState(pos), null, sections, true, NOTICE_PALETTE);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        return pos;
    }

    private static int drawScreenPanels(DrawContext context, MinecraftClient minecraft) {
        int top = SCREEN_TOP;
        if (screenTitle != null) {
            long age = System.currentTimeMillis() - screenStart;
            if (age >= NOTICE_MS) {
                clearScreenNotice();
            } else {
                List<InfoSection> sections = screenBody.isEmpty()
                        ? List.of(InfoSection.heading(screenTitle))
                        : List.of(InfoSection.of(screenTitle, screenBody));
                float alpha = MathHelper.clamp((NOTICE_MS - age) / (float) FADE_MS, 0.0F, 1.0F);
                top = drawScreenPanel(context, minecraft, sections, alpha, top) + WORLD_GAP;
            }
        }
        if (!tutorialSections.isEmpty() && tutorialAlpha > 0.0F) {
            top = drawScreenPanel(context, minecraft, tutorialSections, tutorialAlpha, top) + WORLD_GAP;
        }
        return top;
    }

    private static int drawScreenPanel(DrawContext context, MinecraftClient minecraft, List<InfoSection> sections, float alpha, int top) {
        TextRenderer font = minecraft.textRenderer;
        int width = panelWidth(font, sections);
        int height = panelHeight(sections);

        context.draw();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        context.getMatrices().push();
        context.getMatrices().translate((context.getScaledWindowWidth() - width) / 2.0F, top, 400.0F);
        drawFrame(context, width, height,
                NOTICE_PALETTE.background(), NOTICE_PALETTE.borderTop(), NOTICE_PALETTE.borderBottom());
        drawSections(context, font, sections, width - PAD_X * 2);
        context.getMatrices().pop();
        context.draw();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        return top + height;
    }

    private static void drawBlockPanel(DrawContext context, MinecraftClient minecraft, World world, BlockPos pos, @Nullable BlockHitResult hit) {
        BlockState state = world.getBlockState(pos);
        for (BlockInfoProvider provider : BLOCK_PROVIDERS) {
            List<InfoSection> sections = provider.describe(world, pos, state, hit);
            if (sections.isEmpty()) continue;

            BlockBox group = provider.getGroup(world, pos, state);
            if (group != null) {
                drawGroupedPanel(context, minecraft, pos, state, provider, sections, group);
            } else {
                drawWorldPanel(context, minecraft, pos, state, provider, sections, true, TOOLTIP_PALETTE);
            }
            return;
        }
    }

    private static void drawWorldPanel(DrawContext context, MinecraftClient minecraft, BlockPos pos, BlockState state, @Nullable BlockInfoProvider provider, List<InfoSection> sections, boolean clamp, Palette palette) {
        VoxelShape shape = state.getOutlineShape(minecraft.world, pos);
        double height = shape.isEmpty() ? 1.0 : shape.getMax(Direction.Axis.Y);
        Vec3d base = Vec3d.ofBottomCenter(pos);
        Vec3d above = base.add(0.0, height + TOP_LIFT, 0.0);
        Vec3d center = base.add(0.0, height / 2.0, 0.0);

        Vector3f left = minecraft.gameRenderer.getCamera().getHorizontalPlane();
        Vec3d side = center.add(-left.x() * SIDE_SHIFT, -left.y() * SIDE_SHIFT, -left.z() * SIDE_SHIFT);

        Runnable preDraw = provider == null ? null : () -> provider.beforeBackground(minecraft.world, pos, state);
        drawPanel(context, minecraft, pos.toImmutable(), above, side, sections, clamp, palette, preDraw);
    }

    private static void drawEntityPanel(DrawContext context, MinecraftClient minecraft, World world,
                                        Entity entity, EntityHitResult hit) {
        for (EntityInfoProvider provider : ENTITY_PROVIDERS) {
            List<InfoSection> sections = provider.describe(world, entity, hit);
            if (sections.isEmpty()) {
                continue;
            }
            float partial = minecraft.getRenderTickCounter().getTickDelta(true);
            Vec3d base = entity.getLerpedPos(partial);
            double height = entity.getHeight();
            Vec3d above = base.add(0.0, height + TOP_LIFT, 0.0);
            Vec3d center = base.add(0.0, height / 2.0, 0.0);

            Vector3f left = minecraft.gameRenderer.getCamera().getHorizontalPlane();
            Vec3d side = center.add(-left.x() * SIDE_SHIFT, -left.y() * SIDE_SHIFT, -left.z() * SIDE_SHIFT);

            drawPanel(context, minecraft, entity.getUuid(), above, side, sections, true, TOOLTIP_PALETTE,
                    () -> provider.beforeBackground(world, entity));
            return;
        }
    }

    private static void drawPanel(DrawContext context, MinecraftClient minecraft, Object key, Vec3d aboveAnchor, Vec3d sideAnchor, List<InfoSection> sections, boolean clamp, Palette palette, @Nullable Runnable preDraw) {
        if (sections.isEmpty()) {
            return;
        }
        Point above = project(minecraft, context, aboveAnchor);
        Point side = project(minecraft, context, sideAnchor);
        if (above == null || side == null) {
            return;
        }

        TextRenderer font = minecraft.textRenderer;
        int width = panelWidth(font, sections);
        int height = panelHeight(sections);
        Placement placement = resolvePlacement(key, above, side, width, height);

        float x = placement.x();
        float y = placement.y();
        float scale = placement.scale();
        if (clamp) {
            float maxX = Math.max(SCREEN_EDGE, context.getScaledWindowWidth() - width * scale - SCREEN_EDGE);
            float maxY = Math.max(SCREEN_EDGE, context.getScaledWindowHeight() - height * scale - SCREEN_EDGE);
            x = MathHelper.clamp(x, SCREEN_EDGE, maxX);
            y = MathHelper.clamp(y, SCREEN_EDGE, maxY);
        }

        context.draw();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        context.getMatrices().push();
        context.getMatrices().translate(x, y, 400.0F);
        context.getMatrices().scale(scale, scale, 1.0F);

        TooltipBorder.reset();
        if (preDraw != null) {
            preDraw.run();
        }
        int borderTop = TooltipBorder.isMarked() ? TooltipBorder.top() : palette.borderTop();
        int borderBottom = TooltipBorder.isMarked() ? TooltipBorder.bottom() : palette.borderBottom();

        drawFrame(context, width, height, palette.background(), borderTop, borderBottom);
        drawSections(context, font, sections, width - PAD_X * 2);

        context.getMatrices().pop();
        context.draw();
        RenderSystem.enableDepthTest();
    }

    private static Placement resolvePlacement(Object key, Point above, Point side, int width, int height) {
        long now = System.currentTimeMillis();
        Anchor previous = ANCHORS.get(key);
        boolean fresh = previous == null || now - previous.seen() > STATE_TTL;

        float sticky = (!fresh && previous.above()) ? STICKY_MARGIN : 0.0F;
        float scale = SIDE_SCALE;
        float x = side.x() + WORLD_GAP;
        float y = side.y() - height * SIDE_SCALE / 2.0F;
        boolean placedAbove = false;

        for (float candidate : TOP_SCALES) {
            float candidateY = above.y() - height * candidate - WORLD_GAP;
            if (candidateY >= SCREEN_EDGE - sticky) {
                scale = candidate;
                x = above.x() - width * candidate / 2.0F;
                y = candidateY;
                placedAbove = true;
                break;
            }
        }
        if (placedAbove && !fresh && !previous.above() && y < SCREEN_EDGE + STICKY_MARGIN) {
            placedAbove = false;
            scale = SIDE_SCALE;
            x = side.x() + WORLD_GAP;
            y = side.y() - height * SIDE_SCALE / 2.0F;
        }

        if (!fresh) {
            float blend = 1.0F - (float) Math.exp(-(now - previous.seen()) / SMOOTHING_MS);
            x = MathHelper.lerp(blend, previous.x(), x);
            y = MathHelper.lerp(blend, previous.y(), y);
            scale = MathHelper.lerp(blend, previous.scale(), scale);
        }

        ANCHORS.put(key, new Anchor(x, y, scale, placedAbove, now));
        pruneAnchors(now);
        return new Placement(x, y, scale);
    }

    private static void pruneAnchors(long now) {
        if (ANCHORS.size() <= MAX_STATES) {
            return;
        }
        ANCHORS.entrySet().removeIf(entry -> now - entry.getValue().seen() > STATE_TTL);
    }

    private static int panelWidth(TextRenderer font, List<InfoSection> sections) {
        int width = MIN_WIDTH;
        for (InfoSection section : sections) {
            width = Math.max(width, section.width(font) + PAD_X * 2);
        }
        return width;
    }

    private static int panelHeight(List<InfoSection> sections) {
        int height = PAD_Y * 2;
        for (int i = 0; i < sections.size(); i++) {
            height += sections.get(i).height();
            if (i > 0) {
                height += DIVIDER_GAP;
            }
        }
        return height;
    }

    private static void drawSections(DrawContext context, TextRenderer font, List<InfoSection> sections, int contentWidth) {
        context.getMatrices().push();
        context.getMatrices().translate(PAD_X, PAD_Y, 0.0F);
        int y = 0;
        for (int i = 0; i < sections.size(); i++) {
            if (i > 0) {
                int lineY = y + DIVIDER_GAP / 2;
                context.fill(0, lineY, contentWidth, lineY + 1, DIVIDER_COLOR);
                y += DIVIDER_GAP;
            }
            InfoSection section = sections.get(i);
            section.draw(context, font, 0, y);
            y += section.height();
        }
        context.getMatrices().pop();
    }

    private static void drawFrame(DrawContext context, int width, int height, int background, int borderTop, int borderBottom) {
        context.fillGradient(-1, -1, width + 1, height + 1, borderTop, borderBottom);
        context.fill(0, 0, width, height, background);
    }

    private static void drawGroupedPanel(DrawContext context, MinecraftClient minecraft, BlockPos pos, BlockState state, BlockInfoProvider provider, List<InfoSection> sections, BlockBox group) {
        double cx = (group.getMinX() + group.getMaxX() + 1) / 2.0;
        double cz = (group.getMinZ() + group.getMaxZ() + 1) / 2.0;
        double top = group.getMaxY() + 1 + TOP_LIFT;
        double midY = (group.getMinY() + group.getMaxY() + 1) / 2.0;

        Vec3d above = new Vec3d(cx, top, cz);
        Vec3d center = new Vec3d(cx, midY, cz);
        Vec3d side = center.add(cameraRight(minecraft).multiply(SIDE_SHIFT));

        Object key = BlockPos.asLong(group.getMinX(), group.getMinY(), group.getMinZ());

        drawPanel(context, minecraft, key, above, side, sections, true, TOOLTIP_PALETTE,
                () -> provider.beforeBackground(minecraft.world, pos, state));
    }

    private static @Nullable Point project(MinecraftClient minecraft, DrawContext context, Vec3d world) {
        if (minecraft.player == null) {
            return null;
        }
        Vec3d camPos = minecraft.gameRenderer.getCamera().getPos();
        Vec3d delta = world.subtract(camPos);

        float pitch = minecraft.player.getPitch();
        float yaw   = minecraft.player.getYaw();

        Vec3d forward = Vec3d.fromPolar(pitch, yaw);
        Vec3d worldUp = new Vec3d(0, 1, 0);
        Vec3d right   = forward.crossProduct(worldUp);
        if (right.lengthSquared() < 1e-6) {
            return null;
        }
        right = right.normalize();
        Vec3d up = right.crossProduct(forward).normalize();

        double depth = delta.dotProduct(forward);
        if (depth <= 0.05) {
            return null;
        }
        double horizontal = delta.dotProduct(right);
        double vertical   = delta.dotProduct(up);

        double fov = minecraft.options.getFov().getValue() * minecraft.player.getFovMultiplier();
        double focal = (context.getScaledWindowHeight() / 2.0) / Math.tan(Math.toRadians(fov) / 2.0);

        return new Point(
                (float) (context.getScaledWindowWidth()  / 2.0 + horizontal * focal / depth),
                (float) (context.getScaledWindowHeight() / 2.0 - vertical   * focal / depth)
        );
    }

    private static Vec3d cameraRight(MinecraftClient minecraft) {
        Vec3d forward = Vec3d.fromPolar(minecraft.player.getPitch(), minecraft.player.getYaw());
        Vec3d worldUp = new Vec3d(0, 1, 0);
        Vec3d r = forward.crossProduct(worldUp);
        return r.lengthSquared() < 1e-6 ? new Vec3d(1, 0, 0) : r.normalize();
    }
}