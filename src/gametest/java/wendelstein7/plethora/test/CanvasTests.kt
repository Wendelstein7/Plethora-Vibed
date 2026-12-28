package wendelstein7.plethora.test

import dan200.computercraft.api.lua.LuaException
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.MinecraftServer
import net.minecraft.world.item.ItemStack
import wendelstein7.plethora.api.IWorldLocation
import wendelstein7.plethora.api.module.BasicModuleContainer
import wendelstein7.plethora.api.module.IModuleAccess
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasServer
import wendelstein7.plethora.gameplay.modules.glasses.networking.CanvasAddPacket
import wendelstein7.plethora.gameplay.modules.glasses.networking.CanvasUpdatePacket
import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.object2d.*
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import wendelstein7.plethora.util.Vec2d
import io.netty.buffer.Unpooled
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import wendelstein7.plethora.gameplay.modules.glasses.objects.object3d.ObjectRoot3d
import net.minecraft.world.phys.Vec3

/** Checks how canvases are kept and sent, and what happens if there is too much on them. */
class CanvasTests {
  private object Access : IModuleAccess {
    override fun getOwner(): Any = this
    override fun getLocation(): IWorldLocation = throw UnsupportedOperationException()
    override fun getContainer() = BasicModuleContainer.EMPTY
    override fun getData() = CompoundTag()
    override fun getServer(): MinecraftServer = throw UnsupportedOperationException()
    override fun markDataDirty() {}
    override fun queueEvent(event: String, vararg args: Any?) {}
  }

  /** What the player's game knows about a canvas. */
  private class Client {
    val objects = LinkedHashMap<Int, BaseObject>()

    fun receive(packets: List<CustomPacketPayload>) = packets.forEach { packet ->
      when (packet) {
        is CanvasAddPacket -> { objects.clear(); packet.readObjects().forEach(::add) }
        is CanvasUpdatePacket -> { packet.readChanged().forEach(::add); packet.removed.forEach(objects::remove) }
      }
    }

    private fun add(obj: BaseObject) {
      if (obj.parent > 1 && obj.parent !in objects) throw AssertionError("${obj.id} arrived before its parent")
      objects[obj.id] = obj
    }
  }

  private fun GameTestHelper.withCanvas(block: (CanvasServer) -> Unit) {
    val player = makeMockServerPlayerInLevel()
    try { block(CanvasServer(Access, player)) } finally { level.server.playerList.remove(player) }
    succeed()
  }

  private fun CanvasServer.polygon(points: Int, parent: Int = 0) = Polygon2d(newObjectId(), parent).also { polygon ->
    repeat(points) { polygon.addPoint(it, Vec2d(it.toDouble(), 1.0)) }
    add(polygon)
  }

  private fun size(packet: CustomPacketPayload): Int {
    val buf = FriendlyByteBuf(Unpooled.buffer())
    when (packet) {
      is CanvasAddPacket -> CanvasAddPacket.STREAM_CODEC.encode(buf, packet)
      is CanvasUpdatePacket -> CanvasUpdatePacket.STREAM_CODEC.encode(buf, packet)
    }
    return buf.readableBytes().also { buf.release() }
  }

  /** Players get disconnected if a single packet is too large. */
  @GameTest
  fun largeUpdates(helper: GameTestHelper) = with(helper) {
    withCanvas { canvas ->
      val group = ObjectGroup2d(canvas.newObjectId(), 0).also(canvas::add)
      val polygons = List(600) { canvas.polygon(255, group.id) }

      val client = Client()
      for ((name, packets) in listOf("update" to canvas.makeUpdatePackets(), "add" to canvas.makeAddPackets())) {
        val sizes = packets.map(::size)
        check(sizes.sum() > 1_000_000 && sizes.max() < 300_000, "$name packets have the wrong size: $sizes")
        client.objects.clear()
        client.receive(packets)
        checkEquals(601, client.objects.size, "objects after the $name packets")
      }
      checkEquals(0, canvas.makeUpdatePackets().size, "packets without changes")

      polygons[3].setVertex(5, Vec2d(50.0, 60.0))
      canvas.remove(polygons[4])
      val packets = canvas.makeUpdatePackets()
      checkEquals(1, packets.size, "packets for a small change")
      client.receive(packets)
      checkEquals(Vec2d(50.0, 60.0), (client.objects[polygons[3].id] as Polygon2d).getPoint(5), "changed point")
      checkEquals(false, polygons[4].id in client.objects, "whether a removed polygon is still there")

      canvas.remove(group)
      client.receive(canvas.makeUpdatePackets())
      checkEquals(0, client.objects.size, "objects after removing the group")
    }
  }

  /** Programs change things at any moment, also while an update is made. */
  @GameTest
  fun changesWhileSending(helper: GameTestHelper) = with(helper) {
    withCanvas { canvas ->
      val polygon = canvas.polygon(200)
      val client = Client()
      val dots = ConcurrentLinkedQueue<Dot2d>()
      val stop = AtomicBoolean()
      val program = thread {
        var i = 0f
        while (!stop.get()) {
          repeat(50) { polygon.addPoint(0, Vec2d(1.0, 1.0)); polygon.removePoint(0) }
          if (dots.size < 5000) dots += Dot2d(canvas.newObjectId(), 0).also(canvas::add)
          dots.last().scale = ++i
        }
      }

      val end = System.nanoTime() + 1_500_000_000
      while (System.nanoTime() < end) client.receive(canvas.makeUpdatePackets())
      stop.set(true)
      program.join()
      client.receive(canvas.makeUpdatePackets())

      checkEquals(0, dots.count { it.id !in client.objects }, "dots which never arrived (of ${dots.size})")
      checkEquals(0, dots.count { (client.objects[it.id] as Dot2d).scale != it.scale }, "dots with an old size")
      checkEquals(200, (client.objects[polygon.id] as Polygon2d).vertices, "points of the polygon")
    }
  }

  /** Nothing should stay behind after removing objects, no matter how deep they are. */
  @GameTest
  fun removing(helper: GameTestHelper) = with(helper) {
    withCanvas { canvas ->
      fun children(): Int {
        val field = CanvasServer::class.java.getDeclaredField("childrenOf").apply { isAccessible = true }
        return (field.get(canvas) as Map<*, *>).values.sumOf { (it as Collection<*>).size }
      }

      repeat(1000) { canvas.remove(canvas.polygon(3)) }
      checkEquals(0, children(), "children after removing polygons")

      for (clear in listOf(true, false)) {
        // This reaches the limit, so it also checks that the space was freed
        val groups = mutableListOf<ObjectGroup2d>()
        repeat(10_000) {
          groups += ObjectGroup2d(canvas.newObjectId(), groups.lastOrNull()?.id ?: 0).also(canvas::add)
        }
        if (clear) canvas.clear(canvas.canvas2d) else canvas.remove(groups.first())
        checkEquals(0, children(), "children after removing nested groups")
      }
    }
  }

  @GameTest
  fun limit(helper: GameTestHelper) = with(helper) {
    withCanvas { canvas ->
      repeat(10_000) { canvas.add(Dot2d(canvas.newObjectId(), 0)) }
      try {
        canvas.add(Dot2d(canvas.newObjectId(), 0))
      } catch (e: LuaException) {
        checkEquals("Too many objects on the canvas (the limit is 10000)", e.message, "error")
        return@withCanvas
      }
      check(false, "Could add more objects than the limit")
    }
  }

  /** The limit, as programs see it. */
  @GameTest(maxTicks = 400)
  fun limitInPrograms(helper: GameTestHelper) = with(helper) {
    succeedAfter(wear("""
      local modules = peripheral.wrap("back")
      local canvas, canvas3d = modules.canvas(), modules.canvas3d()
      local long = ("x"):rep(512)

      --- Do something until it fails, and return how often it worked.
      local function count(f)
        for i = 0, 20000 do
          local ok, err = pcall(f)
          if not ok then
            expect(err:match("Too many.*"), "Too many objects on the canvas (the limit is 10000)", "Error")
            return i
          end
        end
        error("There is no limit")
      end

      expect(count(function() canvas.addRectangle(1, 1, 1, 1) end), 10000, "Rectangles")
      canvas.clear()
      expect(count(function() canvas.addText({ 1, 1 }, long) end), 303, "Long texts")
      canvas.clear()

      -- 3D objects count as well
      local origin = canvas3d.create()
      expect(count(function() origin.addFrame({ 0, 0, 0 }) end), 199, "Frames")
      local dot = canvas.addDot({ 1, 1 })
      expect(count(function() canvas.addDot({ 1, 1 }) end), 48, "Dots after that")
      origin.remove()

      -- Changing something can't get around the limit
      local texts = {}
      for i = 1, 1000 do texts[i] = canvas.addText({ 1, 1 }, "") end
      local i = 0
      expect(count(function() i = i + 1 texts[i].setText(long) end), 279, "Longer texts")
      texts[1].setText("short")
      texts[i].setText(long)
      expect(texts[i].getText(), long, "Text")

      canvas.clear()
      local polygon = canvas.addPolygon({ 0, 0 }, { 0, 1 }, { 1, 1 })
      for i = 1, 100 do polygon.insertPoint(i, i) end
      local others = count(function() canvas.addDot({ 1, 1 }) end)
      expect(others, 10000 - 7, "Dots next to a polygon of 103 points")
      for i = 1, 100 do polygon.removePoint(1) end
      expect(count(function() canvas.addDot({ 1, 1 }) end), 6, "Dots after removing points")
    """, 5 to ItemStack(ModItems.GLASSES_MODULE)))
  }

  /** Origins may be millions of blocks away, but have to arrive where they are. */
  @GameTest
  fun preciseOrigin(helper: GameTestHelper) = with(helper) {
    val origin = ObjectRoot3d(2, 1)
    val pos = Vec3(29_999_900.3, 64.7, -12_345_678.9)
    origin.recenter(level, pos)
    val buf = FriendlyByteBuf(Unpooled.buffer())
    origin.writeInitial(buf)
    val received = ObjectRoot3d(2, 1)
    received.readInitial(buf)
    checkEquals(pos, received.origin, "Origin")
    checkEquals(0, buf.readableBytes(), "Remaining bytes")
    buf.release()
    succeed()
  }
}
