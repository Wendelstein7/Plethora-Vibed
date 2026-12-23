package io.sc3.plethora.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import io.sc3.plethora.api.IPlayerOwnable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.UUID;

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

    @Nullable
    public static GameProfile readProfile(@Nonnull CompoundTag nbt) {
        if (!nbt.contains("owner", CompoundTag.TAG_COMPOUND)) {
            return null;
        }

        CompoundTag owner = nbt.getCompound("owner");
        return new GameProfile(
            new UUID(owner.getLong("id_upper"), owner.getLong("id_lower")),
            owner.getString("name")
        );
    }

    public static void writeProfile(@Nonnull CompoundTag nbt, @Nullable GameProfile profile) {
        if (profile == null) {
            nbt.remove("owner");
        } else {
            CompoundTag owner = new CompoundTag();
            nbt.put("owner", owner);

            owner.putLong("id_upper", profile.getId().getMostSignificantBits());
            owner.putLong("id_lower", profile.getId().getLeastSignificantBits());
            owner.putString("name", profile.getName());
        }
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
