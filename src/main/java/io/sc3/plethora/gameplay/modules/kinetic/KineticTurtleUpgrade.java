package io.sc3.plethora.gameplay.modules.kinetic;

import dan200.computercraft.api.turtle.*;
import dan200.computercraft.api.upgrades.MutableUpgradeHandle;
import dan200.computercraft.api.upgrades.UpgradeType;
import net.minecraft.world.item.Item;
import io.sc3.plethora.util.Tuple;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.Direction;
import io.sc3.plethora.api.IPlayerOwnable;
import io.sc3.plethora.core.TurtleUpgradeModule;
import io.sc3.plethora.gameplay.PlethoraFakePlayer;
import io.sc3.plethora.gameplay.registry.Registration.ModTurtleUpgradeTypes;
import io.sc3.plethora.integration.PlayerInteractionHelpers;
import io.sc3.plethora.integration.computercraft.TurtleFakePlayerProvider;
import io.sc3.plethora.util.PlayerHelpers;

import javax.annotation.Nonnull;

public class KineticTurtleUpgrade extends TurtleUpgradeModule {
    public KineticTurtleUpgrade(@Nonnull Item item) {
        super(item);
    }

    @Nonnull
    @Override
    public UpgradeType<? extends ITurtleUpgrade> getType() {
        return ModTurtleUpgradeTypes.KINETIC_AUGMENT;
    }

    @Nonnull
    @Override
    public TurtleUpgradeType getUpgradeType() {
        return TurtleUpgradeType.BOTH;
    }

    @Nonnull
    @Override
    public TurtleCommandResult useTool(@Nonnull ITurtleAccess turtle, @Nonnull TurtleSide side, @Nonnull MutableUpgradeHandle<ITurtleUpgrade> handle, @Nonnull TurtleVerb verb, @Nonnull Direction direction) {
        // TODO: Check module blacklist

        IPlayerOwnable ownable = new TurtlePlayerOwnable(turtle);
        PlethoraFakePlayer fakePlayer = TurtleFakePlayerProvider.getPlayer(turtle, ownable);

        // Sync the turtle's inventory with the fake player
        TurtleFakePlayerProvider.load(fakePlayer, turtle, direction);

        try {
            HitResult baseHit = PlayerHelpers.raycast(fakePlayer, 1.5f);

            if (verb == TurtleVerb.DIG && baseHit.getType() == HitResult.Type.BLOCK) {
                BlockHitResult hit = (BlockHitResult) baseHit;
                Tuple<Boolean, String> previous = null;

                // We dig multiple times to make up for the delay that turtle.dig results in
                for (int i = 0; i < 4; i++) {
                    Tuple<Boolean, String> result = fakePlayer.dig(hit.getBlockPos(), hit.getDirection());
                    if (result.getA()) {
                        previous = result;
                    } else {
                        return previous != null ? toResult(previous) : toResult(result);
                    }
                }

                return toResult(previous);
            } else if (verb == TurtleVerb.ATTACK && baseHit.getType() == HitResult.Type.ENTITY) {
                EntityHitResult hit = (EntityHitResult) baseHit;
                return toResult(PlayerInteractionHelpers.attack(fakePlayer, hit.getEntity(), hit));
            } else {
                return TurtleCommandResult.failure("Nothing to do here");
            }
        } finally {
            fakePlayer.stopUsingItem();

            TurtleFakePlayerProvider.unload(fakePlayer, turtle);
            fakePlayer.updateCooldown();
        }
    }

    private static TurtleCommandResult toResult(Tuple<Boolean, String> result) {
        return result.getA()
            ? TurtleCommandResult.success(new Object[]{ result.getB() })
            : TurtleCommandResult.failure(result.getB());
    }
}
