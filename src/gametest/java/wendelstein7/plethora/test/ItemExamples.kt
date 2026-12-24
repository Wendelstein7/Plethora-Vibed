package wendelstein7.plethora.test

import com.mojang.brigadier.StringReader
import net.minecraft.commands.arguments.item.ItemParser
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.world.item.ItemStack

/** All sorts of items, in the same format as in commands. */
object ItemExamples {
  private val printout = (1..21).joinToString(",") { "{text:\"${"Hello".repeat(5)}\",foreground:\"${"f".repeat(25)}\"}" }

  val ALL = mapOf(
    "pickaxe_wood" to "wooden_pickaxe",
    "pickaxe_stone" to "stone_pickaxe",
    "pickaxe_copper" to "copper_pickaxe",
    "pickaxe_iron" to "iron_pickaxe",
    "pickaxe_gold" to "golden_pickaxe",
    "pickaxe_diamond" to "diamond_pickaxe",
    "pickaxe_netherite" to "netherite_pickaxe",
    "chainmail" to "chainmail_leggings",
    "elytra" to "elytra",
    "shield" to "shield",
    "dyed" to "leather_helmet[dyed_color=255]",
    "written_book" to "written_book[written_book_content={title:\"Title\",author:\"Someone\",generation:1,pages:[\"First page\",\"Second\"]}]",
    "writable_book" to "writable_book[writable_book_content={pages:[\"a\",\"b\"]}]",
    "empty_book" to "writable_book",
    "splash_healing" to "splash_potion[potion_contents={potion:\"healing\"}]",
    "lingering" to "lingering_potion[potion_contents={potion:\"poison\"}]",
    "custom_potion" to "potion[potion_contents={custom_effects:[{id:\"speed\",amplifier:2,duration:400}]}]",
    "water" to "potion[potion_contents={potion:\"water\"}]",
    "golden_apple" to "golden_apple",
    "stone" to "stone",
    "banner" to "white_banner[banner_patterns=[{pattern:\"creeper\",color:\"lime\"},{pattern:\"gradient\",color:\"red\"}]]",
    "plain_banner" to "red_banner",
    "disc" to "music_disc_cat",
    "disk" to "computercraft:disk[custom_name=\"Backup\",computercraft:disk_id=3]",
    "computer" to "computercraft:computer_advanced[custom_name=\"Server\",computercraft:computer_id=12]",
    "turtle" to "computercraft:turtle_normal[computercraft:fuel=123,dyed_color=65280," +
      "computercraft:left_turtle_upgrade={id:\"minecraft:diamond_pickaxe\"}," +
      "computercraft:right_turtle_upgrade={id:\"plethora:scanner\"}]",
    "pocket" to "computercraft:pocket_computer_normal[computercraft:back_pocket_upgrade={id:\"plethora:sensor\"}]",
    "printout" to "computercraft:printed_page[computercraft:printout={title:\"Report\",lines:[$printout]}]",
    "bound" to "plethora:module_introspection[plethora:bound_player=" +
      "{id:[I;110787060,1156138790,-1514210135,238594805],name:\"Notch\"}]",
    "unbound" to "plethora:module_introspection",
    "arrow" to "tipped_arrow[potion_contents={potion:\"poison\"}]",
    "enchanted_sword" to "diamond_sword[enchantments={sharpness:3},damage=10,custom_name=\"Slicer\"]",
    "blue_shield" to "shield[base_color=\"blue\"]",
    "compass" to "compass[lodestone_tracker={}]",
    "named" to "golden_sword[custom_name=\"Excalibur\"]",
  )

  fun parse(helper: GameTestHelper, item: String): ItemStack {
    val result = ItemParser(helper.level.registryAccess()).parse(StringReader(item))
    return ItemStack(result.item(), 1, result.components())
  }
}
