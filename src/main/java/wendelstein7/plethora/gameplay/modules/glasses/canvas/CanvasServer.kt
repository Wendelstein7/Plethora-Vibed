package wendelstein7.plethora.gameplay.modules.glasses.canvas

import dan200.computercraft.api.lua.LuaException
import wendelstein7.plethora.Plethora.config
import wendelstein7.plethora.api.method.IAttachable
import wendelstein7.plethora.api.module.IModuleAccess
import wendelstein7.plethora.api.reference.ConstantReference
import wendelstein7.plethora.api.reference.IReference
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasHandler.ID_2D
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasHandler.ID_3D
import wendelstein7.plethora.gameplay.modules.glasses.networking.CanvasAddPacket
import wendelstein7.plethora.gameplay.modules.glasses.networking.CanvasRemovePacket
import wendelstein7.plethora.gameplay.modules.glasses.networking.CanvasUpdatePacket
import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject.BaseObjectReference
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectGroup
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectRegistry
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectGroup.Frame2d
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectGroup.Origin3d
import it.unimi.dsi.fastutil.ints.Int2ObjectMap
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import it.unimi.dsi.fastutil.ints.IntArrayList
import it.unimi.dsi.fastutil.ints.IntOpenHashSet
import it.unimi.dsi.fastutil.ints.IntSet
import net.minecraft.server.level.ServerPlayer
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.max

class CanvasServer(
  access: IModuleAccess,
  player: ServerPlayer
) : ConstantReference<CanvasServer>, IAttachable {
  private val canvasId: Int = CanvasHandler.nextId()
  private val access: IModuleAccess
  val player: ServerPlayer

  private val objects: Int2ObjectMap<BaseObject> = Int2ObjectOpenHashMap()
  private val childrenOf: Int2ObjectMap<IntSet> = Int2ObjectOpenHashMap()

  private val removed: IntSet = IntOpenHashSet()

  @Volatile
  private var attached = false

  /** The weight of all objects together, see [resize]. */
  private var totalWeight = 0

  private val lastId = AtomicInteger(ID_3D)

  val canvas2d = object: Frame2d { override val id = ID_2D }
  val canvas3d = object: Origin3d { override val id = ID_3D }

  init {
    this.access = access
    this.player = player
    childrenOf.put(ID_2D, IntOpenHashSet())
    childrenOf.put(ID_3D, IntOpenHashSet())
  }

  override fun attach() {
    attached = true
    CanvasHandler.addServer(this)
    access.server.execute(::updateData)
  }

  override fun detach() {
    attached = false
    CanvasHandler.removeServer(this)
    access.server.execute(::updateData)
  }

  /**
   * Tell the client which canvas belongs to the module.
   *
   * Computers attach their peripherals from their own thread when they start. The data is saved on the main thread, so it
   * must only be changed there as well. The module may have been replaced (or attached again) in the meantime, so this goes
   * by the current state, and leaves the ID of other canvases alone.
   */
  private fun updateData() {
    val data = access.data
    val current = data.getInt("id").orElse(null)
    if (attached) {
      if (current == canvasId) return
      data.putInt("id", canvasId)
    } else {
      if (current != canvasId) return
      data.remove("id")
    }
    access.markDataDirty()
  }

  fun newObjectId() = lastId.incrementAndGet()

  /** Get packets which tell a client about this canvas and everything on it. */
  @Synchronized
  fun makeAddPackets(): List<CustomPacketPayload> {
    // The client doesn't know anything yet, so there's nothing to update.
    objects.values.forEach { it.pollDirty() }
    removed.clear()

    // A small first packet to create the canvas, and then as many others as needed.
    val parts = ObjectRegistry.serialise(objects.values)
    return listOf(CanvasAddPacket(canvasId, parts.firstOrNull() ?: NO_OBJECTS)) +
      parts.drop(1).map { CanvasUpdatePacket(canvasId, it, IntArray(0)) }
  }

  fun makeRemovePacket() = CanvasRemovePacket(canvasId)

  /** Get packets with everything which has changed since the last time. Normally there's at most one. */
  @Synchronized
  fun makeUpdatePackets(): List<CanvasUpdatePacket> {
    val changed = ObjectRegistry.serialise(objects.values.filter { it.pollDirty() })
    val removed = this.removed.chunked(MAX_REMOVED)
    this.removed.clear()

    return List(max(changed.size, removed.size)) { i ->
      CanvasUpdatePacket(canvasId, changed.getOrNull(i) ?: NO_OBJECTS, removed.getOrNull(i)?.toIntArray() ?: IntArray(0))
    }
  }

  @Synchronized
  fun add(obj: BaseObject) {
    val parent = childrenOf[obj.parent] ?: throw LuaException("This object has been removed")
    check(obj.id !in objects) { "An object already exists with that key" }
    resize(obj, obj.weight)

    objects.put(obj.id, obj)
    parent.add(obj.id)
    if (obj is ObjectGroup) childrenOf.put(obj.id, IntOpenHashSet())
  }

  /**
   * Reserve space for an object, before adding it or changing its [weight][BaseObject.weight].
   *
   * @throws LuaException If there is no space left. Objects can always become smaller.
   */
  @Synchronized
  fun resize(obj: BaseObject, weight: Int) {
    val newTotal = totalWeight + weight - obj.countedWeight
    val limit = config.glasses.maxObjects
    if (newTotal > limit && weight > obj.countedWeight) {
      throw LuaException("Too many objects on the canvas (the limit is $limit)")
    }

    totalWeight = newTotal
    obj.countedWeight = weight
  }

  @Synchronized
  fun remove(obj: BaseObject) {
    check(obj.id in objects) { "No such object with this key" }
    childrenOf[obj.parent]?.remove(obj.id)
    removeAll(IntArrayList.of(obj.id))
  }

  @Suppress("UNCHECKED_CAST")
  @Synchronized
  fun <T : BaseObject?> getObject(id: Int): T? = objects[id] as T?

  @Synchronized
  fun clear(obj: ObjectGroup) {
    val children = childrenOf[obj.id] ?: throw IllegalStateException("Object has no children")
    val removing = IntArrayList(children)
    children.clear()
    removeAll(removing)
  }

  /** Remove some objects and everything in them. Groups can be nested very deeply, so this isn't recursive. */
  private fun removeAll(remaining: IntArrayList) {
    while (!remaining.isEmpty) {
      val id = remaining.popInt()
      val obj = objects.remove(id) ?: continue
      totalWeight -= obj.countedWeight
      obj.countedWeight = 0
      removed.add(id)
      childrenOf.remove(id)?.let(remaining::addAll)
    }
  }

  override fun get(): CanvasServer = this
  override fun safeGet(): CanvasServer = this

  /**
   * Get a reference to this object
   *
   * @param baseObject@return The resulting reference.
   */
  fun <T : BaseObject> reference(baseObject: T): IReference<T> = BaseObjectReference(this, baseObject)

  private companion object {
    /** The most removed objects in a single packet. */
    const val MAX_REMOVED = 50_000

    /** An empty list, as written by [ObjectRegistry.serialise]. */
    val NO_OBJECTS = byteArrayOf(0)
  }
}
