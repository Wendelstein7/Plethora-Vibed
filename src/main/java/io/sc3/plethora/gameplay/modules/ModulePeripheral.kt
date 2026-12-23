package io.sc3.plethora.gameplay.modules

import dan200.computercraft.api.peripheral.IPeripheral
import io.sc3.plethora.api.method.IAttachable
import io.sc3.plethora.core.AttachableWrapperPeripheral
import io.sc3.plethora.core.RegisteredMethod
import io.sc3.plethora.core.UnbakedContext
import io.sc3.plethora.core.executor.TaskRunner
import io.sc3.plethora.util.Tuple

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
