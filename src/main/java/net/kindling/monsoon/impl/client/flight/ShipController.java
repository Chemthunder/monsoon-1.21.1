package net.kindling.monsoon.impl.client.flight;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.kindling.monsoon.impl.entity.SeatEntity;
import net.kindling.monsoon.impl.networking.c2s.ShipControlPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.lwjgl.glfw.GLFW;

public final class ShipController {
    private static final boolean INVERT_PITCH = false;
    private static final double DEGREES_PER_MOUSE_UNIT = 0.15;

    private static KeyBinding rollLeft;
    private static KeyBinding rollRight;
    private static KeyBinding descend;

    private static double pendingYawDeg;
    private static double pendingPitchDeg;

    private ShipController() {}

    public static void init() {
        rollLeft = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.monsoon.roll_left", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, "key.categories.monsoon"));
        rollRight = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.monsoon.roll_right", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.monsoon"));
        descend = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.monsoon.descend", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.categories.monsoon"));

        ClientTickEvents.END_CLIENT_TICK.register(ShipController::tick);
    }

    public static void addMouseDelta(double deltaX, double deltaY) {
        pendingYawDeg += deltaX * DEGREES_PER_MOUSE_UNIT;
        pendingPitchDeg += deltaY * DEGREES_PER_MOUSE_UNIT * (INVERT_PITCH ? -1.0 : 1.0);
    }

    private static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || !(player.getVehicle() instanceof SeatEntity seat)) {
            pendingYawDeg = 0.0;
            pendingPitchDeg = 0.0;
            return;
        }

        if (client.options.getPerspective() != Perspective.FIRST_PERSON) {
            client.options.setPerspective(Perspective.FIRST_PERSON);
        }

        float roll = (rollRight.isPressed() ? 1.0f : 0.0f) - (rollLeft.isPressed() ? 1.0f : 0.0f);
        float down = descend.isPressed() ? 1.0f : 0.0f;
        ClientPlayNetworking.send(new ShipControlPayload((float) pendingYawDeg, (float) pendingPitchDeg, roll, down));
        pendingYawDeg = 0.0;
        pendingPitchDeg = 0.0;

        alignPlayerLookWithCockpit(player, seat);
    }

    private static void alignPlayerLookWithCockpit(ClientPlayerEntity player, SeatEntity seat) {
        BlockPos anchor = seat.getAnchorPos();
        if (anchor == null) return;

        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(player.getWorld(), anchor);
        if (subLevel == null) return;

        Direction facing = seat.getSeatFacing();
        Vector3d forward = new Vector3d(facing.getOffsetX(), 0, facing.getOffsetZ())
                .rotate(new Quaterniond(subLevel.logicalPose().orientation()));

        float yaw = (float) Math.toDegrees(Math.atan2(-forward.x, forward.z));
        float pitch = (float) Math.toDegrees(-Math.asin(MathHelper.clamp(forward.y, -1.0, 1.0)));

        player.setYaw(yaw);
        player.setPitch(pitch);
        player.prevYaw = yaw;
        player.prevPitch = pitch;
    }
}