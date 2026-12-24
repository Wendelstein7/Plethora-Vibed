package wendelstein7.plethora.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import wendelstein7.plethora.api.IPlayerOwnable;
import wendelstein7.plethora.gameplay.modules.BoundPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class PlayerHelpers {
    @Nullable
    public static GameProfile getProfile(Entity entity) {
        if (entity instanceof Player player) {
            return player.getGameProfile();
        } else if (entity instanceof IPlayerOwnable playerOwnable) {
            return playerOwnable.getOwningProfile();
        } else {
            return null;
        }
    }

    /** Read a profile written by {@link #writeProfile}. Only the player's ID and name are saved. */
    @Nullable
    public static GameProfile readProfile(@Nonnull ValueInput input) {
        return input.read("owner", BoundPlayer.CODEC).map(BoundPlayer::toProfile).orElse(null);
    }

    public static void writeProfile(@Nonnull ValueOutput output, @Nullable GameProfile profile) {
        if (profile != null) output.store("owner", BoundPlayer.CODEC, BoundPlayer.of(profile));
    }

    public static HitResult raycast(ServerPlayer player) {
        return raycast(player, 4.0f); // Default non-creative interaction range
    }

    public static HitResult raycast(ServerPlayer player, float range) {
        float tickDelta = 1.0f;

        // Try to hit a block
        HitResult blockHit = player.pick(range, tickDelta, false);

        Vec3 vec3d = player.getEyePosition(tickDelta);
        Vec3 vec3d2 = player.getViewVector(tickDelta);
        Vec3 vec3d3 = vec3d.add(vec3d2.x * range, vec3d2.y * range, vec3d2.z * range);

        // Try to hit an entity
        Vec3 cam = player.getEyePosition(tickDelta);
        Vec3 rotationVec = player.getViewVector(tickDelta);
        Vec3 end = cam.add(rotationVec.scale(range));
        AABB box = player.getBoundingBox().expandTowards(rotationVec.scale(range)).inflate(1.0);

        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(player, cam, end, box, e ->
            !e.isSpectator() && e.showVehicleHealth(), range * range);

        if (entityHit != null) {
            // Figure out which is closer
            double entityDistance = cam.distanceToSqr(entityHit.getLocation());
            double blockDistance = blockHit != null ? cam.distanceToSqr(blockHit.getLocation()) : Double.MAX_VALUE;
            if (blockHit == null || entityDistance < blockDistance) {
                return entityHit;
            } else {
                return blockHit;
            }
        } else {
            return blockHit;
        }
    }
}
