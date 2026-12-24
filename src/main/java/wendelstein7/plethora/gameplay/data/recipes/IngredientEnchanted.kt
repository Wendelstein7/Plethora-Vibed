/*
 * Based on sc-library (https://github.com/SwitchCraftCC/sc-library), Copyright (c) 2022, used under the MIT License.
 */
package wendelstein7.plethora.gameplay.data.recipes

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import wendelstein7.plethora.Plethora.ModId
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.EnchantmentHelper
import java.util.stream.Stream

/** Matches any item or enchanted book with an enchantment of at least the given level. */
class IngredientEnchanted(
  private val enchantment: Holder<Enchantment>,
  private val minLevel: Int
) : CustomIngredient {
  override fun items(): Stream<Holder<Item>> = Stream.concat(
    Stream.of(BuiltInRegistries.ITEM.wrapAsHolder(Items.ENCHANTED_BOOK)),
    enchantment.value().definition().supportedItems().stream()
  ).distinct()

  override fun requiresTesting() = true

  override fun test(target: ItemStack): Boolean =
    EnchantmentHelper.getEnchantmentsForCrafting(target).getLevel(enchantment) >= minLevel

  override fun getSerializer(): CustomIngredientSerializer<*> = Serializer

  object Serializer : CustomIngredientSerializer<IngredientEnchanted> {
    private val ID = ModId("enchantment")

    private val CODEC = RecordCodecBuilder.mapCodec<IngredientEnchanted> { i ->
      i.group(
        Enchantment.CODEC.fieldOf("id").forGetter { it.enchantment },
        Codec.INT.fieldOf("level").forGetter { it.minLevel }
      ).apply(i, ::IngredientEnchanted)
    }

    private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, IngredientEnchanted> = StreamCodec.composite(
      Enchantment.STREAM_CODEC, { it.enchantment },
      ByteBufCodecs.VAR_INT, { it.minLevel },
      ::IngredientEnchanted
    )

    override fun getIdentifier() = ID
    override fun getCodec() = CODEC
    override fun getStreamCodec() = STREAM_CODEC
  }
}
