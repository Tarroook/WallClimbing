package net.tarook.wallclimbing;

import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.event.events.player.PlayerInputActionEvent;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.Config;
import net.tarook.wallclimbing.commands.WallClimbCommand;

import javax.annotation.Nonnull;

public class WallClimbPlugin extends JavaPlugin {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    private final Config<WallClimbConfig> config;
    private static WallClimbPlugin instance;
    private ComponentType<EntityStore, WallClimbComponent> wallClimbComponentType;

    public WallClimbPlugin(@Nonnull JavaPluginInit init) {
        super(init);
        LOGGER.atInfo().log("Initializing " + getName() + " version " + getManifest().getVersion().toString());

        config = withConfig("WallClimbing", WallClimbConfig.CODEC);
        instance = this;
    }

    @Override
    protected void setup() {
        LOGGER.atInfo().log("Setting up plugin " + getName());

        config.save();

        getCommandRegistry().registerCommand(new WallClimbCommand(config));

        wallClimbComponentType = getEntityStoreRegistry()
                .registerComponent(WallClimbComponent.class, WallClimbComponent::new);

        setupInputActions();
    }

    @Override
    protected void start() {
        getEntityStoreRegistry().registerSystem(
                new WallClimbSystems.WallClimbHolderSystem(wallClimbComponentType));
        getEntityStoreRegistry().registerSystem(
                new WallClimbSystems.WallClimbRefSystem(wallClimbComponentType));
        getEntityStoreRegistry().registerSystem(
                new WallClimbSystems.WallClimbTickSystem(wallClimbComponentType, config));
    }

    private void setupInputActions() {
        registerInputAction(PlayerInputActionEvent.Started.class, "IA_Wallclimb", event -> {
            setClimbActionHeld(event.getPlayerRefComponent(), true);
        });
        registerInputAction(PlayerInputActionEvent.Completed.class, "IA_Wallclimb", event -> {
            setClimbActionHeld(event.getPlayerRefComponent(), false);
        });
        registerInputAction(PlayerInputActionEvent.Canceled.class, "IA_Wallclimb", event -> {
            setClimbActionHeld(event.getPlayerRefComponent(), false);
        });
        registerInputAction(PlayerInputActionEvent.Started.class, "IA_Walldash", event -> {
            requestWallDash(event.getPlayerRefComponent());
        });

        registerMovementInputAction("IA_Wallclimb_Up", WallClimbComponent.ClimbInput.UP);
        registerMovementInputAction("IA_Wallclimb_Down", WallClimbComponent.ClimbInput.DOWN);
        registerMovementInputAction("IA_Wallclimb_Left", WallClimbComponent.ClimbInput.LEFT);
        registerMovementInputAction("IA_Wallclimb_Right", WallClimbComponent.ClimbInput.RIGHT);
    }

    private void registerMovementInputAction(String actionId, WallClimbComponent.ClimbInput input) {
        registerInputAction(PlayerInputActionEvent.Started.class, actionId, event -> {
            setMovementInput(event.getPlayerRefComponent(), input, true);
        });
        registerInputAction(PlayerInputActionEvent.Completed.class, actionId, event -> {
            setMovementInput(event.getPlayerRefComponent(), input, false);
        });
        registerInputAction(PlayerInputActionEvent.Canceled.class, actionId, event -> {
            setMovementInput(event.getPlayerRefComponent(), input, false);
        });
    }

    private void setClimbActionHeld(PlayerRef playerRef, boolean held) {
        var reference = playerRef.getReference();
        if (reference == null || !reference.isValid()) {
            return;
        }

        reference.getStore().getExternalData().getWorld().execute(() -> {
            if (!reference.isValid()) {
                return;
            }

            WallClimbComponent component = reference.getStore().getComponent(reference, wallClimbComponentType);
            if (component != null) {
                component.setWishClimb(held);
            }
        });
    }

    private void requestWallDash(PlayerRef playerRef) {
        var reference = playerRef.getReference();
        if (reference == null || !reference.isValid()) {
            return;
        }

        reference.getStore().getExternalData().getWorld().execute(() -> {
            if (!reference.isValid()) {
                return;
            }

            WallClimbComponent component = reference.getStore().getComponent(reference, wallClimbComponentType);
            if (component != null && component.isWallClimbing()) {
                component.requestWallDash();
            }
        });
    }

    private void setMovementInput(PlayerRef playerRef, WallClimbComponent.ClimbInput input, boolean pressed) {
        var reference = playerRef.getReference();
        if (reference == null || !reference.isValid()) {
            return;
        }

        reference.getStore().getExternalData().getWorld().execute(() -> {
            if (!reference.isValid()) {
                return;
            }

            WallClimbComponent component = reference.getStore().getComponent(reference, wallClimbComponentType);
            if (component != null) {
                component.setClimbInput(input, pressed);
            }
        });
    }

    @Nonnull
    public ComponentType<EntityStore, WallClimbComponent> getWallClimbComponentType() {
        return wallClimbComponentType;
    }

    @Nonnull
    public static WallClimbPlugin get() {
        return instance;
    }

    public static HytaleLogger getHytaleLogger() {
        return LOGGER;
    }
}
