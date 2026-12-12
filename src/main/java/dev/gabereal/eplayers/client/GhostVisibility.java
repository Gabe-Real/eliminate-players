package dev.gabereal.eplayers.client;

import dev.gabereal.eplayers.EliminatePlayers;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.Window;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Decides whether an eliminated player should be hidden this frame.
 * They only show when they sit right at the edge of your screen, so you catch
 * them in the corner of your eye but they vanish as soon as you look at them
 */
public final class GhostVisibility {
    public static final double EDGE_THRESHOLD = 0.75;

    private static final Vec3d WORLD_UP = new Vec3d(0, 1, 0);

    private GhostVisibility() {}

    public static boolean isEliminated(Entity entity) {
        return entity instanceof PlayerEntity && EliminatePlayers.bannedUuids.contains(entity.getUuid());
    }

    public static boolean shouldHide(Entity entity, float tickDelta) {
        if (!isEliminated(entity)) return false;

        MinecraftClient client = MinecraftClient.getInstance();
        Camera camera = client.gameRenderer.getCamera();
        if (camera == null || !camera.isReady()) return false;

        Vec3d target = entity.getLerpedPos(tickDelta).add(0, entity.getHeight() / 2.0, 0);
        Vec3d toEntity = target.subtract(camera.getPos());

        Vec3d forward = Vec3d.fromPolar(camera.getPitch(), camera.getYaw());
        Vec3d right = forward.crossProduct(WORLD_UP);
        if (right.lengthSquared() < 1.0E-6) return false;
        right = right.normalize();
        Vec3d up = right.crossProduct(forward).normalize();

        double depth = toEntity.dotProduct(forward);
        if (depth <= 0) return false;

        Window window = client.getWindow();
        double aspect = (double) window.getFramebufferWidth() / Math.max(1, window.getFramebufferHeight());
        double tanHalfVertical = Math.tan(Math.toRadians(client.options.getFov().getValue() / 2.0));
        double tanHalfHorizontal = tanHalfVertical * aspect;

        double screenX = toEntity.dotProduct(right) / (depth * tanHalfHorizontal);
        double screenY = toEntity.dotProduct(up) / (depth * tanHalfVertical);

        return Math.max(Math.abs(screenX), Math.abs(screenY)) < EDGE_THRESHOLD;
    }
}
