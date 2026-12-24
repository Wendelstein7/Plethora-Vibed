package wendelstein7.plethora.integration.vanilla.method

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.lua.LuaException
import dan200.computercraft.api.lua.LuaValues
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.NoteBlock
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import wendelstein7.plethora.api.IWorldLocation
import wendelstein7.plethora.api.method.ArgumentExt.assertDoubleBetween
import wendelstein7.plethora.api.method.ArgumentExt.assertIntBetween
import wendelstein7.plethora.api.method.ContextKeys
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.api.method.IUnbakedContext
import wendelstein7.plethora.api.module.IModuleContainer
import wendelstein7.plethora.api.module.SubtargetedModuleMethod
import wendelstein7.plethora.integration.vanilla.VanillaModules.NOTE_BLOCK

object NoteBlockMethods {
  /** Everything apart from custom heads, as those need a head to know which sound to play. */
  private val instruments = NoteBlockInstrument.entries.filter { !it.hasCustomSound() }

  val PLAY_NOTE = SubtargetedModuleMethod.of(
    "playNote", NOTE_BLOCK, SoundQueue::class.java,
    "function(instrument:string|integer, pitch:integer[, volume:number]) -- Play a note, like a note block does.",
    ::playNote, false
  )
  private fun playNote(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val instrument = getInstrument(args)
    val pitch = args.assertIntBetween(1, 0, 24, "Pitch out of bounds (%s)")
    val volume = getVolume(args, 3.0)

    return play(unbaked, instrument.soundEvent.value(), volume, NoteBlock.getPitchFromNote(pitch)) { world, location ->
      // Particles would be hidden inside the block itself
      val offset = if (world.getBlockState(location.pos).`is`(Blocks.NOTE_BLOCK)) 0.7 else 0.0
      val pos = location.loc
      world.sendParticles(ParticleTypes.NOTE, pos.x, pos.y + offset, pos.z, 0, pitch / 24.0, 0.0, 0.0, 1.0)
    }
  }

  val PLAY_SOUND = SubtargetedModuleMethod.of(
    "playSound", NOTE_BLOCK, SoundQueue::class.java,
    "function(sound:string[, pitch:number[, volume:number]]) -- Play any sound of the game.",
    ::playSound, false
  )
  private fun playSound(unbaked: IUnbakedContext<IModuleContainer>, args: IArguments): FutureMethodResult {
    val name = args.getString(0)
    val pitch = assertDoubleBetween(args.optFiniteDouble(1, 1.0), 0.0, 2.0, "Pitch out of bounds (%s)")
    val volume = getVolume(args, 1.0)

    val sound = Identifier.tryParse(name)?.let { BuiltInRegistries.SOUND_EVENT.getOptional(it).orElse(null) }
      ?: throw LuaException("No such sound '$name'")
    return play(unbaked, sound, volume, pitch.toFloat())
  }

  private fun getInstrument(args: IArguments): NoteBlockInstrument = when (val value = args.get(0)) {
    is Number -> instruments[assertIntBetween(args.getInt(0), 0, instruments.size - 1, "Instrument out of bounds (%s)")]
    is String -> instruments.firstOrNull { it.serializedName == value } ?: throw LuaException("Unknown instrument '$value'")
    else -> throw LuaValues.badArgumentOf(args, 0, "string or number")
  }

  private fun getVolume(args: IArguments, default: Double) =
    assertDoubleBetween(args.optFiniteDouble(2, default), 0.1, 5.0, "Volume out of bounds (%s)").toFloat()

  private fun play(
    unbaked: IUnbakedContext<IModuleContainer>, sound: SoundEvent, volume: Float, pitch: Float,
    also: (ServerLevel, IWorldLocation) -> Unit = { _, _ -> }
  ): FutureMethodResult {
    val sounds = unbaked.safeBake().getContext(NOTE_BLOCK.toString(), SoundQueue::class.java)
    return sounds.add(unbaked.executor) {
      // This may be a tick later, so find out where we are now
      val location = unbaked.bake().getContext(ContextKeys.ORIGIN, IWorldLocation::class.java)
      val world = location.world as ServerLevel
      val pos = location.loc
      world.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.RECORDS, volume, pitch)
      also(world, location)
    }
  }
}
