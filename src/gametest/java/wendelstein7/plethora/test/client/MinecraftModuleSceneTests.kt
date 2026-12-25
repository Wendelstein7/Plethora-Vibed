package wendelstein7.plethora.test.client

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.minecraft.client.sounds.SoundEventListener
import net.minecraft.world.item.Items
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.abs

/** Uses the clock, daylight sensor and note block while the time and weather change, and listens to what is played. */
class MinecraftModuleSceneTests : FabricClientGameTest {
  override fun runTest(context: ClientGameTestContext) = Run(context).run()

  private class Run(context: ClientGameTestContext) : Scenes(context) {
    override fun scenes() {
      val modules = arrayOf(Items.CLOCK, Items.DAYLIGHT_DETECTOR, Items.NOTE_BLOCK, ModItems.SCANNER_MODULE)
      scene("clock", *modules, block = ::clock)
      scene("light", *modules, block = ::light)
      scene("weather", *modules, block = ::weather)
      scene("sounds", *modules, block = ::sounds)
      scene("models", *modules, block = ::models)
      scene("other dimensions", *modules, block = ::dimensions)
    }

    private fun ask(method: String) = lua("return peripheral.wrap('back').$method")
    private fun number(method: String) = (ask(method) as Number).toDouble()

    private fun checkNear(expected: Double, actual: Double, what: String, tolerance: Double = 2.0) =
      check(abs(expected - actual) <= tolerance) { "$what: expected $expected, got $actual" }

    private fun clock() {
      for ((time, angle) in listOf(6000 to 0.0, 18000 to 180.0, 30000 to 0.0, 78000 to 0.0, 198000 to 0.0)) {
        command("time set $time")
        context.waitTicks(3)
        checkEquals((time % 24000).toDouble(), number("getTime()"), "getTime at $time")
        checkEquals((time / 24000).toDouble(), number("getDay()"), "getDay at $time")
        checkEquals((time / 24000 % 8).toDouble(), number("getMoonPhase()"), "getMoonPhase at $time")
        val actual = number("getCelestialAngle()")
        checkNear(0.0, minOf(abs(actual - angle), 360 - abs(actual - angle)), "getCelestialAngle at $time ($actual)")
      }
      // The sun sets in the west, which is a quarter further
      command("time set 12000")
      checkNear(80.0, number("getCelestialAngle()"), "getCelestialAngle in the evening", 15.0)
      command("time set 0")
      checkNear(280.0, number("getCelestialAngle()"), "getCelestialAngle in the morning", 15.0)
    }

    private fun light() {
      checkEquals(15.0, number("getSkyLight()"), "getSkyLight at noon")
      checkEquals(0.0, number("getBlockLight()"), "getBlockLight")
      command("time set 18000")
      context.waitTicks(5)
      checkEquals(4.0, number("getSkyLight()"), "getSkyLight at midnight")
      checkEquals(4.0, number("getBlockMeta(0, 2, 0).light.sky"), "light.sky at midnight")

      // Inside a small room
      command("time set noon", "fill -2 -61 -2 2 -56 2 stone hollow")
      context.waitTicks(20)
      checkEquals(0.0, number("getSkyLight()"), "getSkyLight inside")
      command("setblock 1 -59 0 glowstone")
      context.waitTicks(20)
      checkEquals(14.0, number("getBlockLight()"), "getBlockLight next to glowstone")
      checkEquals(14.0, number("getBlockMeta(0, 0, 0).light.block"), "light.block next to glowstone")
      checkEquals(15.0, number("getBlockMeta(0, 5, 0).light.sky"), "light.sky outside")
    }

    private fun weather() {
      checkEquals("clear", ask("getWeather()"), "weather")
      command("weather rain")
      context.waitTicks(110)
      checkEquals("rain", ask("getWeather()"), "weather")
      check(number("getSkyLight()") < 15) { "It should be darker when it rains" }
      command("weather thunder")
      context.waitTicks(110)
      checkEquals("thunder", ask("getWeather()"), "weather")
      command("weather clear")
      context.waitTicks(110)
      checkEquals("clear", ask("getWeather()"), "weather")
    }

    private fun sounds() {
      val heard = ConcurrentLinkedQueue<String>()
      val listener = SoundEventListener { sound, _, _, _ ->
        val id = sound.identifier.toString()
        if ("note_block" in id || "cow" in id) heard += "%s %.2f %.1f".format(java.util.Locale.ROOT, id.substringAfter(':'), sound.pitch, sound.volume)
      }
      onClient { it.soundManager.addListener(listener) }
      try {
        fun play(code: String): List<String> {
          heard.clear()
          lua("local p = peripheral.wrap('back')\n$code")
          context.waitTicks(10)
          return heard.toList()
        }
        checkEquals(listOf("block.note_block.harp 1.00 3.0"), play("p.playNote('harp', 12)"), "note")
        checkEquals(listOf("block.note_block.snare 2.00 0.5"), play("p.playNote(2, 24, 0.5)"), "note with a number")
        checkEquals(listOf("entity.cow.ambient 1.00 1.0"), play("p.playSound('entity.cow.ambient')"), "sound")
        checkEquals(listOf("entity.cow.ambient 0.60 2.0"), play("p.playSound('entity.cow.ambient', 0.6, 2)"), "sound with a pitch")

        // Nothing gets lost, and everything stays in order
        val melody = play("for i = 0, 24 do p.playNote('bell', i) end")
        checkEquals((0..24).map { "block.note_block.bell %.2f 3.0".format(java.util.Locale.ROOT, Math.pow(2.0, (it - 12) / 12.0)) }, melody, "melody")
      } finally {
        onClient { it.soundManager.removeListener(listener) }
      }
    }

    private fun models() {
      val upgrades = listOf("clock", "daylight_detector", "note_block")
      command("gamemode spectator @a")
      upgrades.forEachIndexed { i, upgrade ->
        val x = i * 2 - 2
        command(
          "setblock $x -60 4 computercraft:turtle_advanced[facing=north]{LeftUpgrade:{id:\"plethora:$upgrade\"},RightUpgrade:{id:\"plethora:$upgrade\"}}"
        )
      }
      val items = upgrades.withIndex().joinToString(",") { (i, name) -> "{Slot:${i}b,id:\"minecraft:$name\",count:1}" }
      command("setblock 0 -60 2 plethora:manipulator_mark_2[facing=down]{type:1,Items:[$items]}")
      command("tp @a 0.5 -59.2 -0.6 0 20")
      onClient { it.gui.hud.toggle() }
      screenshot("modules_front", settle = 10)
      command("tp @a 3.6 -59.0 1.2 40 25")
      screenshot("modules_side", settle = 10)
      onClient { it.gui.hud.toggle() }
      command("gamemode creative @a")
    }

    private fun dimensions() {
      command("time set 54321", "execute in minecraft:the_nether run tp @a 0 200 0")
      context.waitTicks(40)
      checkEquals(false, ask("hasSky()"), "hasSky in the Nether")
      checkEquals(54321.0 % 24000, number("getTime()"), "getTime in the Nether")
      checkEquals(2.0, number("getDay()"), "getDay in the Nether")
      val error = tryLua("return peripheral.wrap('back').getSkyLight()").exceptionOrNull()?.message.orEmpty()
      check("The world has no sky" in error) { "Wrong error in the Nether: $error" }
      checkEquals(null, lua("return peripheral.wrap('back').getBlockMeta(0, 0, 0).light.sky"), "light.sky in the Nether")
      ask("getCelestialAngle()")
      ask("getMoonPhase()")

      command("execute in minecraft:the_end run tp @a 0 100 0")
      context.waitTicks(40)
      ask("hasSky()")
      check(number("getTime()") in 0.0..23999.0) { "Wrong time in the End" }
      ask("getCelestialAngle()")
      command("execute in minecraft:overworld run tp @a 0.5 -60 0.5 0 0")
      context.waitTicks(40)
    }
  }
}
