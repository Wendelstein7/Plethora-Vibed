package wendelstein7.plethora.gameplay.neural;

import dan200.computercraft.api.pocket.IPocketAccess;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.MutableUpgradeHandle;
import dan200.computercraft.core.computer.ComputerSide;
import dan200.computercraft.impl.AbstractUpgradeHolder;
import dan200.computercraft.impl.UpgradeData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.ref.WeakReference;

/**
 * Proxy {@link IPocketAccess} for a single pocket upgrade in a neural interface.
 */
@SuppressWarnings("NonExtendableApiUsage")
public class NeuralPocketAccess implements IPocketAccess {
    private final NeuralComputer neural;
    private final int slot;
    private final ComputerSide side;
    private final UpgradeHolder upgrade;

    public NeuralPocketAccess(NeuralComputer neural, int slot, ComputerSide side, UpgradeData<IPocketUpgrade> upgrade) {
        this.neural = neural;
        this.slot = slot;
        this.side = side;
        this.upgrade = new UpgradeHolder(upgrade);
    }

    void update() {
        upgrade.getUpgrade().update(this, upgrade.getHandle(), neural.getPeripheral(side));
    }

    @Nonnull
    @Override
    public ServerLevel getLevel() {
        return neural.getLevel();
    }

    @Nonnull
    @Override
    public Vec3 getPosition() {
        // This method can be called from off-thread, and so we must use the cached position rather than rereading
        // from the owner.
        return neural.getOwnerPosition();
    }

    @Nullable
    @Override
    public Entity getEntity() {
        WeakReference<LivingEntity> ref = neural.getEntity();
        return ref != null ? ref.get() : null;
    }

    @Override
    public boolean isActive() {
        return getEntity() != null;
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

    @Nullable
    @Override
    public MutableUpgradeHandle<IPocketUpgrade> getUpgrade() {
        return neural.hasUpgrade(slot, this) ? upgrade.getHandle() : null;
    }

    @Override
    public void invalidatePeripheral() {
        neural.setPeripheral(side, upgrade.getUpgrade().createPeripheral(this));
    }

    /** The upgrade in this slot. Changes made by the upgrade are saved on the neural interface. */
    private final class UpgradeHolder extends AbstractUpgradeHolder<IPocketUpgrade> {
        private UpgradeHolder(UpgradeData<IPocketUpgrade> upgrade) {
            super(upgrade);
        }

        @Override
        protected void requireValid() {
            if (!neural.hasUpgrade(slot, NeuralPocketAccess.this)) throw new IllegalStateException("Upgrade is no longer present");
            neural.requireStack();
        }

        @Override
        protected void setChanged() {
            neural.saveUpgrade(slot, getUpgradeData());
        }

        @Override
        protected void remove() {
            neural.removeUpgrade(slot);
        }
    }
}
