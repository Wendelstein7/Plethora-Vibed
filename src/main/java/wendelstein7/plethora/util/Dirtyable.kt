package wendelstein7.plethora.util

interface Dirtyable {
  fun pollDirty(): Boolean
  fun setDirty()
}
