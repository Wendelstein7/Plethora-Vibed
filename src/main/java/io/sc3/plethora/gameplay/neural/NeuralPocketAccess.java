package io.sc3.plethora.gameplay.neural;

import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.pocket.IPocketAccess;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.UpgradeData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.Map;

/**
 * Proxy IPocketAccess for neural interfaces.
 */
public class NeuralPocketAccess implements IPocketAccess {
    private final NeuralComputer neural;
    private UpgradeData<IPocketUpgrade> upgradeData;
    private Vec3 position;

    public NeuralPocketAccess(NeuralComputer neural, Vec3 position) {
        this.neural = neural;
        this.position = position;
    }

  /**
   * Get the level in which the pocket computer exists.
   *
   * @return The pocket computer's level.
   */
  @Override
  public ServerLevel getLevel() {
    return this.neural.getLevel();
  }

  /**
   * Get the position of the pocket computer.
   *
   * @return The pocket computer's position.
   */
  @Override
  public Vec3 getPosition() {
    // This method can be called from off-thread, and so we must use the cached position rather than rereading
    // from the holder.
    return this.position;
  }

  public void updatePosition(Vec3 position) {
    this.position = position;
  }

  @Nullable
    @Override
    public Entity getEntity() {
        WeakReference<LivingEntity> ref = neural.getEntity();
        return ref != null ? ref.get() : null;
    }

    @Override
    public int getColour() {
        return -1;
    }

    @Override
    public void setColour(int colour) {}

    @Override
    public int getLight() {
        return -1;
    }

    @Override
    public void setLight(int colour) {}

  /**
   * Get the currently equipped upgrade.
   *
   * @return The currently equipped upgrade.
   * @see #getUpgradeNBTData()
   * @see #setUpgrade(UpgradeData)
   */
  @Override
  @Nullable
  public UpgradeData<IPocketUpgrade> getUpgrade() {
    return this.upgradeData;
  }

  /**
   * Set the upgrade for this pocket computer, also updating the item stack.
   * <p>
   * Note this method is not thread safe - it must be called from the server thread.
   *
   * @param upgrade The new upgrade to set it to, may be {@code null}.
   * @see #getUpgrade()
   */
  @Override
  public void setUpgrade(@Nullable UpgradeData<IPocketUpgrade> upgrade) {
    upgradeData = upgrade;
  }

  @Nonnull
    @Override
    public CompoundTag getUpgradeNBTData() {
        return new CompoundTag(); // TODO: Necessary to do anything with this?
    }

    @Override
    public void updateUpgradeNBTData() {

    }

    @Override
    public void invalidatePeripheral() {

    }

  /**
   * Get a list of all upgrades for the pocket computer.
   *
   * @return A collection of all upgrade names.
   * @deprecated This is a relic of a previous API, which no longer makes sense with newer versions of ComputerCraft.
   */
  @Deprecated
  public Map<ResourceLocation, IPeripheral> getUpgrades() {
    return Map.of();
  }
}
