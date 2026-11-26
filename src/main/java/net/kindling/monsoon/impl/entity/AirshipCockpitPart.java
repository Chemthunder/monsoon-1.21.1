package net.kindling.monsoon.impl.entity;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public class AirshipCockpitPart extends AirshipPart {
    public AirshipCockpitPart(AirshipEntity airship, float width, float height, Vec3d relativePosition, Vec3d relativePivot) {
        super(airship, width, height, relativePosition, relativePivot);
    }

    public ActionResult interact(PlayerEntity player, Hand hand) {
        AirshipEntity owner = this.getOwner();
        if (owner != null && player.getStackInHand(hand).isEmpty()) {
            if (owner.isCrashed()) {
                player.sendMessage(Text.translatable("monsoon.message.airship.non_functional"), true);
                return ActionResult.FAIL;
            } else if (!owner.canAddPassenger(player)) {
                player.sendMessage(Text.translatable("monsoon.message.airship.cockpit_full"), true);
                return ActionResult.FAIL;
            } else {
                player.startRiding(owner, true);
                return ActionResult.SUCCESS;
            }
        }

        return ActionResult.PASS;
    }
}