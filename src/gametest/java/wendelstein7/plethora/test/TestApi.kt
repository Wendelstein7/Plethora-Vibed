package wendelstein7.plethora.test

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.lua.IComputerSystem
import dan200.computercraft.api.lua.ILuaAPI
import dan200.computercraft.api.lua.LuaFunction
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/** The state of a single test script. */
class ScriptState {
  @Volatile
  var finished = false

  @Volatile
  var error: String? = null

  private val created = System.nanoTime()

  /** Whether this script is still running. Scripts are given up on after a while, in case they never finish. */
  val running get() = !finished && System.nanoTime() - created < TimeUnit.SECONDS.toNanos(60)

  /** Values set by the script with `test.put`. */
  val values = ConcurrentHashMap<String, Any>()
}

/** A Lua API which reports the result of a script back to the test. */
class TestApi(system: IComputerSystem) : ILuaAPI {
  private val id = system.id

  override fun getNames() = arrayOf("test")

  @LuaFunction
  fun finish(args: IArguments) {
    val state = states[id] ?: return
    state.error = args.optString(0).orElse(null)
    state.finished = true
  }

  @LuaFunction
  fun put(args: IArguments) {
    val value = args.get(1) ?: return
    states[id]?.values?.put(args.getString(0), value)
  }

  companion object {
    val states = ConcurrentHashMap<Int, ScriptState>()
  }
}
