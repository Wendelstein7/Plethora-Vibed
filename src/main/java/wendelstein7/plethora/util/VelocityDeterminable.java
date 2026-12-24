package wendelstein7.plethora.util;

import net.minecraft.world.phys.Vec3;

public interface VelocityDeterminable {
  void storePrevPos();

  Vec3 getDeltaPos();
}
