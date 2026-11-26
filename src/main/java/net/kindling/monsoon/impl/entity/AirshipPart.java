package net.kindling.monsoon.impl.entity;

import net.kindling.monsoon.api.multipart.AbstractEntityPart;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class AirshipPart extends AbstractEntityPart<AirshipEntity> {
    public AirshipPart(AirshipEntity airship, float width, float height, Vec3d relativePosition, Vec3d relativePivot) {
        super(airship, width, height);
        this.setRelativePosition(relativePosition);
        this.setPivot(relativePivot);
    }

    public boolean canHit() {
        return false;
    }

    public boolean isCollidable() {
        return true;
    }

    public ActionResult interact(PlayerEntity player, Hand hand) {
        return ActionResult.PASS;
    }

    protected boolean wouldCollideWithBlocks(Vec3d velocity, float pitch, float yaw, float roll) {
        Vector3f relativePos = this.getAbsolutePosition().subtract(this.getAbsolutePivot()).toVector3f();
        relativePos.rotate(new Quaternionf(-pitch, -yaw, -roll, 1.0F));
        Vec3d transformedPos = this.getAbsolutePivot().subtract(this.getAbsolutePosition()).add(relativePos.x, relativePos.y, relativePos.z);
        Box box = this.getDimensions(this.getPose()).getBoxAt(this.getAbsolutePosition().add(transformedPos));
        BlockPos blockPos = new BlockPos.Mutable(box.minX + velocity.getX() + 0.001, box.minY + velocity.getY() + 0.001, box.minZ + velocity.getZ() + 0.001);
        BlockPos blockPos2 = new BlockPos.Mutable(box.maxX + velocity.getX() - 0.001, box.maxY + velocity.getY() - 0.001, box.maxZ + velocity.getZ() - 0.001);
        if (this.getWorld().isRegionLoaded(blockPos, blockPos2)) {
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for(int i = blockPos.getX(); i <= blockPos2.getX(); ++i) {
                for(int j = blockPos.getY(); j <= blockPos2.getY(); ++j) {
                    for(int k = blockPos.getZ(); k <= blockPos2.getZ(); ++k) {
                        mutable.set(i, j, k);
                        if (!this.getWorld().getBlockState(mutable).getCollisionShape(this.getWorld(), mutable).isEmpty()) {
                            return true;
                        }

                        if (this.getOwner().isLogicalSideForUpdatingMovement() && !this.getWorld().getBlockState(mutable).getFluidState().isEmpty() && !this.getOwner().isCrashed()) {
                            this.getOwner().addVelocity(0.0F, 1.0E-4F, 0.0F);
                        }
                    }
                }
            }
        }

        return false;
    }
}