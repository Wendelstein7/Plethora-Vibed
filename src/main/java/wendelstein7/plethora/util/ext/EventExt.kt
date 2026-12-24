/*
 * Based on sc-library (https://github.com/SwitchCraftCC/sc-library), Copyright (c) 2022, used under the MIT License.
 */
package wendelstein7.plethora.util.ext

import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.EventFactory.createArrayBacked

inline fun <reified T : Any> event(noinline invokerFactory: (Array<T>) -> T): Event<T> =
  createArrayBacked(T::class.java, invokerFactory)
