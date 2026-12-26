package wendelstein7.plethora.integration.vanilla.meta.blockentity

import wendelstein7.plethora.api.meta.BasicMetaProvider
import net.minecraft.world.level.block.entity.SignBlockEntity
import net.minecraft.world.level.block.entity.SignText
import net.minecraft.world.level.block.entity.SignTextSlot
import net.minecraft.network.chat.Component

object SignBlockEntityMeta : BasicMetaProvider<SignBlockEntity>(
  description = "Provides the text upon the sign."
) {
  override fun getMeta(target: SignBlockEntity) =
    mapOf("lines" to target.lines)
}

/**
 * The text as UTF-8, just like `setSignText` expects. CC: Tweaked would replace all characters which are not in Latin-1 if
 * these were strings.
 */
val SignBlockEntity.lines: Map<Int, ByteArray>
  get() = (1 .. 8).associateWith { getText(if (it <= 4) SignTextSlot.FRONT else SignTextSlot.BACK).getMessages(true)[(it - 1) % 4].string.toByteArray() }

// Two different copies of messages here (non-filtered and filtered respectively)
// TODO: This currently bypasses text filtering, though I am not aware of any JE servers using it at the moment
fun SignText.withMessages(messages: List<Component>): SignText =
  SignText(messages, messages, color, hasGlowingText())
