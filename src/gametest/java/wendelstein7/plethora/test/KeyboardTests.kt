package wendelstein7.plethora.test

import dan200.computercraft.shared.computer.inventory.AbstractComputerMenu
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.event.player.UseBlockCallback
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.GameType
import net.minecraft.world.phys.Vec3

class KeyboardTests {
  /** Other mods can stop someone from using a computer which is far away, just like one which is close. */
  @GameTest(maxTicks = 100)
  fun claimedComputer(helper: GameTestHelper) = with(helper) {
    val computer = BlockPos(2, 2, 7)
    val absolute = absolutePos(computer)
    var allowed = false
    var asked = 0
    UseBlockCallback.EVENT.register { _, world, _, hit ->
      if (world !== level || hit.blockPos != absolute) return@register InteractionResult.PASS
      asked++
      if (allowed) InteractionResult.PASS else InteractionResult.FAIL
    }

    placeComputer(computer, "os.sleep(100)")
    val player = makeMockServerPlayerInLevel()
    player.setGameMode(GameType.SURVIVAL)
    val keyboard = ItemStack(ModItems.KEYBOARD_MODULE)
    player.setItemInHand(InteractionHand.MAIN_HAND, keyboard)

    fun use(): Boolean {
      player.snapTo(absoluteVec(Vec3(2.5, 1.0, 0.5)), 0f, 0f)
      player.gameMode.useItem(player, level, keyboard, InteractionHand.MAIN_HAND)
      return player.containerMenu is AbstractComputerMenu
    }

    runAfterDelay(20) {
      try {
        check(!use(), "Opened a computer which is protected")
        checkEquals(1, asked, "Times asked")
        allowed = true
        check(use(), "Did not open the computer")
        checkEquals(2, asked, "Times asked")
      } finally {
        level.server.playerList.remove(player)
      }
      succeed()
    }
  }
}
