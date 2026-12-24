package wendelstein7.plethora.gameplay.manipulator

import wendelstein7.plethora.util.ext.rotate
import wendelstein7.plethora.util.ext.toDiv16
import wendelstein7.plethora.util.ext.toMul16
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlock.Companion.OFFSET
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlock.Companion.PIX
import net.minecraft.world.item.ItemStack
import net.minecraft.util.StringRepresentable
import net.minecraft.core.NonNullList
import net.minecraft.world.phys.AABB
import net.minecraft.core.Direction
import java.util.*

enum class ManipulatorType(
  val scale: Float,
  private vararg val boxes: AABB
) : StringRepresentable {
  MARK_1(
    0.5f,
    AABB(PIX * 5, OFFSET, PIX * 5, PIX * 11, OFFSET + PIX, PIX * 11)
  ),
  MARK_2(
    0.25f,
    AABB(PIX * 3, OFFSET, PIX * 3, PIX * 5, OFFSET + PIX, PIX * 5),
    AABB(PIX * 3, OFFSET, PIX * 11, PIX * 5, OFFSET + PIX, PIX * 13),
    AABB(PIX * 11, OFFSET, PIX * 3, PIX * 13, OFFSET + PIX, PIX * 5),
    AABB(PIX * 11, OFFSET, PIX * 11, PIX * 13, OFFSET + PIX, PIX * 13),
    AABB(PIX * 7, OFFSET, PIX * 7, PIX * 9, OFFSET + PIX, PIX * 9)
  );

  private val facingBoxes by lazy {
    Direction.entries.associateWith { dir ->
      boxes.map { it.toMul16().rotate(dir).toDiv16() }
    }
  }

  override fun getSerializedName() = name.lowercase(Locale.ROOT)

  fun size() = boxes.size
  fun boxesFor(facing: Direction) =
    facingBoxes[facing] ?: facingBoxes[Direction.DOWN]!!

  fun defaultStacks(): NonNullList<ItemStack> =
    NonNullList.withSize(size(), ItemStack.EMPTY)
}
