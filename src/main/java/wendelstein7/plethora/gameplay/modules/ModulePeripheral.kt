package wendelstein7.plethora.gameplay.modules

import dan200.computercraft.api.peripheral.IPeripheral
import wendelstein7.plethora.api.method.IAttachable
import wendelstein7.plethora.core.AttachableWrapperPeripheral
import wendelstein7.plethora.core.RegisteredMethod
import wendelstein7.plethora.core.UnbakedContext
import wendelstein7.plethora.core.executor.TaskRunner
import wendelstein7.plethora.util.Tuple

class ModulePeripheral(
  name: String,
  owner: Any?,
  methods: Tuple<List<RegisteredMethod<*>>, List<UnbakedContext<*>>>,
  runner: TaskRunner,
  attachments: Collection<IAttachable>,
  private val stackHash: Int
) : AttachableWrapperPeripheral(name, owner, methods, runner, attachments) {
  // This is what CC uses to check whether a peripheral has changed, rather than equals(Any?).
  override fun equals(other: IPeripheral?) =
    super.equals(other) && other is ModulePeripheral && stackHash == other.stackHash
}
