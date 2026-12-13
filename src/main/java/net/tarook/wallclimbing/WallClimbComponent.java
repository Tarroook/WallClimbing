package net.tarook.wallclimbing;

import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import org.joml.Vector3d;
import org.joml.Vector3i;
import com.hypixel.hytale.protocol.Position;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;


@SuppressWarnings("unused") // Methods are used by WallClimbSystems
public class WallClimbComponent implements Component<EntityStore> {

    public enum ClimbInput {
        UP,
        DOWN,
        LEFT,
        RIGHT
    }

    private boolean isWallClimbing;
    private boolean wishClimb;
    private boolean cameraControls;
    private boolean climbUpPressed;
    private boolean climbDownPressed;
    private boolean climbLeftPressed;
    private boolean climbRightPressed;
    private boolean staminaDepleted;
    private boolean wallDashRequested;
    private float staminaDrainRateMultiplier = 1.0f;
    private float climbSpeedMultiplier = 1.0f;
    private Vector3d inputDirection = new Vector3d(0,0,0);
    private Vector3d wishVelocity = new Vector3d();
    private Vector3d climbingVelocity = new Vector3d();
    private Vector3i climbingFaceDirection = new Vector3i(0,0,0);
    private float climbStillSpeedModifier = 1f;

    @Nullable
    private Ref<EntityStore> entity;

    public static ComponentType<EntityStore, WallClimbComponent> getComponentType() {
        return WallClimbPlugin.get().getWallClimbComponentType();
    }

    public WallClimbComponent() {
    }

    public WallClimbComponent(@Nonnull WallClimbComponent other) {
        isWallClimbing = other.isWallClimbing;
        wishClimb = other.wishClimb;
        cameraControls = other.cameraControls;
        climbUpPressed = other.climbUpPressed;
        climbDownPressed = other.climbDownPressed;
        climbLeftPressed = other.climbLeftPressed;
        climbRightPressed = other.climbRightPressed;
        staminaDepleted = other.staminaDepleted;
        wallDashRequested = other.wallDashRequested;
        staminaDrainRateMultiplier = other.staminaDrainRateMultiplier;
        climbSpeedMultiplier = other.climbSpeedMultiplier;
        inputDirection = new Vector3d(other.inputDirection);
        wishVelocity = new Vector3d(other.wishVelocity);
        climbingVelocity = new Vector3d(other.climbingVelocity);
        climbingFaceDirection = new Vector3i(other.climbingFaceDirection);
        entity = other.entity;
    }

    public boolean isWallClimbing() {
        return this.isWallClimbing;
    }

    public void setWallClimbing(boolean wallClimbing) {
        this.isWallClimbing = wallClimbing;
    }

    public boolean isWishClimb() {
        return wishClimb;
    }

    public void setWishClimb(boolean wishClimb) {
        this.wishClimb = wishClimb;
    }

    public boolean isCameraControls() {
        return cameraControls;
    }

    public void setCameraControls(boolean cameraControls) {
        if (this.cameraControls == cameraControls) {
            return;
        }

        this.cameraControls = cameraControls;
        climbUpPressed = false;
        climbDownPressed = false;
        climbLeftPressed = false;
        climbRightPressed = false;
        inputDirection.zero();
    }

    public void setClimbInput(ClimbInput input, boolean pressed) {
        if (cameraControls) {
            return;
        }

        switch (input) {
            case UP -> climbUpPressed = pressed;
            case DOWN -> climbDownPressed = pressed;
            case LEFT -> climbLeftPressed = pressed;
            case RIGHT -> climbRightPressed = pressed;
        }

        inputDirection.set(
                (climbRightPressed ? 1.0d : 0.0d) - (climbLeftPressed ? 1.0d : 0.0d),
                (climbUpPressed ? 1.0d : 0.0d) - (climbDownPressed ? 1.0d : 0.0d),
                0.0d
        );
        if (inputDirection.lengthSquared() > 1.0d) {
            inputDirection.normalize();
        }
    }

    public boolean isStaminaDepleted() {
        return this.staminaDepleted;
    }

    public void setStaminaDepleted(boolean staminaDepleted) {
        this.staminaDepleted = staminaDepleted;
    }

    public float getStaminaDrainRateMultiplier() {
        return this.staminaDrainRateMultiplier;
    }

    public void setStaminaDrainRateMultiplier(float staminaDrainRateMultiplier) {
        this.staminaDrainRateMultiplier = staminaDrainRateMultiplier;
    }

    public float getClimbSpeedMultiplier() {
        return climbSpeedMultiplier;
    }

    public void setClimbSpeedMultiplier(float climbSpeedMultiplier) {
        this.climbSpeedMultiplier = climbSpeedMultiplier;
    }

    public void resetStaminaDepletion() {
        staminaDepleted = false;
    }

    public void requestWallDash() {
        wallDashRequested = true;
    }

    public boolean consumeWallDashRequest() {
        boolean requested = wallDashRequested;
        wallDashRequested = false;
        return requested;
    }

    public void setInputDirection(Vector3d direction) {
        inputDirection.set(direction);
    }

    public void setInputDirection(Position position) {
        inputDirection.set(position.x, position.y, position.z);
    }

    public Vector3d getInputDirection() {
        return new Vector3d(inputDirection);
    }

    public void setWishVelocity(@Nonnull Vector3d velocity) {
        wishVelocity.set(velocity);
    }

    @Nonnull
    public Vector3d getWishVelocity() {
        return new Vector3d(wishVelocity);
    }

    @Nonnull
    public Vector3d getClimbingVelocity() {
        return new Vector3d(climbingVelocity);
    }

    @Nonnull
    public Vector3d updateClimbingVelocity(float dt) {
        double blend = 1.0d - Math.exp(-10.0d * Math.max(0.0f, dt));
        climbingVelocity.lerp(wishVelocity, blend);
        return new Vector3d(climbingVelocity);
    }

    public void resetClimbingVelocity() {
        wishVelocity.zero();
        climbingVelocity.zero();
    }

    public void setClimbingFaceDirection(@Nonnull Vector3i direction) {
        climbingFaceDirection = new Vector3i(direction);
    }

    @Nonnull
    public Vector3i getClimbingFaceDirection() {
        return new Vector3i(climbingFaceDirection);
    }

    public void clearClimbingFaceDirection() {
        climbingFaceDirection.set(0, 0, 0);
    }

    public float getClimbStillSpeedModifier() {
        return climbStillSpeedModifier;
    }

    public void setClimbStillSpeedModifier(float climbStillSpeedModifier) {
        this.climbStillSpeedModifier = climbStillSpeedModifier;
    }

    @Nonnull
    @Override
    public Component<EntityStore> clone() {
        return new WallClimbComponent(this);
    }

    public void addedToStore(Ref<EntityStore> ref)
    {
        entity = ref;
    }

    public void removedFromStore()
    {
        entity.getStore().assertThread();
        entity = null;
    }

    @Nullable
    public Ref<EntityStore> getReference() {
        return entity != null && entity.isValid() ? entity : null;
    }
}
