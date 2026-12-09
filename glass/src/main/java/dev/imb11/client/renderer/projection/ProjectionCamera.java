package dev.imb11.client.renderer.projection;

import net.minecraft.client.Camera;
//? if >=26.4 {
/*import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
*///?}
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class ProjectionCamera extends Camera {
    private final Matrix4f projection = new Matrix4f();
    public void setPose(Vec3 position, Quaternionf pose) {
        Quaternionf normalizedPose = new Quaternionf(pose).normalize();
        Vector3f look = new Vector3f(0.0F, 0.0F, -1.0F).rotate(normalizedPose);
        float yaw = (float) Math.toDegrees(Math.atan2(-look.x, look.z));
        float pitch = (float) Math.toDegrees(Math.asin(-Math.max(-1.0F, Math.min(1.0F, look.y))));
        setRotation(yaw, pitch);
        rotation().set(normalizedPose);
        setPosition(position.x, position.y, position.z);
    }

    public void setProjection(Matrix4f projection) {
        this.projection.set(projection);
    }

    //? if >=26.4 {
    /*private ClientLevel fogLevel;

    @Override
    public void setLevel(ClientLevel level) {
        super.setLevel(level);
        fogLevel = level;
    }

    @Override
    public FogType getFogType() {
        if (fogLevel == null) {
            return FogType.NONE;
        }
        BlockPos pos = blockPosition();
        FluidState fluid = fogLevel.getFluidState(pos);
        return !fluid.isEmpty() && position().y < pos.getY() + fluid.getHeightForCamera(fogLevel, pos)
                ? fluid.getType().getFogType() : FogType.NONE;
    }
    *///?}

    @Override
    public boolean isInitialized() {
        return true;
    }

    @Override
    public boolean isDetached() {
        return true;
    }

    @Override
    public net.minecraft.client.renderer.culling.Frustum getCullFrustum() {
        var frustum = new net.minecraft.client.renderer.culling.Frustum(getViewRotationMatrix(new Matrix4f()), projection);
        Vec3 position = position();
        frustum.prepare(position.x, position.y, position.z);
        return frustum;
    }

    @Override
    public Matrix4f getViewRotationMatrix(Matrix4f dest) {
        return dest.rotation(rotation().conjugate(new Quaternionf()));
    }

    @Override
    public Matrix4f getViewRotationProjectionMatrix(Matrix4f dest) {
        return dest.set(projection).mul(getViewRotationMatrix(new Matrix4f()));
    }
}
