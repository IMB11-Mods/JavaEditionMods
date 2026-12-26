package dev.imb11.mru.worldconfigs;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Objects;

@ApiStatus.Internal
public final class SceneSession {
    private static final Logger LOGGER = LoggerFactory.getLogger("MRU");
    private static final float TAN = (float) Math.tan(Math.toRadians(SceneView.FOV / 2));
    private static final float MIN_ASPECT = 1.52F;
    private static final float OPENED_ZOOM = 0.6F;
    private static final float EASING = 5.5F;
    private static final float FADE_SECONDS = 0.4F;
    private static final float MAX_DELTA = 0.1F;
    private static final long BUILD_NANOS = 8_000_000;
    private static @Nullable SceneSession current;

    private final HubScreen hub;
    private final WorldConfig config;
    private final Vector3f offset = new Vector3f();
    private @Nullable Scene scene;
    private @Nullable SceneLevel level;
    private @Nullable SceneActors actors;
    private @Nullable SceneRenderer renderer;
    private @Nullable String highlighted;
    private @Nullable String opened;
    private @Nullable String hovered;
    private boolean failed;
    private long lastFrame = System.nanoTime();
    private float time;
    private float zoom = 1;
    private float cover = 1;

    private SceneSession(HubScreen hub, WorldConfig config) {
        this.hub = hub;
        this.config = config;
    }

    static SceneSession open(HubScreen hub, WorldConfig config) {
        if (current == null || current.hub != hub) {
            if (current != null) {
                current.close();
            }
            current = new SceneSession(hub, config);
            current.load();
        }
        return current;
    }

    public static void tick() {
        if (current == null) {
            return;
        }
        Screen shown = WorldConfig.shown();
        if (shown == current.hub || current.isBehind(shown)) {
            current.tickLevel();
        } else {
            current.close();
            current = null;
        }
    }

    public static boolean drawBackdrop(Screen screen, GuiGraphicsExtractor graphics) {
        if (current == null || current.scene == null || !current.isBehind(screen)) {
            return false;
        }
        current.draw(graphics, screen.width, screen.height);
        return !current.failed;
    }

    private boolean isBehind(@Nullable Screen screen) {
        if (opened == null || screen == null || screen == hub) {
            return false;
        }
        Class<?> type = screen.getClass();
        Screen parent = hub.parent();
        return (parent == null || type != parent.getClass())
            && (type == ConfirmScreen.class || type == ConfirmLinkScreen.class || !type.getName().startsWith("net.minecraft."));
    }

    private void load() {
        Scene.load(config).thenAcceptAsync(loaded -> {
            if (current == this) {
                level = SceneLevel.create(loaded);
                actors = new SceneActors(loaded, level, config);
                renderer = SceneRenderer.create(loaded);
                scene = loaded;
            }
        }, Minecraft.getInstance()).exceptionallyAsync(error -> {
            fail(error);
            return null;
        }, Minecraft.getInstance());
    }

    private void tickLevel() {
        Minecraft minecraft = Minecraft.getInstance();
        if (level == null || minecraft.hasSingleplayerServer() && !minecraft.isPaused()) {
            return;
        }
        try {
            String zone = active();
            if (!Objects.equals(zone, hovered)) {
                hovered = zone;
                level.hover(zone == null ? null : scene.definition().zones().get(zone));
            }
            level.tick();
        } catch (RuntimeException | LinkageError e) {
            LOGGER.error("Config scene {} stopped ticking", config.scene, e);
            level = null;
        }
    }

    private @Nullable String active() {
        return highlighted == null ? opened : highlighted;
    }

    private void fail(Throwable error) {
        LOGGER.error("Failed to show config scene {}", config.scene, error);
        failed = true;
        close();
    }

    private void close() {
        if (renderer != null) {
            renderer.close();
        }
        renderer = null;
        actors = null;
        level = null;
        scene = null;
    }

    @Nullable Scene scene() {
        return scene;
    }

    boolean failed() {
        return failed;
    }

    boolean ready() {
        return renderer != null && cover < 1;
    }

    void highlight(@Nullable String zone) {
        highlighted = zone;
    }

    @Nullable String highlighted() {
        return highlighted;
    }

    void opened(@Nullable String zone) {
        opened = zone;
    }

    void draw(GuiGraphicsExtractor graphics, int width, int height) {
        long now = System.nanoTime();
        float delta = Math.min((now - lastFrame) / 1e9F, MAX_DELTA);
        lastFrame = now;
        time += delta;
        if (scene == null) {
            return;
        }
        int background = scene.definition().environment().background();
        try {
            if (renderer.build(BUILD_NANOS)) {
                renderer.draw(advance(delta, width, height), graphics, width, height);
                cover = Math.max(0, cover - delta / FADE_SECONDS);
            }
        } catch (RuntimeException | LinkageError e) {
            fail(e);
            return;
        }
        if (cover > 0) {
            graphics.fill(0, 0, width, height, Math.round(cover * 255) << 24 | background);
        }
    }

    private SceneView advance(float delta, int width, int height) {
        Vec3 target = opened == null ? Vec3.ZERO : scene.definition().zones().get(opened).center().subtract(focus());
        float step = 1 - (float) Math.exp(-EASING * delta);
        offset.lerp(target.toVector3f(), step);
        zoom += ((opened == null ? 1 : OPENED_ZOOM) - zoom) * step;
        actors.state(active(), opened);

        float distance = zoom * restingDistance(width, height);
        float reach = reach();
        String outlined = WorldConfig.shown() == hub ? highlighted : null;
        return new SceneView(modelView(offset, distance), Math.max(distance * 0.05F, distance - reach), distance + reach, outlined, actors, time, delta);
    }

    Vector3f project(Vec3 scenePoint, int width, int height) {
        Vector3f eye = modelView(offset, zoom * restingDistance(width, height)).transformPosition(scenePoint.subtract(focus()).toVector3f());
        float scale = height / (2 * TAN) / -eye.z;
        return new Vector3f(width / 2F + eye.x * scale, height / 2F - eye.y * scale, -eye.z);
    }

    @Nullable String pick(double mouseX, double mouseY, int width, int height) {
        float distance = restingDistance(width, height);
        float pixel = 2 * TAN / height;
        Vector3f ray = new Vector3f((float) (mouseX - width / 2F) * pixel, (float) (height / 2F - mouseY) * pixel, -1).mul(distance + reach());
        Matrix4f eyeToFocus = modelView(new Vector3f(), distance).invertAffine();
        Vec3 from = new Vec3(eyeToFocus.transformPosition(new Vector3f())).add(focus());
        Vec3 to = new Vec3(eyeToFocus.transformPosition(ray)).add(focus());

        BlockHitResult hit = scene.volume().clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty()));
        SceneActors.Hit actor = actors.pick(from, to);
        if (actor != null && actor.distance() < from.distanceTo(hit.getLocation())) {
            return actor.zone();
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = scene.volume().getBlockState(pos);
        return scene.definition().zones().entrySet().stream()
            .filter(zone -> zone.getValue().contains(pos, state))
            .map(Map.Entry::getKey)
            .findFirst().orElse(null);
    }

    private Vec3 focus() {
        return scene.definition().camera().focus();
    }

    private float reach() {
        return (float) Vec3.atLowerCornerOf(scene.volume().size()).length();
    }

    private float restingDistance(int width, int height) {
        return scene.definition().camera().viewHeight() / (2 * TAN) * Math.max(1, MIN_ASPECT * height / width);
    }

    private Matrix4f modelView(Vector3f offset, float distance) {
        SceneDefinition.Camera camera = scene.definition().camera();
        return new Matrix4f().translation(0, 0, -distance)
            .rotateX((float) Math.toRadians(camera.pitch()))
            .rotateY((float) Math.toRadians(camera.yaw() + 180))
            .translate(-offset.x, -offset.y, -offset.z);
    }
}
