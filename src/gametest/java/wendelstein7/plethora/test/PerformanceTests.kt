package wendelstein7.plethora.test

import dan200.computercraft.api.lua.ILuaContext
import dan200.computercraft.api.peripheral.IComputerAccess
import dan200.computercraft.api.peripheral.PeripheralLookup
import dan200.computercraft.api.peripheral.WorkMonitor
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import wendelstein7.plethora.api.method.FutureMethodResult
import wendelstein7.plethora.core.executor.ComputerAccessExecutor
import wendelstein7.plethora.core.executor.TaskRunner
import wendelstein7.plethora.gameplay.modules.laser.LaserEntity
import wendelstein7.plethora.gameplay.redstone.RedstoneIntegratorBlockEntity
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import java.lang.reflect.Proxy
import java.util.concurrent.TimeUnit

/** Things which could slow down or stop a whole server. */
class PerformanceTests {
  private class Monitor : WorkMonitor {
    var allowed = false
    override fun canWork() = allowed
    override fun shouldWork() = allowed
    override fun trackWork(time: Long, unit: TimeUnit) {}
  }

  /** ComputerCraft limits how much time computers can use. Waiting for longer should not be a way around this. */
  @GameTest
  fun timeLimit(helper: GameTestHelper) = with(helper) {
    val monitor = Monitor()
    val access = proxy<IComputerAccess> { if (it == "getMainThreadMonitor") monitor else if (it == "getAttachmentName") "test" else null }
    val runner = TaskRunner()
    val executor = ComputerAccessExecutor(access, runner).apply { attach() }

    var calls = 0
    fun submit(result: (() -> FutureMethodResult) -> FutureMethodResult) =
      executor.execute(result { calls++; FutureMethodResult.empty() }, proxy<ILuaContext> { null })
    submit { FutureMethodResult.nextTick(it) }
    submit { FutureMethodResult.delayed(3, it) }

    repeat(20) { runner.update() }
    checkEquals(0, calls, "Calls while the computer has no time left")
    monitor.allowed = true
    runner.update()
    checkEquals(2, calls, "Calls once it has time again")
    repeat(5) { runner.update() }
    checkEquals(2, calls, "Calls after that")
    succeed()
  }

  /**
   * Lots of busy computers should all get their turn. This runs on its own, as all computers share the same time and so
   * other programs would become slow.
   */
  @GameTest(maxTicks = 400, environment = "plethora-test:busy_server")
  fun fairness(helper: GameTestHelper) = with(helper) {
    val scripts = (0..6 step 2).flatMap { z -> listOf(0, 5).map { x -> BlockPos(x, 1, z) } }.map { pos ->
      placeManipulator(pos, ModBlocks.MANIPULATOR_MARK_1, ModItems.SCANNER_MODULE)
      placeComputer(pos.east(), """
        local p, n = peripheral.find("manipulator"), 0
        local workers = {}
        for i = 1, 20 do workers[i] = function() while true do p.scan() n = n + 1 test.put("scans", n) end end end
        parallel.waitForAny(table.unpack(workers))
      """)
    }

    runAtTickTime(200) {
      val scans = scripts.map { (it.values["scans"] as Number?)?.toInt() ?: 0 }
      check(scans.min() > 0 && scans.min() * 5 > scans.max(), "Not every computer got enough time: $scans")
      succeed()
    }
  }

  /** Turtles only notice that there is another block in front of them if its peripheral is different. */
  @GameTest
  fun blocksAreDifferent(helper: GameTestHelper) = with(helper) {
    for ((i, block) in listOf<Block>(Blocks.DAYLIGHT_DETECTOR, Blocks.NOTE_BLOCK).withIndex()) {
      val a = BlockPos(1 + i, 1, 1); val b = BlockPos(1 + i, 1, 3)
      setBlock(a, block); setBlock(b, block)
      fun peripheral(pos: BlockPos) = PeripheralLookup.get().find(level, absolutePos(pos), Direction.UP)!!
      check(peripheral(a).equals(peripheral(a)), "$block should stay the same")
      check(!peripheral(a).equals(peripheral(b)), "Two of $block should be different")
    }
    succeed()
  }

  @GameTest(maxTicks = 300)
  fun turningTurtle(helper: GameTestHelper) = with(helper) {
    val turtle = BlockPos(3, 1, 3)
    setBlock(turtle.south(), Blocks.DAYLIGHT_DETECTOR)
    setBlock(turtle.east(), Blocks.DAYLIGHT_DETECTOR)
    setBlock(turtle.east(2), Blocks.GLOWSTONE)
    succeedAfter(placeTurtle(turtle, """
      sleep(1)
      local before = peripheral.call("front", "getBlockLight")
      turtle.turnLeft()
      sleep(0.5)
      expect(peripheral.call("front", "getBlockLight"), 14, "Light next to glowstone")
      expect(before < 14, true, "Light further away is lower")
    """))
  }

  /** A lifetime of 0 is allowed, and used to crash the server. */
  @GameTest
  fun laserLifetime(helper: GameTestHelper) = with(helper) {
    checkEquals(listOf(0L, 200L, 400L), (0L..400L).filter { LaserEntity.isCleanupTick(it, 100) }, "Cleanups by default")
    check((0L..5L).all { LaserEntity.isCleanupTick(it, 0) }, "Lasers without a lifetime are always cleaned up")
    LaserEntity.isCleanupTick(5, Int.MAX_VALUE)
    succeed()
  }

  /** Integrators at the edge of the loaded area should wait for their neighbours, rather than loading them. */
  @GameTest(maxTicks = 600)
  fun integratorAtEdge(helper: GameTestHelper) = with(helper) {
    val chunk = 3000
    val pos = BlockPos(chunk * 16 + 15, 100, chunk * 16 + 8)
    fun isLoaded(x: Int) = level.chunkSource.getChunkNow(x, chunk) != null
    // Chunks up to 2 chunks away from a forced one are loaded as well
    level.setChunkForced(chunk - 2, chunk, true)

    var placed: Long? = null
    onEachTick {
      when {
        placed == null -> if (isLoaded(chunk)) {
          check(!isLoaded(chunk + 1), "The next chunk is already loaded")
          // Don't update the neighbours, as this would load the chunk as well
          level.setBlock(pos, ModBlocks.REDSTONE_INTEGRATOR.defaultBlockState(), Block.UPDATE_CLIENTS or Block.UPDATE_KNOWN_SHAPE)
          placed = tick
        }

        tick <= placed!! + 10 -> {
          val integrator = level.getBlockEntity(pos) as RedstoneIntegratorBlockEntity
          integrator.enqueueOutputTick()
          check(!integrator.updateOnce(), "The integrator should wait")
          integrator.updateInput()
          check(!isLoaded(chunk + 1), "The integrator loaded another chunk")
          if (tick == placed!! + 10) level.setChunkForced(chunk, chunk, true)
        }

        isLoaded(chunk + 1) -> {
          check((level.getBlockEntity(pos) as RedstoneIntegratorBlockEntity).updateOnce(), "The integrator should be done")
          level.setChunkForced(chunk, chunk, false)
          level.setChunkForced(chunk - 2, chunk, false)
          succeed()
        }
      }
    }
  }

  /** Implement an interface, using the result of [call] for a method with this name. */
  private inline fun <reified T> proxy(crossinline call: (String) -> Any?): T =
    Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, _ -> call(method.name) } as T
}
