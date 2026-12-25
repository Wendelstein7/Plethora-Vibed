package wendelstein7.plethora.test.client

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.NativeImage
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlock
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlockEntity
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import java.nio.file.Files
import kotlin.math.abs

private val POS = BlockPos(0, -50, 0)

/** Inserts and removes modules by looking at the slots of manipulators, and checks where these are drawn. */
class ManipulatorTests : FabricClientGameTest {
  override fun runTest(context: ClientGameTestContext) = Run(context).run()

  private class Run(context: ClientGameTestContext) : Scenes(context) {
    override fun scenes() {
      for (block in listOf(ModBlocks.MANIPULATOR_MARK_1, ModBlocks.MANIPULATOR_MARK_2).filterIsInstance<ManipulatorBlock>()) {
        for (facing in Direction.entries) scene("${block.type} facing $facing") { manipulator(block, facing) }
      }
    }

    private val manipulator get() = server.computeOnServer<ManipulatorBlockEntity, RuntimeException> {
      it.overworld().getBlockEntity(POS) as ManipulatorBlockEntity
    }

    private fun hold(stack: ItemStack) {
      onPlayer { it.setItemInHand(InteractionHand.MAIN_HAND, stack) }
      context.waitTicks(2)
    }

    private fun lookAt(target: Vec3, from: Direction) {
      val eyes = target.add(from.unitVec3.scale(1.5))
      val (yaw, pitch) = when (from) {
        Direction.UP -> 0f to 90f
        Direction.DOWN -> 0f to -90f
        else -> from.opposite.toYRot() to 0f
      }
      onPlayer {
        it.abilities.flying = true
        it.onUpdateAbilities()
      }
      command("tp @a ${eyes.x} ${eyes.y - 1.62} ${eyes.z} $yaw $pitch")
    }

    private fun manipulator(block: ManipulatorBlock, facing: Direction) {
      server.runOnServer<RuntimeException> {
        it.overworld().setBlockAndUpdate(POS, block.defaultBlockState().setValue(ManipulatorBlock.FACING, facing))
      }
      val side = facing.opposite
      val name = "manipulator_${block.type.size()}_$facing"

      for ((slot, box) in block.type.boxesFor(side).withIndex()) {
        val what = "$name slot $slot"
        hold(ItemStack(ModItems.SCANNER_MODULE))
        lookAt(box.center.add(Vec3.atLowerCornerOf(POS)), side)
        if (slot == 0) screenshot("${name}_outline")

        // Hide the hand and outline, so the only thing which changes is the item
        input.pressKey(InputConstants.KEY_F1)
        val before = picture()
        input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
        context.waitTicks(3)
        checkEquals(listOf(slot), (0 until block.type.size()).filter { !manipulator.getStack(it).isEmpty }, "$what after inserting")
        val after = picture()
        checkChanged(before, after, what)
        input.pressKey(InputConstants.KEY_F1)
        if (slot == 0) screenshot("${name}_item")

        // Other items can't replace it, and an empty hand removes it
        hold(ItemStack.EMPTY)
        context.waitTicks(3)
        input.pressMouse(InputConstants.MOUSE_BUTTON_RIGHT)
        context.waitTicks(3)
        check(manipulator.getStack(slot).isEmpty) { "$what was not removed" }
        command("clear @a", "kill @e[type=item]")
      }
    }

    private fun picture(): NativeImage {
      context.waitTicks(1)
      val path = context.takeScreenshot(TestScreenshotOptions.of("situation_manipulator_slot").disableCounterPrefix())
      return Files.newInputStream(path).use(NativeImage::read)
    }

    /** Check that something appeared in the middle of the screen. */
    private fun checkChanged(before: NativeImage, after: NativeImage, what: String): Unit = before.use { after.use {
      var count = 0; var totalX = 0; var totalY = 0
      for (x in 200 until before.width - 200) for (y in 40 until before.height - 40) {
        val a = before.getPixel(x, y); val b = after.getPixel(x, y)
        if (listOf(16, 8, 0).sumOf { abs((a shr it and 0xFF) - (b shr it and 0xFF)) } < 60) continue
        count++; totalX += x; totalY += y
      }
      check(count > 20) { "$what: item is not visible" }
      if (count <= 20) return
      val x = totalX / count - before.width / 2; val y = totalY / count - before.height / 2
      check(abs(x) < 20 && abs(y) < 20) { "$what: item is $x, $y pixels away from its slot" }
    } }
  }
}
