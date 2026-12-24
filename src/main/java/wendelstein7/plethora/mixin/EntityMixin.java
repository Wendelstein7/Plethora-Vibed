package wendelstein7.plethora.mixin;

import wendelstein7.plethora.util.VelocityDeterminable;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public class EntityMixin implements VelocityDeterminable {
  @Unique
  private Vec3 prevPos = Vec3.ZERO;
  @Unique
  private Vec3 deltaPos = Vec3.ZERO;
  @Unique
  private ResourceKey<Level> prevWorld;

  @Override
  public void storePrevPos() {
    var entity = (Entity) (Object) this;
    var pos = entity.position();
    var world = entity.level().dimension();

    // Avoid velocity spikes when changing dimensions
    if (prevWorld != world) {
      prevWorld = world;
      deltaPos = Vec3.ZERO;
    } else {
      deltaPos = pos.subtract(prevPos);
    }

    prevPos = pos;
  }

  @Override
  public Vec3 getDeltaPos() {
    return deltaPos;
  }
}
