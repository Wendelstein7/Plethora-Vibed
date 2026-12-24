package wendelstein7.plethora.gameplay.modules.glasses.canvas

import wendelstein7.plethora.Plethora
import wendelstein7.plethora.gameplay.modules.glasses.objects.BaseObject
import wendelstein7.plethora.gameplay.modules.glasses.objects.ObjectGroup
import it.unimi.dsi.fastutil.ints.Int2ObjectMap
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import it.unimi.dsi.fastutil.ints.IntAVLTreeSet
import it.unimi.dsi.fastutil.ints.IntSortedSet

/** The client's copy of a canvas. This only holds the objects, see [CanvasClientHandler] for where they are drawn. */
class CanvasClient(val id: Int) {
  private val objects: Int2ObjectMap<BaseObject> = Int2ObjectOpenHashMap()
  private val childrenOf: Int2ObjectMap<IntSortedSet> = Int2ObjectOpenHashMap()

  init {
    childrenOf.put(CanvasHandler.ID_2D, IntAVLTreeSet())
    childrenOf.put(CanvasHandler.ID_3D, IntAVLTreeSet())
  }

  fun updateObject(obj: BaseObject) {
    val parent = childrenOf[obj.parent]
    if (parent == null) {
      Plethora.log.error("Trying to add ${obj.id} to group ${obj.parent} ($obj)")
      return  // Should never happen but...
    }

    if (objects.put(obj.id, obj) == null) {
      // If this is a new instance then set up the children
      parent.add(obj.id)
      if (obj is ObjectGroup) childrenOf.put(obj.id, IntAVLTreeSet())
    }
  }

  fun remove(id: Int) {
    val obj = objects.remove(id)
    childrenOf.remove(id) // We handle the removing of children in the canvas version

    // Remove from the parent set if needed.
    if (obj != null) childrenOf[obj.parent]?.remove(id)
  }

  /** Call [block] with the children of a group, in the order they were created. */
  inline fun forEachChild(id: Int, block: (BaseObject) -> Unit) {
    val iterator = getChildren(id)?.iterator() ?: return
    while (iterator.hasNext()) getObject(iterator.nextInt())?.let(block)
  }

  fun hasChildren(id: Int) = !getChildren(id).isNullOrEmpty()

  fun getObject(id: Int): BaseObject? = objects[id]
  fun getChildren(id: Int): IntSortedSet? = childrenOf[id]
}
