/*
 * Based on sc-library (https://github.com/SwitchCraftCC/sc-library), Copyright (c) 2022, used under the MIT License.
 */
package wendelstein7.plethora.gameplay.data.recipes

import com.mojang.serialization.codecs.RecordCodecBuilder
import wendelstein7.plethora.Plethora.ModId
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents.POTION_CONTENTS
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.Potion
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.crafting.display.SlotDisplay
import java.util.stream.Stream

/** Matches any potion with the given effect. The [potion] is used to display the ingredient. */
class IngredientBrew(
  private val effect: Holder<MobEffect>,
  private val potion: Holder<Potion>
) : CustomIngredient {
  override fun items(): Stream<Holder<Item>> = POTION_ITEMS.stream().map(BuiltInRegistries.ITEM::wrapAsHolder)

  override fun requiresTesting() = true

  override fun test(target: ItemStack): Boolean =
    target.get(POTION_CONTENTS)?.allEffects?.any { it.effect == effect } ?: false

  override fun display(): SlotDisplay = SlotDisplay.Composite(POTION_ITEMS.map {
    SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(PotionContents.createItemStack(it, potion)))
  })

  override fun getSerializer(): CustomIngredientSerializer<*> = Serializer

  object Serializer : CustomIngredientSerializer<IngredientBrew> {
    private val ID = ModId("brew")

    private val CODEC = RecordCodecBuilder.mapCodec<IngredientBrew> { i ->
      i.group(
        MobEffect.CODEC.fieldOf("effect").forGetter { it.effect },
        Potion.CODEC.fieldOf("potion").forGetter { it.potion }
      ).apply(i, ::IngredientBrew)
    }

    private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, IngredientBrew> = StreamCodec.composite(
      MobEffect.STREAM_CODEC, { it.effect },
      Potion.STREAM_CODEC, { it.potion },
      ::IngredientBrew
    )

    override fun getIdentifier() = ID
    override fun getCodec() = CODEC
    override fun getStreamCodec() = STREAM_CODEC
  }

  companion object {
    private val POTION_ITEMS = listOf(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)
  }
}
