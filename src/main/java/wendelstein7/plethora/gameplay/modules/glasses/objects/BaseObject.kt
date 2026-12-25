package wendelstein7.plethora.gameplay.modules.glasses.objects

import dan200.computercraft.api.lua.LuaException
import wendelstein7.plethora.api.reference.ConstantReference
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasServer
import wendelstein7.plethora.util.Dirtyable
import net.minecraft.network.FriendlyByteBuf
import java.util.concurrent.atomic.AtomicBoolean

abstract class BaseObject(
  val id: Int,
  val parent: Int,
  val type: Byte
) : Dirtyable {
  /** Objects are changed on the computer thread, while the server thread sends these changes to the client. */
  private val dirty = AtomicBoolean(true)

  /** How many objects this counts as for the limit of a canvas. Use [CanvasServer.resize] before changing it. */
  open val weight get() = 1

  /** The [weight] which the canvas currently counts for this object. */
  internal var countedWeight = 0

  override fun pollDirty() = dirty.getAndSet(false)

  override fun setDirty() = dirty.set(true)

  /**
   * Read the initial data for this object.
   *
   * @param buf The buffer to read from.
   */
  abstract fun readInitial(buf: FriendlyByteBuf)

  /**
   * Write the initial buffer for this object.
   *
   * @param buf The buffer to write to.
   */
  abstract fun writeInitial(buf: FriendlyByteBuf)


  class BaseObjectReference<T : BaseObject>(
    private val canvas: CanvasServer,
    obj: BaseObject
  ) : ConstantReference<T> {
    private val id: Int
    init {
      id = obj.id
    }

    override fun get(): T =
      canvas.getObject(id) ?: throw LuaException("This object has been removed")
    override fun safeGet(): T = get()
  }

  fun interface Factory {
    fun create(id: Int, parent: Int): BaseObject
  }

  companion object {
    /** Get the [weight] of an object with a number of characters or points. */
    fun weightOf(length: Int) = 1 + length / 16

    @JvmField
    val SORTING_ORDER: java.util.Comparator<BaseObject> =
      Comparator.comparingInt { a: BaseObject -> a.id }
  }
}
