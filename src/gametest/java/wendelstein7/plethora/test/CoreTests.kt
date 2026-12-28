package wendelstein7.plethora.test

import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.gametest.framework.GameTestHelper
import wendelstein7.plethora.core.collections.ClassCache
import wendelstein7.plethora.core.collections.SortedCollection

/** Checks the parts which everything else is built on. */
class CoreTests {
  /** Other collections copy ours using toArray, and should also get it in order. */
  @GameTest
  fun sortedCollection(helper: GameTestHelper) = with(helper) {
    fun numbers() = SortedCollection<Int>(Comparator.naturalOrder()).also { it.addAll(listOf(3, 1, 2)) }
    checkEquals(listOf(1, 2, 3), numbers().iterator().asSequence().toList(), "Iterator")
    checkEquals(listOf(1, 2, 3), ArrayList(numbers()), "Copy")
    checkEquals(listOf(1, 2, 3), (numbers() as java.util.Collection<Int>).toArray(arrayOf<Int>()).toList(), "Array")
    succeed()
  }

  /** Several computers may read a collection at the same time, so this must not change it (such as by sorting it). */
  @GameTest
  fun sortedCollectionRead(helper: GameTestHelper) = with(helper) {
    var compared = 0
    val numbers = SortedCollection<Int> { a, b -> compared++; a.compareTo(b) }
    numbers.addAll(listOf(3, 1, 2))
    compared = 0
    checkEquals(listOf(1, 2, 3), ArrayList(numbers), "Copy")
    checkEquals(listOf(1, 2, 3), numbers.iterator().asSequence().toList(), "Iterator")
    checkEquals(0, compared, "Comparisons while reading")
    succeed()
  }

  /** Values with the same priority stay in the order in which they were added. */
  @GameTest
  fun sortedCollectionStable(helper: GameTestHelper) = with(helper) {
    val words = SortedCollection<String>(Comparator.comparingInt { it.length })
    words.addAll(listOf("ccc", "b", "aaa"))
    words.add("a")
    checkEquals(listOf("b", "a", "ccc", "aaa"), ArrayList(words), "Order")
    succeed()
  }

  @GameTest
  fun classCache(helper: GameTestHelper) = with(helper) {
    val values = mutableMapOf<Class<*>, List<String>>(Number::class.java to listOf("number"), Any::class.java to listOf("any"))
    val cache = ClassCache<String> { values[it] ?: listOf() }
    val integer = Integer::class.java
    checkEquals(listOf("number", "any"), cache.get(integer), "Values")
    values[integer] = listOf("integer")
    cache.clear()
    checkEquals(listOf("integer", "number", "any"), cache.get(integer), "Values after a change")
    succeed()
  }
}
