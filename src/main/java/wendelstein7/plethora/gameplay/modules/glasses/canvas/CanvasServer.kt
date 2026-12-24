package wendelstein7.plethora.gameplay.modules.glasses.canvas

import wendelstein7.plethora.Plethora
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
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectGroup.Frame2d
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectGroup.Origin3d
import it.unimi.dsi.fastutil.ints.Int2ObjectMap
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import it.unimi.dsi.fastutil.ints.IntOpenHashSet
import it.unimi.dsi.fastutil.ints.IntSet
import net.minecraft.server.level.ServerPlayer
import java.util.concurrent.atomic.AtomicInteger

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
    access.data.putInt("id", canvasId)
    access.markDataDirty()
    CanvasHandler.addServer(this)
  }

  override fun detach() {
    CanvasHandler.removeServer(this)
    access.data.remove("id")
    access.markDataDirty()
  }

  fun newObjectId() = lastId.incrementAndGet()

  @Synchronized
  fun makeAddPacket(): CanvasAddPacket? = try {
    CanvasAddPacket(canvasId, objects.values)
  } catch (e: Exception) {
    Plethora.log.error("Error while making add packet. Object list was abandoned", e)
    null
  }

  @Synchronized
  fun makeRemovePacket(): CanvasRemovePacket? = try {
    CanvasRemovePacket(canvasId)
  } catch (e: Exception) {
    Plethora.log.error("Error while making remove packet. Object list was abandoned", e)
    null
  }

  @Synchronized
  fun makeUpdatePacket(): CanvasUpdatePacket? {
    try {
      var changed: MutableList<BaseObject>? = null
      for (obj in objects.values) {
        try {
          if (obj!!.pollDirty()) {
            if (changed == null) changed = mutableListOf()
            changed.add(obj)
          }
        } catch (e: Exception) {
          Plethora.log.error("Error while polling object for changes. Object was skipped", e)
        }
      }

      if (changed == null && removed.isEmpty()) return null
      if (changed == null) changed = mutableListOf()

      val packet = CanvasUpdatePacket(canvasId, changed, removed.toIntArray())
      removed.clear()
      return packet
    } catch (e: Exception) {
      Plethora.log.error("Error while making update packet. Changelist was abandoned", e)
      return null
    }
  }

  @Synchronized
  fun add(obj: BaseObject) {
    val parent = childrenOf[obj.parent] ?: throw IllegalArgumentException("No such parent")
    check(objects.put(obj.id, obj) == null) { "An object already exists with that key" }
    parent.add(obj.id)
    if (obj is ObjectGroup) childrenOf.put(obj.id, IntOpenHashSet())
  }

  @Synchronized
  fun remove(obj: BaseObject) {
    check(removeImpl(obj.id)) { "No such object with this key" }
  }

  @Suppress("UNCHECKED_CAST")
  @Synchronized
  fun <T : BaseObject?> getObject(id: Int): T? = objects[id] as T?

  @Synchronized
  fun clear(obj: ObjectGroup) {
    val children = childrenOf[obj.id] ?: throw IllegalStateException("Object has no children")
    clearImpl(children)
  }

  private fun removeImpl(id: Int): Boolean {
    if (objects.remove(id) == null) return false

    val children = childrenOf.remove(id)
    children?.let { clearImpl(it) }

    removed.add(id)
    return true
  }

  private fun clearImpl(objects: IntSet) {
    val iterator = objects.iterator()
    while (iterator.hasNext()) {
      val childId = iterator.nextInt()
      removeImpl(childId)
      iterator.remove()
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
}
